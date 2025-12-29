package com.yelink.dfs.service.impl.target.device.yangzj;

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
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Shawn
 * @description: 室内气源压力指标生成(通风灭菌柜)
 * @time 2021/5/26 17:08
 */
@Slf4j
@AllArgsConstructor
@Service(MethodConst.INDOOR_AIR_SUPPLY_PRESSURE_AUTO_COLLECT)
@ConditionalOnProperty(value = "factory", havingValue = "yzj", matchIfMissing = true)
public class IndoorAirSupplyPressureImpl implements MethodService {

    private DeviceMapper deviceMapper;
    private DeviceSensorMapper deviceSensorMapper;
    private CommonService commonService;

    @Async
    @Override
    public void deal(TargetModelEntity targetModel) {
        log.debug("indoorAirSupplyPressureAutoCollect开始");
        //拿到对应模块下的所有设备
        QueryWrapper<DeviceEntity> qw = new QueryWrapper<>();
        qw.lambda().eq(DeviceEntity::getModelId, targetModel.getModelId());
        List<DeviceEntity> list = deviceMapper.selectList(qw);
        for (DeviceEntity entity : list) {
            dealDeviceCurrent(entity);
        }
    }

    /**
     * 将设备记录数据插入各个指标记录表
     *
     * @param entity
     */
    private void dealDeviceCurrent(DeviceEntity entity) {
        // 查到设备关联的采集设备
        List<SensorEntity> sensorEntities = deviceSensorMapper.getSensorByDeviceId(entity.getDeviceId());
        for (SensorEntity sensorEntity : sensorEntities) {
            if (sensorEntity != null && sensorEntity.getSensorType().equals(SensorTypeCodeEnum.VENTILATION_STERILIZED_CABINET.getCode())) {
                String key = RedisKeyPrefix.DEVICE_SENSOR_VALUE + sensorEntity.getEui() + "_" + entity.getDeviceId();
                //处理指标
                commonService.dealTarget(entity, key);
            }
        }
    }
}
