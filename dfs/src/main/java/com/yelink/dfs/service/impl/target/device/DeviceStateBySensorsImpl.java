package com.yelink.dfs.service.impl.target.device;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yelink.dfs.constant.RedisKeyPrefix;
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

/**
 * @author zhuang
 * @date 2021/7/6 15:33
 */

@AllArgsConstructor
@Service(MethodConst.DEVICE_STATE_BY_SENSORS)
public class DeviceStateBySensorsImpl implements MethodService {

    private RedisTemplate redisTemplate;
    private WorkPropertise workPropertise;
    private DeviceMapper deviceMapper;
    private DeviceSensorMapper deviceSensorMapper;
    private DeviceStateCommonService deviceStateCommonService;
    private DictService dictService;

    @Async
    @Override
    public void deal(TargetModelEntity targetModel) {
        QueryWrapper<DeviceEntity> qw = new QueryWrapper<>();
        qw.lambda().eq(DeviceEntity::getModelId, targetModel.getModelId());
        List<DeviceEntity> list = deviceMapper.selectList(qw);

        Date now = new Date();
        Date recordDate = dictService.getRecordDate(now);
        Date outputBeginTime = dictService.getDayOutputBeginTime(now);
        String recordDateStr = DateUtil.format(recordDate, DateUtil.DATE_FORMAT);

        for (DeviceEntity entity : list) {
            dealDeviceState(entity, targetModel, now, recordDateStr, outputBeginTime);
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

        deviceStateCommonService.dealDeviceStateAndDuration(targetModel, recordDateStr, outputBeginTime, now, stateBySensor, entity);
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
        //如果是传感器，判断方法为：有一个是运行中，则运行。两个都是停止，则停止。其他情况则是暂停
        if (state == null) {
            state = workPropertise.getSensorStop();
        }
        if (workPropertise.getSensorRunning() == stateTemp || workPropertise.getSensorRunning() == state) {
            return workPropertise.getSensorRunning();
        } else if (workPropertise.getSensorStop() == stateTemp && workPropertise.getSensorStop() == state) {
            return workPropertise.getSensorStop();
        }
        return workPropertise.getSensorPause();
    }

}
