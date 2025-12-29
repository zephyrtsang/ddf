package com.yelink.dfs.service.impl.order;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.constant.target.TargetConst;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.order.RecordDeviceDayCountEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.target.CounterTargetConfigEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.mapper.order.RecordDeviceDayCountMapper;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.order.RecordDeviceDayCountService;
import com.yelink.dfs.service.sensor.SensorService;
import com.yelink.dfs.service.target.CounterTargetConfigService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/11/23
 */
@Service
public class RecordDeviceDayCountServiceImpl extends ServiceImpl<RecordDeviceDayCountMapper, RecordDeviceDayCountEntity> implements RecordDeviceDayCountService {

    @Resource
    private RedissonClient redissonClient;
    @Resource
    private RedisTemplate redisTemplate;
    @Resource
    private SensorService sensorService;
    @Resource
    private DeviceService deviceService;
    @Resource
    private TargetModelService targetModelService;
    @Resource
    private ProductionLineService productionLineService;
    @Resource
    private GridService gridService;
    @Resource
    private CounterTargetConfigService counterTargetConfigService;
    @Resource
    private DictService dictService;

    @Async
    @Override
    public void updateDeviceDayCountBySensor(String eui, Integer deviceId, Double count, Double unqualified, Date recordDate) {
        RLock lock = redissonClient.getLock(RedisKeyPrefix.getUpdateDeviceDayCountKey(deviceId, recordDate.getTime()));
        try {
            int waitTime = 30;
            int leaseTime = 30;
            if (lock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS)) {
                redisTemplate.opsForValue().set(RedisKeyPrefix.getDeviceDayCountRefreshKey(deviceId), System.currentTimeMillis());

                RecordDeviceDayCountServiceImpl recordDeviceDayCountServiceImpl = SpringUtil.getBean(RecordDeviceDayCountServiceImpl.class);
                recordDeviceDayCountServiceImpl.updateDeviceDayCount(deviceId, count, unqualified, recordDate);
            }
        } catch (Exception e) {
            log.error("", e);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    public void updateDeviceDayCount(Integer deviceId, Double count, Double unqualified, Date recordDate) {

        //没配置或者配置了工单算产量，则该表正常记录
        /*if (one != null && !one.getMethodName().equals(MethodConst.DAY_COUNT_CAL_BY_WORK_ORDER)) {
            if (!one.getMethodName().equals(MethodConst.DAY_COUNT_CAL_BY_TARGET)) {
                return;
            }
        }*/

        RecordDeviceDayCountEntity entity = this.lambdaQuery().eq(RecordDeviceDayCountEntity::getDeviceId, deviceId).eq(RecordDeviceDayCountEntity::getTime, recordDate).one();
        Double total = null;
        Double unqualifiedTotal = null;
        if (entity == null) {
            save(
                    RecordDeviceDayCountEntity.builder().deviceId(deviceId).dayCount(count).unqualified(unqualified).time(recordDate).build()
            );
            total = count;
            unqualifiedTotal = unqualified;
        } else {
            RecordDeviceDayCountEntity build = RecordDeviceDayCountEntity.builder().id(entity.getId()).build();
            if (count != null) {
                build.setDayCount(entity.getDayCount() + count);
                total = build.getDayCount();
            }
            if (unqualified != null) {
                build.setUnqualified(entity.getUnqualified() + unqualified);
                unqualifiedTotal = build.getUnqualified();
            }
            updateById(build);
        }
        if (total != null) {
            DeviceEntity deviceEntity = deviceService.getDeviceByRedis(deviceId);
            TargetModelEntity one = targetModelService.getByTargetModelMap(TargetConst.DEVICE_DAY_COUNT, deviceEntity.getModelId());
            IndicatorEntityDTO build = IndicatorEntityDTO.builder()
                    .deviceId(deviceId)
                    .targetName(TargetConst.DEVICE_DAY_COUNT)
                    .dataVal(String.valueOf(total))
                    .time(DateUtil.dateTimeStr(recordDate))
                    .unit(one == null ? null : one.getUnit())
                    .build();

            long time = DateUtil.addDate(dictService.getDayOutputBeginTime(new Date()), 1).getTime();
            long expiration = time - System.currentTimeMillis();

            redisTemplate.opsForValue().set(RedisKeyPrefix.getDeviceTargetKey(deviceId, TargetConst.DEVICE_DAY_COUNT), JacksonUtil.toJSONString(build), expiration, TimeUnit.MILLISECONDS);
        }

        if (unqualifiedTotal != null) {
            DeviceEntity deviceEntity = deviceService.getDeviceByRedis(deviceId);
            TargetModelEntity one = targetModelService.getByTargetModelMap(TargetConst.DEVICE_DAY_UNQUALIFIED, deviceEntity.getModelId());
            IndicatorEntityDTO build = IndicatorEntityDTO.builder()
                    .deviceId(deviceId)
                    .targetName(TargetConst.DEVICE_DAY_UNQUALIFIED)
                    .dataVal(String.valueOf(total))
                    .time(DateUtil.dateTimeStr(recordDate))
                    .unit(one == null ? null : one.getUnit())
                    .build();
            redisTemplate.opsForValue().set(RedisKeyPrefix.getDeviceTargetKey(deviceId, TargetConst.DEVICE_DAY_UNQUALIFIED), JacksonUtil.toJSONString(build));
        }
    }

    private boolean isCounter(String eui) {
        //缓存中获取
        String key = (String) redisTemplate.opsForValue().get(RedisKeyPrefix.getSensorEntityKey(eui));
        SensorEntity sensorEntity = JSON.parseObject(key, SensorEntity.class);
        if (sensorEntity == null) {
            sensorEntity = sensorService.lambdaQuery().eq(SensorEntity::getEui, eui).one();
            redisTemplate.opsForValue().set(key, JSON.toJSONString(sensorEntity));
        }

        return SensorTypeCodeEnum.COUNTER_SENSOR.getCode() == sensorEntity.getSensorType();
    }

    /**
     * 设备产量日报
     *
     * @param deviceCode
     * @param startDate
     * @param endDate
     * @return
     */
    @Override
    public Page<RecordDeviceDayCountEntity> getRecordListByDay(String deviceCode, String deviceName, String startDate, String endDate, Integer current, Integer size) {
        //设备编号
        Map<Integer, DeviceEntity> deviceMap = new HashMap<>();
        if (StringUtils.isNotBlank(deviceCode) || StringUtils.isNotBlank(deviceName)) {
            List<DeviceEntity> deviceEntities = deviceService.lambdaQuery()
                    .like(StringUtils.isNotBlank(deviceCode), DeviceEntity::getDeviceCode, deviceCode)
                    .like(StringUtils.isNotBlank(deviceName), DeviceEntity::getDeviceName, deviceName)
                    .list();
            deviceMap = deviceEntities.stream().collect(Collectors.toMap(DeviceEntity::getDeviceId, o -> o));
        }
        LambdaQueryWrapper<RecordDeviceDayCountEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(!CollectionUtils.isEmpty(deviceMap), RecordDeviceDayCountEntity::getDeviceId, deviceMap.keySet());
        wrapper.between(StringUtils.isNoneBlank(startDate, endDate), RecordDeviceDayCountEntity::getTime, startDate, endDate);
        Page<RecordDeviceDayCountEntity> page = this.page(new Page<>(current, size), wrapper);
        setNameForList(page.getRecords());
        return page;
    }

    private void setNameForList(List<RecordDeviceDayCountEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<Integer> deviceIds = list.stream().map(RecordDeviceDayCountEntity::getDeviceId).distinct().collect(Collectors.toList());
        List<DeviceEntity> deviceEntities = deviceService.listByIds(deviceIds);
        Map<Integer, DeviceEntity> deviceMap = deviceEntities.stream().collect(Collectors.toMap(DeviceEntity::getDeviceId, o -> o));
        //处理名称
        for (RecordDeviceDayCountEntity countEntity : list) {
            Integer deviceId = countEntity.getDeviceId();
            if (deviceMap.containsKey(deviceId)) {
                DeviceEntity deviceEntity = deviceMap.get(deviceId);
                countEntity.setDeviceCode(deviceEntity.getDeviceCode());
                countEntity.setDeviceName(deviceEntity.getDeviceName());
                //处理单位
                Integer modelId = deviceEntity.getModelId();
                CounterTargetConfigEntity one = counterTargetConfigService.lambdaQuery()
                        .eq(CounterTargetConfigEntity::getModelId, modelId)
                        .eq(CounterTargetConfigEntity::getCountObject, Constant.REPORT_LINE).one();
                TargetModelEntity modelEntity = null;
                if (one != null) {
                    modelEntity = targetModelService.getById(one.getTargetModelId());
                }
                if (modelEntity != null) {
                    countEntity.setUnit(modelEntity.getUnit());
                }
                // 车间，产线名称
                if (deviceEntity.getProductionLineId() != null) {
                    ProductionLineEntity lineEntity = productionLineService.getById(deviceEntity.getProductionLineId());
                    countEntity.setLineName(lineEntity.getName());
                }
                if (deviceEntity.getGid() != null) {
                    GridEntity gridEntity = gridService.getById(deviceEntity.getGid());
                    countEntity.setGridName(gridEntity.getGname());
                }
            }
        }
    }

    /**
     * @param deviceCode
     * @param startDate
     * @param endDate
     * @param current
     * @param size
     * @return
     */
    @Override
    public Page<RecordDeviceDayCountEntity> getRecordListByMonth(String deviceCode, String deviceName, String startDate, String endDate, Integer current, Integer size) {
        //设备编号
        Map<Integer, DeviceEntity> deviceMap = new HashMap<>();
        if (StringUtils.isNotBlank(deviceCode) || StringUtils.isNotBlank(deviceName)) {
            List<DeviceEntity> deviceEntities = deviceService.lambdaQuery()
                    .like(StringUtils.isNotBlank(deviceCode), DeviceEntity::getDeviceCode, deviceCode)
                    .like(StringUtils.isNotBlank(deviceName), DeviceEntity::getDeviceName, deviceName)
                    .list();
            deviceMap = deviceEntities.stream().collect(Collectors.toMap(DeviceEntity::getDeviceId, o -> o));
        }
        QueryWrapper<RecordDeviceDayCountEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("device_id, SUM( day_count ) AS day_count, DATE_FORMAT ( time, '%Y-%m' ) AS date");
        queryWrapper.lambda().in(!CollectionUtils.isEmpty(deviceMap), RecordDeviceDayCountEntity::getDeviceId, deviceMap.keySet())
                .between(StringUtils.isNoneBlank(startDate, endDate), RecordDeviceDayCountEntity::getTime, startDate, endDate);
        queryWrapper.groupBy("device_id,DATE_FORMAT ( time, '%Y-%m' )");
        Page<RecordDeviceDayCountEntity> page = this.page(new Page<>(current, size), queryWrapper);
        setNameForList(page.getRecords());
        return page;
    }

    @Override
    public Page<IndicatorEntityDTO> getHistoryList(Integer deviceId, Date startDate, Date endDate, Integer current, Integer size, boolean queryFinishCount) {
        Page<RecordDeviceDayCountEntity> metricsPage = this.lambdaQuery()
                .select(RecordDeviceDayCountEntity::getId,
                        RecordDeviceDayCountEntity::getDeviceId,
                        RecordDeviceDayCountEntity::getDayCount,
                        RecordDeviceDayCountEntity::getUnqualified,
                        RecordDeviceDayCountEntity::getTime)
                .eq(deviceId != null, RecordDeviceDayCountEntity::getDeviceId, deviceId)
                .between(startDate != null && endDate != null, RecordDeviceDayCountEntity::getTime, startDate, endDate)
                .orderByDesc(RecordDeviceDayCountEntity::getTime)
                .page(new Page<>(current, size));

        List<IndicatorEntityDTO> collect = metricsPage.getRecords().stream().map(o -> IndicatorEntityDTO.builder()
                .id(String.valueOf(o.getId()))
                .deviceId(o.getDeviceId())
                .dataVal(queryFinishCount ? String.valueOf(o.getDayCount()) : String.valueOf(o.getUnqualified()))
                .time(DateUtil.formatDateTime(o.getTime()))
                .build()).collect(Collectors.toList());

        Page<IndicatorEntityDTO> resultPage = new Page<>(current, size, metricsPage.getTotal());
        resultPage.setRecords(collect);
        return resultPage;

    }
}
