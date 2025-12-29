package com.yelink.inner.service.impl.kafka.aws;

import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.service.management.ScanWeightService;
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
 * @author yejairun
 * @Date 2022/03/04 14:13
 * 称重机设备对接
 */
@Slf4j
@AllArgsConstructor
@Service("weighingMachine")
@ConditionalOnProperty(value = "factory", havingValue = "aws", matchIfMissing = true)
public class WeighingMachineServiceImpl implements SensorDataByKafkaService {

    @Autowired
    private SensorHandler sensorHandler;
    @Autowired
    private KafkaCommonMethod kafkaCommonMethod;
    @Autowired
    private ScanWeightService scanWeightService;

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {
        //处理参数
        //iot推过来的只有重量，没有单位，也就没必要单独处理了
        String sensorValue = kafkaCommonMethod.getSensorValue(jsonDataEntity);
        // 构造SensorEntity对象
        SensorEntity sensorEntity = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName())
                .deviceId(jsonDataEntity.getTopic())
                .sensorValue(sensorValue)
                .sensorType(SensorTypeCodeEnum.WEIGHING_MACHINE.getCode())
                .sensorTypeName(SensorTypeCodeEnum.WEIGHING_MACHINE.getName())
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .build();
        // 推送到数据库的sensor表
        sensorHandler.accessOrMeasure(sensorEntity);
        // 包装管理处理称重消息
        scanWeightService.handleWeighingMessage(sensorEntity);
    }


    @Override
    public void converterAlarm(JsonObjectEntity jsonDataEntity) {
        kafkaCommonMethod.occurAlarm(jsonDataEntity);
    }

}



