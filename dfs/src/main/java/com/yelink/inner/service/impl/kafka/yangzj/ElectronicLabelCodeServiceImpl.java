package com.yelink.inner.service.impl.kafka.yangzj;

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
 * 电子标签码
 * @Date 2021/5/24 20:05
 */
@Slf4j
@AllArgsConstructor
@Service("electronicLabelCode")
@ConditionalOnProperty(value = "factory", havingValue = "yzj", matchIfMissing = true)
public class ElectronicLabelCodeServiceImpl implements SensorDataByKafkaService {
    @Autowired
    private SensorHandler sensorHandler;
    @Autowired
    private KafkaCommonMethod kafkaCommonMethod;

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {
        String sensorValue = kafkaCommonMethod.getSensorValue(jsonDataEntity);

        SensorEntity packingEntity = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName())
                .deviceId(jsonDataEntity.getTopic())
                .sensorValue(sensorValue)
                .sensorType(SensorTypeCodeEnum.ELECTRONIC_LABEL_CODE.getCode())
                .sensorTypeName(SensorTypeCodeEnum.ELECTRONIC_LABEL_CODE.getName())
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .build();
        //推送
        sensorHandler.accessOrMeasure(packingEntity);
        //推送到队列
        kafkaCommonMethod.pushRedisQueue(jsonDataEntity, sensorValue);
        // 更新设备型号及存储到redis数据库
        sensorHandler.updateDeviceModel(jsonDataEntity, sensorValue);
    }

    @Override
    public void converterAlarm(JsonObjectEntity jsonDataEntity) {

    }
}
