package com.yelink.dfs.service.sensor;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.sensor.SensorRelatedEntity;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2022-03-04 22:36
 */
public interface SensorRelatedService extends IService<SensorRelatedEntity> {

    /**
     * 获取绑定的采集器
     *
     * @param sensorId
     * @return
     */
    SensorRelatedEntity getRelatedSensors(Integer sensorId);
}
