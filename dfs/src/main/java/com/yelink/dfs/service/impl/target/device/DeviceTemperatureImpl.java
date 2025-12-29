package com.yelink.dfs.service.impl.target.device;

import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.mapper.device.DeviceSensorMapper;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.target.MethodService;
import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zengzhengfu
 * 内部为温湿度传感器采集
 * @date 2021/8/7 10:33
 */

@AllArgsConstructor
@Service(MethodConst.TEMPERATURE_BY_INNER_SENSOR)
public class DeviceTemperatureImpl implements MethodService {

    private DeviceService deviceService;
    private DeviceSensorMapper deviceSensorMapper;
    private CommonService commonService;


    @Async
    @Override
    public void deal(TargetModelEntity targetModel) {
        List<DeviceEntity> list = deviceService.lambdaQuery().eq(DeviceEntity::getModelId, targetModel.getModelId()).list();
        for (DeviceEntity entity : list) {
            dealDevice(entity);
        }
    }

    private void dealDevice(DeviceEntity entity) {
        // 查到设备关联的采集设备
        List<SensorEntity> sensorEntities = deviceSensorMapper.getSensorByDeviceId(entity.getDeviceId());
        //处理指标
        List<SensorEntity> collect = sensorEntities.stream().filter(sensorEntity -> sensorEntity != null
                && sensorEntity.getSensorType().equals(SensorTypeCodeEnum.TEMPERATURE_AND_HUMIDITY_SENSOR.getCode()))
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(collect)) {
            return;
        }

        SensorEntity sensorEntity = collect.get(0);
        String key = RedisKeyPrefix.DEVICE_SENSOR_VALUE + sensorEntity.getEui() + "_" + entity.getDeviceId();
        commonService.dealTarget(entity, key);
    }
}
