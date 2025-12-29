package com.yelink.dfs.mapper.device;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.DeviceSensorEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * DeviceSensorMapper
 *
 * @author zengzhengfu
 * @Date 2021-03-03 17:10
 */
@Repository
public interface DeviceSensorMapper extends BaseMapper<DeviceSensorEntity> {
    /**
     * 通过设备id查询出关联的采集器
     *
     * @param deviceId
     * @return
     */
    List<SensorEntity> getSensorByDeviceId(Integer deviceId);

    /**
     * 通过设备id查询出关联的采集器
     *
     * @param deviceIds
     * @param sensorType 采集设备类型
     * @return
     */
    List<String> getSensorByDeviceIdsAndSensorType(Integer[] deviceIds, Integer[] sensorType);

    /**
     * 查询符合关系的采集器信息
     *
     * @param eui
     * @param deviceId
     * @return
     */
    SensorEntity getSensorByDeviceIdAndEui(String eui, Integer deviceId);

    /**
     * 通过设备id、采集器类型查询出关联的采集器
     *
     * @param deviceId
     * @param sensorType 可不传
     * @return
     */
    List<SensorEntity> getSensorByDeviceIdAndSensorType(Integer deviceId, Integer sensorType);


    /**
     * 通过eui查询生产设备
     *
     * @param eui
     * @return
     */
    List<DeviceEntity> getDevicesByEui(String eui);

    /**
     * 通过设备id、计数指标查询采集器eui
     *
     * @param deviceId
     * @param targetName
     * @return
     */
    String getEuiByDeviceIdAndTarget(Integer deviceId, String targetName);

    /**
     * 查询直接绑定设备的计数器
     *
     * @param deviceId
     * @param code
     * @return
     */
    String getCounterByDeviceId(Integer deviceId, Integer code);
}
