package com.yelink.inner.service.impl.kafka;

import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.device.DeviceSensorEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.service.common.RedisService;
import com.yelink.dfs.service.device.DeviceSensorService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.inner.service.SensorTargetService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;


/**
 * @Description: 传感器数据转化指标
 * @Author: zengzhengfu
 * @Date: 2021/3/1
 */
@Slf4j
@Service
@AllArgsConstructor
public class SensorTargetServiceImpl implements SensorTargetService {
    private RedisTemplate redisTemplate;
    private WorkPropertise workPropertise;
    private RedisService redisService;
    private DeviceSensorService deviceSensorService;

    private static final String SENSOR_STATE_PREFIX = ModelEnum.SENSOR.name().toUpperCase() + RedisKeyPrefix._STATE_;
    private static final String SENSOR_COUNT_PREFIX = ModelEnum.SENSOR.name().toUpperCase() + RedisKeyPrefix._COUNT_;
    //private static final String SENSOR_TODAY_COUNT_PREFIX = ModelEnum.SENSOR.name().toUpperCase() + RedisKeyPrefix._TODAY_COUNT_;

    @Override
    public void parseWristBandTarget(SensorEntity entity) {
        ValueOperations valueOperations = redisTemplate.opsForValue();
        if (entity.getObjectState() == workPropertise.getSensorStop()) {
            valueOperations.set(SENSOR_STATE_PREFIX + entity.getEui(), workPropertise.getSensorStop());
        } else {
            //运行、暂停态加过期时间
            valueOperations.set(SENSOR_STATE_PREFIX + entity.getEui(), entity.getObjectState(), workPropertise.getMaxCounterInterval(), TimeUnit.MILLISECONDS);
        }
        pushIntoRedisQueue(entity);
    }

    @Override
    public void pushIntoRedisQueue(SensorEntity entity) {
        // 存储到Redis，key为deviceId
        /*String key = RedisKeyPrefix.SENSOR_VALUE_ + entity.getEui();
        redisService.pushData(key, entity.getSensorValue());*/

        // 获取采集器绑定的生产设备（可能为一对多）
        List<DeviceSensorEntity> list = deviceSensorService.getDeviceSensorEntity(entity.getEui());
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        for (DeviceSensorEntity deviceSensorEntity : list) {
            // 对每一条绑定的数据推送到不同的队列中
            // 存储到Redis，key为eui + deviceId
            String key = RedisKeyPrefix.DEVICE_SENSOR_VALUE + deviceSensorEntity.getEui() + "_" + deviceSensorEntity.getDeviceId();
            redisService.pushData(key, entity.getSensorValue());
        }
    }

    @Override
    public void parseInnerCounterTarget(String eui, Double count, Double lastCount) {
        /*List<SensorValueTemplate> sensorValueTemplates = JSON.parseArray(entity.getSensorValue(), SensorValueTemplate.class);
        Double count = null;
        for (SensorValueTemplate template : sensorValueTemplates) {
            if (template.getEname().equals(SensorParamEnum.COUNTER_COUNT.getEname())) {
                count = Double.parseDouble(template.getValue());
            }
        }*/

        //取出之前的记录
        if (lastCount == null || count.intValue() != lastCount.intValue()) {
            //第一次插入 或者 不相等，则插入最新的一条
            redisTemplate.opsForValue().set(SENSOR_STATE_PREFIX + eui, workPropertise.getSensorRunning(), workPropertise.getMaxCounterInterval(), TimeUnit.MILLISECONDS);
        }
    }

    private static long getTodayRemainTime() {
        Date date = DateUtil.addDate(DateUtil.getDayBegin(new Date()), 1);
        return date.getTime() - System.currentTimeMillis();
    }
}


