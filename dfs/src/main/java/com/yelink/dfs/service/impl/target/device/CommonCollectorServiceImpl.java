package com.yelink.dfs.service.impl.target.device;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.device.DeviceSensorService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.target.MethodService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author xiong
 * @Date 2021/9/23 11:54
 */
@Slf4j
@AllArgsConstructor
///@Service(MethodConst.COMMON_COLLECTOR)
public class CommonCollectorServiceImpl implements MethodService {

    private DeviceService deviceService;
    private DeviceSensorService deviceSensorService;
    private CommonService commonService;
    private RedisTemplate redisTemplate;

    @Async
    @Override
    public void deal(TargetModelEntity targetModel) {
        log.debug("commonCollectorAutoCollect开始");
        //拿到对应模块下的所有设备
        List<DeviceEntity> list = JSON.parseArray((String) redisTemplate.opsForValue().get(RedisKeyPrefix.MODEL_DEVCIE_LIST + targetModel.getModelId()), DeviceEntity.class);
        if (CollectionUtils.isEmpty(list)) {
            LambdaQueryWrapper<DeviceEntity> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(DeviceEntity::getModelId, targetModel.getModelId());
            list = deviceService.list(queryWrapper);
            redisTemplate.opsForValue().set(RedisKeyPrefix.MODEL_DEVCIE_LIST + targetModel.getModelId(), JSON.toJSONString(list), 1, TimeUnit.HOURS);
        }
        for (DeviceEntity entity : list) {
            dealDeviceTarget(entity, targetModel.getTargetName());
        }
    }

    /**
     * 将设备记录数据插入各个指标记录表
     *
     * @param entity
     * @param targetName
     */
    private void dealDeviceTarget(DeviceEntity entity, String targetName) {
        // 查到设备关联的采集设备
//        List<SensorEntity> sensorEntities = deviceSensorService.getSensorByDeviceId(entity.getDeviceId());
        //处理指标
//        sensorEntities.stream().filter(sensorEntity -> sensorEntity != null
//                        && sensorEntity.getSensorType().equals(SensorTypeCodeEnum.COMMON_COLLECTOR.getCode()))
//                .map(sensorEntity -> RedisKeyPrefix.DEVICE_SENSOR_VALUE + sensorEntity.getEui() + "_" + entity.getDeviceId())
//                .forEachOrdered(key -> commonService.dealTarget(entity, key));

        String deviceTargetQueueKey = RedisKeyPrefix.getDeviceTargetQueueKey(entity.getDeviceId(), targetName);
        commonService.dealCommonTarget(entity, deviceTargetQueueKey);
    }
}
