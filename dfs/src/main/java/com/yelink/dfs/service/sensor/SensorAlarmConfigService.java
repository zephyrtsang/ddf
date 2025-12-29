package com.yelink.dfs.service.sensor;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.sensor.SensorAlarmConfigEntity;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-02-22 17:29
 */
public interface SensorAlarmConfigService extends IService<SensorAlarmConfigEntity> {
    /**
     * 通过eui获取传感器告警设置
     *
     * @param eui
     * @return
     */
    SensorAlarmConfigEntity getByEui(String eui);

    /**
     * 获取传感器默认告警设置
     *
     * @return
     */
    SensorAlarmConfigEntity defaultConfig();


}
