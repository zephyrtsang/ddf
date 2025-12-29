package com.yelink.inner.service;

import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.service.sensor.SensorService;
import com.yelink.inner.constant.iot.DeviceStatus;
import com.yelink.inner.data.access.JsonObjectEntity;
import com.yelink.inner.provider.SensorHandler;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.stereotype.Component;


/**
 * kafka-设备状态主题 处理器
 * @author shiqidi
 */
@Slf4j
@Component
public class KafkaDeviceStatusHandler {

    @Resource
    private SensorHandler sensorHandler;
    @Resource
    private SensorService sensorService;

    /**
     * 处理设备状态消息
     */
    public void dealRecord(ConsumerRecord<?, ?> record) {
        JsonObjectEntity jsonObjectEntity = JSONObject.parseObject((String) record.value(), JsonObjectEntity.class);
        Boolean online = DeviceStatus.getCodeByName(jsonObjectEntity.getType());
        if(online == null) {
            log.warn("当前消息的采集设备状态无效:{}", jsonObjectEntity.getType());
            return;
        }
        SensorEntity sensor = sensorHandler.getSensorByEui(jsonObjectEntity.getDevName());
        if(sensor == null) {
            log.warn("不存在采集设备:{}", jsonObjectEntity.getDevName());
            return;
        }
        log.warn("采集设备:{} 状态发生改变:{}", jsonObjectEntity.getDevName(), jsonObjectEntity.getType());
        sensor.setOnline(online);
        sensorService.saveOrUpdateByEui(sensor);
    }

}









