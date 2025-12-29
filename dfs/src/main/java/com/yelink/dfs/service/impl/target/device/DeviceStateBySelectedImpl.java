package com.yelink.dfs.service.impl.target.device;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.device.DevicesStateEnum;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.DeviceSensorEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.mapper.device.DeviceMapper;
import com.yelink.dfs.mapper.device.DeviceSensorMapper;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.target.DeviceStateCommonService;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author yejiarun
 * @date 2021/3/13 10:33
 */

@AllArgsConstructor
@Service(MethodConst.DEVICE_STATE_BY_SELECTED)
public class DeviceStateBySelectedImpl implements MethodService {

    private RedisTemplate<String, Object> redisTemplate;
    private WorkPropertise workPropertise;
    private DeviceMapper deviceMapper;
    private DeviceSensorMapper deviceSensorMapper;
    private DictService dictService;
    private DeviceStateCommonService deviceStateCommonService;

    @Async
    @Override
    public void deal(TargetModelEntity targetModel) {
        QueryWrapper<DeviceEntity> qw = new QueryWrapper<>();
        qw.lambda().eq(DeviceEntity::getModelId, targetModel.getModelId());
        List<DeviceEntity> list = deviceMapper.selectList(qw);

        Date now = new Date();
        Date outputBeginTime = dictService.getDayOutputBeginTime(now);
        Date recordDate = dictService.getRecordDate(now);
        String recordDateStr = DateUtil.format(recordDate, DateUtil.DATE_FORMAT);

        for (DeviceEntity entity : list) {
            dealDeviceState(entity, targetModel,now, recordDateStr, outputBeginTime);
        }
    }

    private void dealDeviceState(DeviceEntity entity, TargetModelEntity targetModel, Date now, String recordDateStr, Date outputBeginTime) {
        Integer deviceId = entity.getDeviceId();
        //TODO 判断当前设备状态
        List<DeviceSensorEntity> sensorList = getDeviceSensorByDeviceId(deviceId);

        Integer stateBySensor = workPropertise.getSensorStop();
        for (DeviceSensorEntity deviceSensor : sensorList) {
            //组装key
            String key = ModelEnum.SENSOR.getType().toUpperCase() + RedisKeyPrefix._STATE_ + deviceSensor.getEui();
            Integer state = (Integer) redisTemplate.opsForValue().get(key);
            //通过传感器/设备得出状态
            stateBySensor = calculateDeviceState(stateBySensor, state);
        }

        //缓存查询当前工位状态
        String stateKey = ModelEnum.DEVICE.getType().toUpperCase() + RedisKeyPrefix._STATE_ + deviceId;
        String stateChangeTimeKey = ModelEnum.DEVICE.getType().toUpperCase() + RedisKeyPrefix._STATE_CHANGE_ + deviceId;
        Integer cacheDeviceState = (Integer) redisTemplate.opsForValue().get(stateKey);
        if (cacheDeviceState == null) {
            cacheDeviceState = DevicesStateEnum.STOP.getCode();
        }
        Integer state = null;
        boolean updateRedis = true;
        if (stateBySensor == workPropertise.getSensorRunning() && cacheDeviceState == DevicesStateEnum.RUNNING.getCode()) {
            state = DevicesStateEnum.RUNNING.getCode();
            updateRedis = false;
        }
        if (stateBySensor == workPropertise.getSensorRunning() && cacheDeviceState == DevicesStateEnum.SUSPEND.getCode()) {
            state = DevicesStateEnum.RUNNING.getCode();
            updateRedis = true;
        }
        if (stateBySensor == workPropertise.getSensorRunning() && cacheDeviceState == DevicesStateEnum.STOP.getCode()) {
            state = DevicesStateEnum.RUNNING.getCode();
            updateRedis = true;
        }
        if (stateBySensor == workPropertise.getSensorStop() && cacheDeviceState == DevicesStateEnum.RUNNING.getCode()) {
            state = DevicesStateEnum.SUSPEND.getCode();
            updateRedis = true;
        }
        if (stateBySensor == workPropertise.getSensorStop() && cacheDeviceState == DevicesStateEnum.SUSPEND.getCode()) {
            //TODO 如果当天开过机，就只有运行、暂停，所以即使传感器状态为停止，设备依然是暂停，直到次日缓存过期
            state = DevicesStateEnum.SUSPEND.getCode();
            updateRedis = false;
        }
        if (stateBySensor == workPropertise.getSensorStop() && cacheDeviceState == DevicesStateEnum.STOP.getCode()) {
            state = DevicesStateEnum.STOP.getCode();
            updateRedis = false;
        }
        //更新缓存中的状态和数据库状态
        if (updateRedis) {
            //TODO 此处设置第二天工厂开始前过期，在次日传感器状态为停止，缓存也已过期，则表明当天没有开机，直到传感器状态变成运行
            Date tomorrowBeginTime = DateUtil.addDate(dictService.getDayOutputBeginTime(now), 1);
            long currentTimeMillis = System.currentTimeMillis();
            long restTime = tomorrowBeginTime.getTime() - currentTimeMillis;
            redisTemplate.opsForValue().set(stateKey, state, restTime, TimeUnit.MILLISECONDS);
            redisTemplate.opsForValue().set(stateChangeTimeKey, currentTimeMillis);
        }

        deviceStateCommonService.dealDeviceStateAndDuration(targetModel, recordDateStr, outputBeginTime, now, state, entity);
    }

    /**
     * 通过deviceId查询绑定的传感器
     *
     * @param deviceId
     * @return
     */
    private List<DeviceSensorEntity> getDeviceSensorByDeviceId(Integer deviceId) {
        QueryWrapper<DeviceSensorEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(DeviceSensorEntity::getDeviceId, deviceId);
        return deviceSensorMapper.selectList(wrapper);
    }

    private Integer calculateDeviceState(Integer stateTemp, Integer state) {
        if (stateTemp == null) {
            stateTemp = workPropertise.getSensorStop();
        }
        //如果是传感器，判断方法为：有一个是运行中，则运行，其他情况则是停止
        if (state == null) {
            state = workPropertise.getSensorStop();
        }
        if (workPropertise.getSensorRunning() == stateTemp || workPropertise.getSensorRunning() == state) {
            return workPropertise.getSensorRunning();
        }
        return workPropertise.getSensorStop();
    }

}
