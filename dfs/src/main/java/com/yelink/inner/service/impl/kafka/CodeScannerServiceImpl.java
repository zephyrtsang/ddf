package com.yelink.inner.service.impl.kafka;

import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.service.management.ScanWeightService;
import com.yelink.inner.data.access.JsonObjectEntity;
import com.yelink.inner.provider.SensorHandler;
import com.yelink.inner.service.SensorDataByKafkaService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @author yejiarun
 * @Date 2022/03/04 14:13
 * 扫码器设备数据处理
 */
@Slf4j
@AllArgsConstructor
@Service("codeScanner")
public class CodeScannerServiceImpl implements SensorDataByKafkaService {

    @Autowired
    private SensorHandler sensorHandler;
    @Autowired
    private KafkaCommonMethod kafkaCommonMethod;
    @Autowired
    private ScanWeightService scanWeightService;

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {
        //处理参数
        String sensorValue = kafkaCommonMethod.getSensorValueByTargetModel(jsonDataEntity);
        // 构造SensorEntity对象
        SensorEntity sensorEntity = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName())
                .deviceId(jsonDataEntity.getTopic())
                .sensorValue(sensorValue)
                .sensorType(SensorTypeCodeEnum.CODE_SCANNER.getCode())
                .sensorTypeName(SensorTypeCodeEnum.CODE_SCANNER.getName())
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .build();
        // 推送到数据库的sensor表
        sensorHandler.accessOrMeasure(sensorEntity);
        // 就不推送到redis队列了吧,又不用处理
//        kafkaCommonMethod.pushRedisQueue(jsonDataEntity, sensorValue);
        //包装管理处理扫码消息
        scanWeightService.handleCodeScannerMessage(sensorEntity);
    }


    @Override
    public void converterAlarm(JsonObjectEntity jsonDataEntity) {
        kafkaCommonMethod.occurAlarm(jsonDataEntity);
    }
}



