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
 * 洗瓶机数据处理
 * @Date 2021/5/24 19:44
 */
@Slf4j
@AllArgsConstructor
@Service("bottleWashingMachine")
@ConditionalOnProperty(value = "factory", havingValue = "yzj", matchIfMissing = true)
public class BottleWashingMachineServiceImpl implements SensorDataByKafkaService {
    @Autowired
    private SensorHandler sensorHandler;
    @Autowired
    private KafkaCommonMethod kafkaCommonMethod;

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {

        String sensorValue = kafkaCommonMethod.getSensorValue(jsonDataEntity);
        // 处理状态
        kafkaCommonMethod.dealState(jsonDataEntity.getDevName(), sensorValue);
        SensorEntity bottleWashingMachineEntity = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName())
                .deviceId(jsonDataEntity.getTopic())
                .sensorType(SensorTypeCodeEnum.BOTTLE_WASHING_MACHINE.getCode())
                .sensorTypeName(SensorTypeCodeEnum.BOTTLE_WASHING_MACHINE.getName())
                .sensorValue(sensorValue)
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .build();
        // 推送
        sensorHandler.accessOrMeasure(bottleWashingMachineEntity);
        // 推送到队列
        kafkaCommonMethod.pushRedisQueue(jsonDataEntity, sensorValue);
        // 更新设备型号及存储到redis数据库
        sensorHandler.updateDeviceModel(jsonDataEntity, sensorValue);
    }

    @Override
    public void converterAlarm(JsonObjectEntity jsonDataEntity) {
        kafkaCommonMethod.occurAlarm(jsonDataEntity);
    }
}
