package com.yelink.dfs.service.impl.target.device.ysg;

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
import com.yelink.dfs.service.device.IndicatorService;
import com.yelink.dfs.service.furnace.FurnaceService;
import com.yelink.dfs.service.target.MethodService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author xiong
 * @Date 2021/8/5 11:06
 */
@Slf4j
@AllArgsConstructor
@Service(MethodConst.ELECTRIC_QUANTITY_AUTO_COLLECT)
@ConditionalOnProperty(value = "factory", havingValue = "ysg", matchIfMissing = true)
public class ElectricFurnaceOldServiceImpl implements MethodService {
    public static final String ELECTRIC_QUANTITY = "electricQuantity";
    private DeviceMapper deviceMapper;
    private DeviceSensorMapper deviceSensorMapper;
    private CommonService commonService;
    private FurnaceService furnaceService;
    private IndicatorService indicatorService;

    @Async
    @Override
    public void deal(TargetModelEntity targetModel) {
        log.debug("speedAutoCollect开始");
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
            if (sensorEntity != null && sensorEntity.getSensorType().equals(SensorTypeCodeEnum.ELECTRIC_FURNACE_OLD.getCode())) {
                String key = RedisKeyPrefix.DEVICE_SENSOR_VALUE + sensorEntity.getEui() + "_" + entity.getDeviceId();
                //处理指标
                commonService.dealTarget(entity, key);
            }
        }
    }


}



