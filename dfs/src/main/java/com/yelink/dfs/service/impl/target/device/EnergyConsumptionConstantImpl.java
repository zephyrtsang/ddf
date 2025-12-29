package com.yelink.dfs.service.impl.target.device;

import com.alibaba.fastjson.JSON;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.constant.target.TargetConst;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.energy.manage.BaseDeviceConsumptionEntity;
import com.yelink.dfs.entity.energy.manage.DeviceEnergyConsumptionConstantEntity;
import com.yelink.dfs.entity.energy.manage.DeviceEnergyConsumptionEntity;
import com.yelink.dfs.entity.energy.manage.DeviceTimePeriodEnergyConsumptionEntity;
import com.yelink.dfs.entity.shift.ShiftDTO;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.mapper.energy.manage.DeviceEnergyConsumptionConstantMapper;
import com.yelink.dfs.service.common.TargetThresholdCommonService;
import com.yelink.dfs.service.energy.manage.DeviceEnergyConsumptionService;
import com.yelink.dfs.service.energy.manage.DeviceShiftEnergyConsumptionService;
import com.yelink.dfs.service.energy.manage.DeviceTimePeriodEnergyConsumptionService;
import com.yelink.dfs.service.energy.manage.EnergyTimePeriodConfigService;
import com.yelink.dfs.service.target.DeviceEnergyConfigService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfscommon.constant.EnergyTimePeriodEnum;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.MathUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description: 每天实时能耗(首班时间算起)
 * @Author: zengzhengfu
 * @Date: 2022/5/30
 */
@Slf4j
@Service(MethodConst.DAILY_ENERGY_CONSUMPTION_CONSTANT_AUTO_COLLECT)
public class EnergyConsumptionConstantImpl extends BaseConsumptionConstantImpl {

    @Resource
    private RedisTemplate<String, String> redisTemplate;
    @Resource
    private DeviceEnergyConsumptionConstantMapper deviceEnergyConsumptionConstantMapper;
    @Resource
    private DeviceEnergyConsumptionService deviceEnergyConsumptionService;
    @Resource
    private DeviceTimePeriodEnergyConsumptionService deviceTimePeriodEnergyConsumptionService;
    @Resource
    private EnergyTimePeriodConfigService energyTimePeriodConfigService;
    @Resource
    private TargetModelService targetModelService;
    @Resource
    private TargetThresholdCommonService targetThresholdCommonService;
    @Resource
    private DeviceEnergyConfigService deviceEnergyConfigService;
    @Resource
    private DeviceShiftEnergyConsumptionService deviceShiftEnergyConsumptionService;

    @Async
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deal(TargetModelEntity targetModel) {
        super.dealFromBeginTime(targetModel);
    }

    @Override
    public String originTargetName() {
        return TargetConst.DAILY_ENERGY_CONSUMPTION;
    }

