package com.yelink.dfs.service.impl.target.device.aode;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.mapper.device.DeviceMapper;
import com.yelink.dfs.mapper.device.DeviceSensorMapper;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.target.MethodService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * @author yijx
 * @description: Wifi空气监测仪
 * @time 2021/9/6 11:52
 */
@Slf4j
@AllArgsConstructor
@Service(MethodConst.NOISE_AUTO_COLLECT)
@ConditionalOnProperty(value = "factory", havingValue = "aode", matchIfMissing = true)
public class WifiAirMonitoringImpl implements MethodService {
    @Resource
    private DeviceMapper deviceMapper;
    private DeviceSensorMapper deviceSensorMapper;
    private CommonService commonService;
    @Override
    public void deal(TargetModelEntity targetModel) {
        QueryWrapper<DeviceEntity> qw = new QueryWrapper<>();
        qw.lambda().eq(DeviceEntity::getModelId, targetModel.getModelId());
        List<DeviceEntity> list = deviceMapper.selectList(qw);
        for (DeviceEntity entity : list) {
            dealDeviceCurrent(entity);
        }
    }
    private void dealDeviceCurrent(DeviceEntity entity) {
        // 查到设备关联的采集设备
        List<SensorEntity> sensorEntities = deviceSensorMapper.getSensorByDeviceId(entity.getDeviceId());
        for (SensorEntity sensorEntity : sensorEntities) {
            if (sensorEntity != null && sensorEntity.getSensorType().equals(SensorTypeCodeEnum.WIFI_AIR_MONITORING.getCode())) {
                String key = RedisKeyPrefix.DEVICE_SENSOR_VALUE + sensorEntity.getEui() + "_" + entity.getDeviceId();
                //处理指标
                commonService.dealTarget(entity, key);
            }
        }
    }
}
