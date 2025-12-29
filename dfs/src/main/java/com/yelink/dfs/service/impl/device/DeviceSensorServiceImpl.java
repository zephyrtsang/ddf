package com.yelink.dfs.service.impl.device;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.device.DeviceSensorEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.mapper.device.DeviceSensorMapper;
import com.yelink.dfs.service.device.DeviceSensorService;
import com.yelink.dfs.service.sensor.SensorService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-03 17:10
 */
@Service
public class DeviceSensorServiceImpl extends ServiceImpl<DeviceSensorMapper, DeviceSensorEntity> implements DeviceSensorService {

    @Autowired
    protected RedisTemplate redisTemplate;
    @Autowired
    protected SensorService sensorService;

    @Override
    public List<String> getEuisByDeviceId(Integer deviceId) {
        List<DeviceSensorEntity> list = this.lambdaQuery().eq(DeviceSensorEntity::getDeviceId, deviceId).list();
        return list.stream().map(DeviceSensorEntity::getEui).collect(Collectors.toList());
    }

    @Override
    public List<DeviceSensorEntity> getDeviceSensorEntity(String eui) {
        return this.lambdaQuery().eq(DeviceSensorEntity::getEui, eui).list();
    }

    @Override
    public List<Integer> getDeviceIdsBySensor(String eui) {
        //键: SENSOR_DEVICE_LIST:eui   值:deviceId1,deviceId2...
        String sensorDeviceKey = RedisKeyPrefix.getSensorDeviceKey(eui);
        String deviceIds = (String) redisTemplate.opsForValue().get(sensorDeviceKey);
        if (StringUtils.isBlank(deviceIds)) {
            List<DeviceSensorEntity> deviceSensorEntity = getDeviceSensorEntity(eui);
            if (CollectionUtils.isEmpty(deviceSensorEntity)) {
                return new ArrayList<>();
            }
            deviceIds = deviceSensorEntity.stream().map(o -> String.valueOf(o.getDeviceId())).collect(Collectors.joining(Constant.SEP));

            redisTemplate.opsForValue().set(sensorDeviceKey, deviceIds, 1, TimeUnit.HOURS);
        }
        return Arrays.stream(deviceIds.split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
    }

    @Override
    public List<SensorEntity> getSensorByDeviceId(Integer deviceId) {
        //键: DEVICE_SENSOR_LIST:deviceId   值:sensorEntity1,sensorEntity2...
        String deviceSensorKey = RedisKeyPrefix.getDeviceSensorKey(String.valueOf(deviceId));
        List<SensorEntity> sensors = (List) redisTemplate.opsForValue().get(deviceSensorKey);
        if (CollectionUtils.isEmpty(sensors)) {
            List<String> euis = getEuisByDeviceId(deviceId);
            if (CollectionUtils.isEmpty(euis)) {
                return new ArrayList<>();
            }
            sensors = sensorService.lambdaQuery()
                    .select(SensorEntity::getEui, SensorEntity::getSensorType)
                    .in(SensorEntity::getEui, euis).list();
            if (CollectionUtils.isEmpty(sensors)) {
                return new ArrayList<>();
            }
            redisTemplate.opsForValue().set(deviceSensorKey, sensors, 1, TimeUnit.HOURS);
        }
        return sensors;
    }

    @Override
    public void resetDeviceSensorIntoRedis() {
        redisTemplate.delete(redisTemplate.keys(RedisKeyPrefix.getSensorDeviceKey("*")));
        redisTemplate.delete(redisTemplate.keys(RedisKeyPrefix.getDeviceSensorKey("*")));
    }

}
