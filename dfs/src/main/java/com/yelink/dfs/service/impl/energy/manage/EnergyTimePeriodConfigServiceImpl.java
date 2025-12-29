package com.yelink.dfs.service.impl.energy.manage;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.energy.manage.EnergyTimeIntervalTypeEnum;
import com.yelink.dfs.entity.energy.manage.EnergyTimeIntervalEntity;
import com.yelink.dfs.entity.energy.manage.EnergyTimePeriodConfigEntity;
import com.yelink.dfs.entity.energy.manage.EnergyTimePeriodEntity;
import com.yelink.dfs.mapper.energy.manage.EnergyTimePeriodConfigMapper;
import com.yelink.dfs.service.energy.manage.EnergyTimeIntervalService;
import com.yelink.dfs.service.energy.manage.EnergyTimePeriodConfigService;
import com.yelink.dfs.service.energy.manage.EnergyTimePeriodService;
import com.yelink.dfscommon.constant.EnergyTimePeriodEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.PageData;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 用电时段配置表(DfsEnergyTimePeriodConfig)表服务实现类
 *
 * @author makejava
 * @since 2022-07-05 17:01:44
 */
@Service("energyTimePeriodConfigService")
public class EnergyTimePeriodConfigServiceImpl extends ServiceImpl<EnergyTimePeriodConfigMapper, EnergyTimePeriodConfigEntity> implements EnergyTimePeriodConfigService {
    /**
     * 只在本类中使用：
     * 上一次判断是否在有效时间段内的记录 key
     */
    private final String REDIS_KEY_1 = "DFS:" + "last_used_time_period";
    @Resource
    private EnergyTimePeriodService energyTimePeriodService;
    @Resource
    private EnergyTimeIntervalService energyTimeIntervalService;
    @Resource
    private RedisTemplate<String, String> redisTemplate;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean saveTimePeriodConfig(EnergyTimePeriodConfigEntity timePeriodConfig) {
        List<EnergyTimeIntervalEntity> effectiveTimes = timePeriodConfig.getEffectiveTimes();
        // 校验前端选的时间有无重叠 yyyy-MM-dd || 校验已有生效时间有无重叠
        if (checkEffectiveTimeOverlapping(effectiveTimes) || this.getBaseMapper().countEffectiveTimeRecord(effectiveTimes, null) > 0) {
            throw new ResponseException("生效日期有重叠,请检查");
        }

        Date now = new Date();
        timePeriodConfig.setCreateTime(now);
        // 保存一条用电时段配置说明记录
        this.save(timePeriodConfig);
        Integer configId = timePeriodConfig.getId();

        // 生成对应四条 尖、峰、平、谷 时段记录
        List<EnergyTimePeriodEntity> list = new ArrayList<>();
        list.add(EnergyTimePeriodEntity.builder().nameType(EnergyTimePeriodEnum.SHARP.getCode()).configId(configId).build());
        list.add(EnergyTimePeriodEntity.builder().nameType(EnergyTimePeriodEnum.PEAK.getCode()).configId(configId).build());
        list.add(EnergyTimePeriodEntity.builder().nameType(EnergyTimePeriodEnum.SHOULDER.getCode()).configId(configId).build());
        list.add(EnergyTimePeriodEntity.builder().nameType(EnergyTimePeriodEnum.OFF_PEAK.getCode()).configId(configId).build());
        list.add(EnergyTimePeriodEntity.builder().nameType(EnergyTimePeriodEnum.DEEP_OFF_PEAK.getCode()).configId(configId).build());
        energyTimePeriodService.saveBatch(list);

        // 保存生效时间
        effectiveTimes.forEach(effectiveTime -> {
            effectiveTime.setRelateId(configId);
            effectiveTime.setRelateType(EnergyTimeIntervalTypeEnum.EFFECTIVE_TIME.getCode());
        });
        energyTimeIntervalService.saveBatch(effectiveTimes);
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean updateTimePeriodConfig(EnergyTimePeriodConfigEntity timePeriodConfig) {
        List<EnergyTimeIntervalEntity> effectiveTimes = timePeriodConfig.getEffectiveTimes();
        // 这里注意:更新的这一条记录的有效时间,不用比较
        // 校验前端选的时间有无重叠 || 校验已有生效时间有无重叠
        if (checkEffectiveTimeOverlapping(effectiveTimes) || this.getBaseMapper().countEffectiveTimeRecord(effectiveTimes, timePeriodConfig.getId()) > 0) {
            throw new ResponseException("生效日期有重叠,请检查");
        }

        Date now = new Date();
        // 更新一条用电时段配置说明记录
        timePeriodConfig.setUpdateTime(now);
        this.updateById(timePeriodConfig);

        // 更新生效时间,先删除然后在插入
        deleteTimeIntervalRecordsByRelateId(timePeriodConfig.getId(), EnergyTimeIntervalTypeEnum.EFFECTIVE_TIME);
        effectiveTimes.forEach(effectiveTime -> {
            effectiveTime.setRelateId(timePeriodConfig.getId());
            effectiveTime.setRelateType(EnergyTimeIntervalTypeEnum.EFFECTIVE_TIME.getCode());
        });
        energyTimeIntervalService.saveBatch(effectiveTimes);

        redisTemplate.delete(REDIS_KEY_1);
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean deleteTimePeriodConfig(Integer timePeriodConfigId) {
        // 删除用电时段配置说明记录
        this.removeById(timePeriodConfigId);

        // 删除 对应四条 尖、峰、平、谷 时段记录
        List<EnergyTimePeriodEntity> list = energyTimePeriodService.listEnergyTimePeriodByConfigId(timePeriodConfigId);
        List<Integer> ids = list.stream().map(EnergyTimePeriodEntity::getId).collect(Collectors.toList());
        energyTimePeriodService.removeByIds(ids);

        // 删除配置的 生效时间
        energyTimeIntervalService.lambdaUpdate()
                .eq(EnergyTimeIntervalEntity::getRelateType, EnergyTimeIntervalTypeEnum.EFFECTIVE_TIME.getCode())
                .eq(EnergyTimeIntervalEntity::getRelateId, timePeriodConfigId)
                .remove();
        // 删除配置的 时段
        energyTimeIntervalService.lambdaUpdate()
                .eq(EnergyTimeIntervalEntity::getRelateType, EnergyTimeIntervalTypeEnum.TIME_PERIOD.getCode())
                .in(EnergyTimeIntervalEntity::getRelateId, ids)
                .remove();

        redisTemplate.delete(REDIS_KEY_1);
        return true;
    }

    @Override
    public PageData<EnergyTimePeriodConfigEntity> listTimePeriodConfig(Integer current, Integer size, String desc) {
        Page<EnergyTimePeriodConfigEntity> page = this.lambdaQuery()
                .like(!ObjectUtils.isEmpty(desc), EnergyTimePeriodConfigEntity::getDescription, desc)
                .page(new Page<>(current, size));
        List<EnergyTimePeriodConfigEntity> records = page.getRecords();
        if (!CollectionUtils.isEmpty(records)) {
            List<Integer> ids = records.stream().map(EnergyTimePeriodConfigEntity::getId).collect(Collectors.toList());
            // 查询该记录对应的生效时间
            List<EnergyTimeIntervalEntity> list = listTimeIntervalRecordByRelateIds(ids, EnergyTimeIntervalTypeEnum.EFFECTIVE_TIME);
            Map<Integer, List<EnergyTimeIntervalEntity>> relateIdRecordsMap = list.stream().collect(Collectors.groupingBy(EnergyTimeIntervalEntity::getRelateId));
            records.forEach(record -> record.setEffectiveTimes(relateIdRecordsMap.get(record.getId())));
        }
        return new PageData<>(current, size, Long.valueOf(page.getTotal()).intValue(), records);
    }

    @Override
    public List<EnergyTimePeriodEntity> timePeriodConfigDetail(Integer timePeriodConfigId) {
        List<EnergyTimePeriodEntity> timePeriodRecords = energyTimePeriodService.listEnergyTimePeriodByConfigId(timePeriodConfigId);
        if (!CollectionUtils.isEmpty(timePeriodRecords)) {
            List<Integer> ids = timePeriodRecords.stream().map(EnergyTimePeriodEntity::getId).collect(Collectors.toList());
            // 查询记录对应配置的时段
            List<EnergyTimeIntervalEntity> list = listTimeIntervalRecordByRelateIds(ids, EnergyTimeIntervalTypeEnum.TIME_PERIOD);
            Map<Integer, List<EnergyTimeIntervalEntity>> relateIdRecordsMap = list.stream().collect(Collectors.groupingBy(EnergyTimeIntervalEntity::getRelateId));
            timePeriodRecords.forEach(record -> record.setTimePeriods(relateIdRecordsMap.getOrDefault(record.getId(), new ArrayList<>())));
        }
        return timePeriodRecords;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean editTimePeriod(EnergyTimePeriodEntity energyTimePeriod) {
        List<EnergyTimeIntervalEntity> timePeriods = energyTimePeriod.getTimePeriods();
        // 校验前端选的时间有无重叠 HH:mm:ss || 校验已有有无重叠
        // 该 用电时段配置说明记录 配置的,不包含本次修改的 尖、峰、平、谷记录,
        List<Integer> relateIds = energyTimePeriodService.lambdaQuery()
                .eq(EnergyTimePeriodEntity::getConfigId, energyTimePeriod.getConfigId())
                .ne(EnergyTimePeriodEntity::getId, energyTimePeriod.getId())
                .list()
                .stream()
                .map(EnergyTimePeriodEntity::getId)
                .collect(Collectors.toList());
        // 查询记录对应配置的时段
        List<EnergyTimeIntervalEntity> list = listTimeIntervalRecordByRelateIds(relateIds, EnergyTimeIntervalTypeEnum.TIME_PERIOD);
        list.addAll(timePeriods);
        if (checkSetTimePeriodOverlapping(list)) {
            throw new ResponseException("时段有重叠,请检查");
        }

        // 编辑时段, 先删除时段记录然后在插入
        deleteTimeIntervalRecordsByRelateId(energyTimePeriod.getId(), EnergyTimeIntervalTypeEnum.TIME_PERIOD);
        if (!CollectionUtils.isEmpty(timePeriods)) {
            timePeriods.forEach(timePeriod -> {
                timePeriod.setRelateType(EnergyTimeIntervalTypeEnum.TIME_PERIOD.getCode());
                timePeriod.setRelateId(energyTimePeriod.getId());
            });
            energyTimeIntervalService.saveBatch(timePeriods);
        }
        // 更新时段的电费字段 Electricity、TransmissionElectricity可能存在为空的情况
        energyTimePeriodService.lambdaUpdate()
                .eq(EnergyTimePeriodEntity::getId, energyTimePeriod.getId())
                .set(EnergyTimePeriodEntity::getElectricity, energyTimePeriod.getElectricity())
                .set(EnergyTimePeriodEntity::getTransmissionElectricity, energyTimePeriod.getTransmissionElectricity())
                .update();
        return true;
    }

    @Override
    public EnergyTimePeriodEnum judgeTimePeriod(Date recordTime) {
        // 因为时段配置变化的少,可以使用redis将配置时段存储
        // 查询当前时间在有效时间内的 时段配置说明
        // start < recordTime < end
        EnergyTimeIntervalEntity one = null;

        String objJson = redisTemplate.opsForValue().get(REDIS_KEY_1);
        if (StringUtils.isNotBlank(objJson)) {
            one = JSON.parseObject(objJson, EnergyTimeIntervalEntity.class);
        }
        // yyyy-MM-dd 00:00:00
        Date tempRecordTime = DateUtil.formatToDate(recordTime, DateUtil.DATETIME_FORMAT_ZERO);
        if (one == null || tempRecordTime.compareTo(one.getStartTime()) <= 0 || tempRecordTime.compareTo(one.getEndTime()) >= 0) {
            // 如果 缓存中不存在 或 recordTime 没有在缓存记录中的有效时间段内, 则重新查一遍, 看有没有符合的
            one = energyTimeIntervalService.lambdaQuery()
                    .eq(EnergyTimeIntervalEntity::getRelateType, EnergyTimeIntervalTypeEnum.EFFECTIVE_TIME.getCode())
                    .le(EnergyTimeIntervalEntity::getStartTime, tempRecordTime)
                    .ge(EnergyTimeIntervalEntity::getEndTime, tempRecordTime)
                    .one();
            redisTemplate.opsForValue().set(REDIS_KEY_1, JSON.toJSONString(one), 30, TimeUnit.DAYS);
        }

        // 当日期不属于生效日期时默认为24小时的“平”。当时间点不属于时段时，默认为“平”
        EnergyTimePeriodEnum ret = EnergyTimePeriodEnum.SHOULDER;
        if (one != null) {
            try {
                // 查询时段配置说明 对应的时段配置的 尖0、峰1、平2、谷3记录
                List<EnergyTimePeriodEntity> timePeriods = energyTimePeriodService.listEnergyTimePeriodByConfigId(one.getRelateId());
                Map<Integer, EnergyTimePeriodEntity> idTimePeriodMap = timePeriods.stream().collect(Collectors.toMap(EnergyTimePeriodEntity::getId, v -> v));

                List<EnergyTimeIntervalEntity> timeIntervals = listTimeIntervalRecordByRelateIds(idTimePeriodMap.keySet(), EnergyTimeIntervalTypeEnum.TIME_PERIOD);
                Map<Integer, List<EnergyTimeIntervalEntity>> relateIdRecordsMap = timeIntervals.stream().collect(Collectors.groupingBy(EnergyTimeIntervalEntity::getRelateId));
                // 判断属于哪一个时段
                for (Map.Entry<Integer, List<EnergyTimeIntervalEntity>> idEnergyTimeIntervals : relateIdRecordsMap.entrySet()) {
                    Integer tempId = idEnergyTimeIntervals.getKey();
                    List<EnergyTimeIntervalEntity> tempTimeIntervals = idEnergyTimeIntervals.getValue();
                    for (EnergyTimeIntervalEntity temp : tempTimeIntervals) {
                        // 判断 HH:mm:ss 是否在这个时段内
                        if (compareHourMinSec(recordTime, temp.getStartTime()) >= 0 && compareHourMinSec(recordTime, temp.getEndTime()) <= 0) {
                            // 结束循环,直接返回
                            return EnergyTimePeriodEnum.toEnum(idTimePeriodMap.get(tempId).getNameType());
                        }
                    }
                }
            } catch (Exception e) {
                log.error("判断该时间属于尖、峰、平、谷那个时间段错误,", e);
                redisTemplate.delete(REDIS_KEY_1);
            }
        }
        return ret;
    }

    /**
     * 校验前端传来的生效时间(yyyy-MM-dd)是否有重叠
     *
     * @return 有重叠：true
     */
    private boolean checkEffectiveTimeOverlapping(List<EnergyTimeIntervalEntity> effectiveTimes) {
        boolean flag = false;
        // 按生效时间的开始时间进行排序
        effectiveTimes.sort(Comparator.comparing(EnergyTimeIntervalEntity::getStartTime));
        for (int i = 1; i < effectiveTimes.size(); i++) {
            EnergyTimeIntervalEntity pre = effectiveTimes.get(i - 1);
            Date lastStartTime = effectiveTimes.get(i).getStartTime();
            // 排完序后,如果存在后一个时间段的开始时间在 前一个时间段内,说明有重叠
            if (lastStartTime.compareTo(pre.getStartTime()) >= 0 && lastStartTime.compareTo(pre.getEndTime()) <= 0) {
                flag = true;
                break;
            }
        }
        return flag;
    }

    /**
     * 校验设置的时间段(HH:mm:ss)是否有重叠
     *
     * @return 有重叠：true
     */
    private boolean checkSetTimePeriodOverlapping(List<EnergyTimeIntervalEntity> timePeriods) {
        boolean flag = false;
        // 按时间段(HH:mm:ss)的开始时间进行排序
        timePeriods.sort((o1, o2) -> compareHourMinSec(o1.getStartTime(), o2.getStartTime()));

        for (int i = 1; i < timePeriods.size(); i++) {
            EnergyTimeIntervalEntity pre = timePeriods.get(i - 1);
            Date lastStartTime = timePeriods.get(i).getStartTime();
            // 排完序后,如果存在后一个时间段的开始时间在 前一个时间段内,说明有重叠
            if (compareHourMinSec(lastStartTime, pre.getStartTime()) >= 0 && compareHourMinSec(lastStartTime, pre.getEndTime()) <= 0) {
                flag = true;
                break;
            }
        }
        return flag;
    }

    /**
     * 比较 HH:mm:ss
     */
    private int compareHourMinSec(Date o1, Date o2) {
        Calendar startTime1 = Calendar.getInstance();
        Calendar startTime2 = Calendar.getInstance();
        startTime1.setTime(o1);
        startTime2.setTime(o2);
        int ret = startTime1.get(Calendar.HOUR_OF_DAY) - startTime2.get(Calendar.HOUR_OF_DAY);
        if (ret == 0) {
            ret = startTime1.get(Calendar.MINUTE) - startTime2.get(Calendar.MINUTE);
        }
        if (ret == 0) {
            ret = startTime1.get(Calendar.SECOND) - startTime2.get(Calendar.SECOND);
        }
        return ret;
    }

    /**
     * 根据关联的Ids,查询时间段记录
     */
    private List<EnergyTimeIntervalEntity> listTimeIntervalRecordByRelateIds(Collection<Integer> relateIds, EnergyTimeIntervalTypeEnum relateType) {
        return energyTimeIntervalService.lambdaQuery()
                .eq(EnergyTimeIntervalEntity::getRelateType, relateType.getCode())
                .in(EnergyTimeIntervalEntity::getRelateId, relateIds)
                .list();
    }

    private void deleteTimeIntervalRecordsByRelateId(Integer relateId, EnergyTimeIntervalTypeEnum relateType) {
        energyTimeIntervalService.lambdaUpdate()
                .eq(EnergyTimeIntervalEntity::getRelateType, relateType.getCode())
                .eq(EnergyTimeIntervalEntity::getRelateId, relateId)
                .remove();
    }

}

