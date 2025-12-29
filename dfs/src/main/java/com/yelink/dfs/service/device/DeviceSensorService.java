package com.yelink.dfs.service.device;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.device.DeviceSensorEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;

import java.util.List;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-03 17:10
 */
public interface DeviceSensorService extends IService<DeviceSensorEntity> {

    List<String> getEuisByDeviceId(Integer deviceId);

    /**
     * 获取采集器绑定的生产设备列表（可能为一对多）
     *
     * @param eui
     * @return
     */
    List<DeviceSensorEntity> getDeviceSensorEntity(String eui);

    List<Integer> getDeviceIdsBySensor(String eui);

    List<SensorEntity> getSensorByDeviceId(Integer deviceId);

    void resetDeviceSensorIntoRedis();

}