    /**
     * 计算设备每天的能耗
     *
     * @param entity
     * @param shift
     * @param now
     * @param recordDate
     */
    @Override
    public void dealTarget(DeviceEntity entity, ShiftDTO shift, Date now, Date recordDate, CalIncrement calIncrement) {
        Integer deviceId = entity.getDeviceId();
        String deviceCode = entity.getDeviceCode();
        String deviceName = entity.getDeviceName();

        // 不为空，则是假数据
        if (calIncrement == null) {
            String targetName = deviceEnergyConfigService.getEnergyConsumptionTargetName(entity);
            //最新的能耗
            calIncrement = super.calIncrement(deviceId, targetName);
            //处理班次能耗
            if (shift != null) {
                deviceShiftEnergyConsumptionService.dealShiftConsumption(deviceId, deviceCode, deviceName, targetName, calIncrement.getCurrentVal(), shift);
            }
        }
        Double increment = calIncrement.getIncrement();
        Double currentVal = calIncrement.getCurrentVal();
        IndicatorEntityDTO penultimateTargetValue = calIncrement.getPenultimateTargetValue();
        IndicatorEntityDTO latestTargetValue = calIncrement.getLatestTargetValue();


        //查出数据库今日能耗
        List<DeviceEnergyConsumptionEntity> energyConsumptionList = deviceEnergyConsumptionService.lambdaQuery()
                .eq(DeviceEnergyConsumptionEntity::getDeviceId, deviceId)
                .eq(DeviceEnergyConsumptionEntity::getRecordDate, recordDate).list();

        DeviceEnergyConsumptionEntity one = null;
        if (!CollectionUtils.isEmpty(energyConsumptionList)) {
            one = energyConsumptionList.get(energyConsumptionList.size() - 1);
        }

        //删除重复记录
        if (energyConsumptionList.size() > 1) {
            energyConsumptionList.remove(energyConsumptionList.size() - 1);
            List<Integer> collect = energyConsumptionList.stream().map(BaseDeviceConsumptionEntity::getId).collect(Collectors.toList());
            deviceEnergyConsumptionService.removeByIds(collect);
        }
        if (one != null) {
            //更新每天能耗表
            one.setConsumption(one.getConsumption() + increment);
            one.setEndTime(now);
            one.setEndConsumption(currentVal);
            deviceEnergyConsumptionService.updateById(one);
        } else {
            one = new DeviceEnergyConsumptionEntity();
            one.setDeviceId(entity.getDeviceId());
            one.setDeviceCode(entity.getDeviceCode());
            one.setDeviceName(entity.getDeviceName());
            one.setConsumption(increment);
            one.setRecordDate(recordDate);
            one.setStartTime(now);
            one.setStartConsumption(currentVal);
            deviceEnergyConsumptionService.save(one);
        }

        // 实时能耗
        Double consumption = one.getConsumption();
        DeviceEnergyConsumptionConstantEntity build = new DeviceEnergyConsumptionConstantEntity();
        build.setDeviceId(deviceId);
        build.setDeviceCode(deviceCode);
        build.setDeviceName(deviceName);
        build.setRecordDate(now);
        build.setConsumption(consumption);
        deviceEnergyConsumptionConstantMapper.insert(build);

        //设置缓存
        String deviceTargetKey = RedisKeyPrefix.getDeviceTargetKey(deviceId, originTargetName());
        IndicatorEntityDTO indicatorEntityDTO = IndicatorEntityDTO.builder()
                .deviceId(deviceId)
                .dataVal(String.valueOf(build.getConsumption()))
                .targetName(originTargetName())
                .time(DateUtil.format(recordDate, DateUtil.DATETIME_FORMAT))
                .build();
        redisTemplate.opsForValue().set(deviceTargetKey, JSON.toJSONString(indicatorEntityDTO));

        // 阈值判断
        TargetModelEntity targetModelEntity = targetModelService.lambdaQuery()
                .eq(TargetModelEntity::getModelId, entity.getModelId())
                .eq(TargetModelEntity::getTargetName, originTargetName())
                .one();
        targetThresholdCommonService.judgeThreshold(targetModelEntity, consumption, deviceId, deviceCode);

        // 更新设备每天按时段能耗表
        // 这里是定时任务一直到刷新,添加条件 防止一直重复累加同一条最新记录, 条件：该设备最新能耗记录 与 最新能耗记录的前一条能耗记录 记录时间必不相等
        if (penultimateTargetValue != null && !penultimateTargetValue.getTime().equals(latestTargetValue.getTime())) {
            // 判断当前上报的时间属于 尖0、峰1、平2、谷3 那个时间段, 因为上报的时间频率较快,所以不需要判断前一条的属于哪一个时间段
            EnergyTimePeriodEnum timePeriodEnum = energyTimePeriodConfigService.judgeTimePeriod(DateUtil.parse(latestTargetValue.getTime(), DateUtil.DATETIME_FORMAT));

            double diffValue = MathUtil.sub(currentVal, Double.parseDouble(penultimateTargetValue.getDataVal()));
            DeviceTimePeriodEnergyConsumptionEntity build1 = DeviceTimePeriodEnergyConsumptionEntity.builder()
                    .deviceId(deviceId)
                    .deviceCode(deviceCode)
                    .consumption(diffValue >= 0 ? diffValue : 0)
                    .nameType(timePeriodEnum.getCode())
                    .recordDate(recordDate)
                    .build();
            log.info("保存一条设备每天按时段能耗记录:penultimateTargetValue:{}, latestTargetValue:{}", penultimateTargetValue, latestTargetValue);
            // 保存一条 设备每天按时段能耗 记录
            deviceTimePeriodEnergyConsumptionService.saveOrUpdateRecord(build1);
        }
    }

}
