package com.yelink.inner.service.impl.kafka.aode;

import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.inner.data.access.JsonObjectEntity;
import com.yelink.inner.provider.SensorHandler;
import com.yelink.inner.service.SensorDataByKafkaService;
import com.yelink.inner.service.impl.kafka.KafkaCommonMethod;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @author xiong
 * @Date 2021/9/14 14:13
 * 485采集器设备对接
 */
@Slf4j
@AllArgsConstructor
@Service("collector")
@ConditionalOnProperty(value = "factory", havingValue = "aode", matchIfMissing = true)
public class CollectorServiceImpl implements SensorDataByKafkaService {

    @Autowired
    private SensorHandler sensorHandler;
    @Autowired
    private KafkaCommonMethod kafkaCommonMethod;

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {
        String sensorValue = kafkaCommonMethod.getSensorValue(jsonDataEntity);
        // 处理状态
        kafkaCommonMethod.dealAodeCollectorState(jsonDataEntity.getDevName(), sensorValue);
        SensorEntity collectorEntity = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName())
                .deviceId(jsonDataEntity.getTopic())
                .sensorValue(sensorValue)
                .sensorType(SensorTypeCodeEnum.COLLECTOR.getCode())
                .sensorTypeName(SensorTypeCodeEnum.COLLECTOR.getName())
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .build();
        // 推送到数据库的sensor表
        sensorHandler.accessOrMeasure(collectorEntity);
        // 推送到redis队列
        kafkaCommonMethod.pushRedisQueue(jsonDataEntity, sensorValue);
    }


    @Override
    public void converterAlarm(JsonObjectEntity jsonDataEntity) {
        kafkaCommonMethod.occurAlarm(jsonDataEntity);
    }
}



