package com.yelink.inner.service.impl.kafka.yangzj;

import com.alibaba.fastjson.JSON;
import com.yelink.dfs.constant.sensor.SensorParamEnum;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.inner.data.access.JsonObjectEntity;
import com.yelink.inner.data.access.SensorValueTemplate;
import com.yelink.inner.provider.SensorHandler;
import com.yelink.inner.service.SensorDataByKafkaService;
import com.yelink.inner.service.impl.kafka.KafkaCommonMethod;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author xiong
 * 贴标机数据处理
 * @Date 2021/5/24 19:38
 */
@Slf4j
@AllArgsConstructor
@Service("labelingMachine")
@ConditionalOnProperty(value = "factory", havingValue = "yzj", matchIfMissing = true)
public class LabelingMachineServiceImpl implements SensorDataByKafkaService {
    private static final String STATE = "State";
    @Autowired
    private SensorHandler sensorHandler;
    @Autowired
    private KafkaCommonMethod kafkaCommonMethod;

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {
        String sensorValue = kafkaCommonMethod.getSensorValue(jsonDataEntity);
        // 处理状态
        kafkaCommonMethod.dealState(jsonDataEntity.getDevName(), sensorValue);

        List<SensorValueTemplate> templates = JSON.parseArray(sensorValue, SensorValueTemplate.class);
        for (SensorValueTemplate template : templates) {
            if (template.getEname().equals(SensorParamEnum.RUNNING_STATE.getEname())) {
                dealState(jsonDataEntity, template);
            }
        }

        SensorEntity labelingMachineEntity = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName())
                .deviceId(jsonDataEntity.getTopic())
                .sensorValue(sensorValue)
                .sensorType(SensorTypeCodeEnum.LABELING_MACHINE.getCode())
                .sensorTypeName(SensorTypeCodeEnum.LABELING_MACHINE.getName())
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .build();
        // 推送
        sensorHandler.accessOrMeasure(labelingMachineEntity);
        // 推送到队列
        kafkaCommonMethod.pushRedisQueue(jsonDataEntity, sensorValue);
        // 更新设备型号及存储到redis数据库
        sensorHandler.updateDeviceModel(jsonDataEntity, sensorValue);
    }

    @Override
    public void converterAlarm(JsonObjectEntity jsonDataEntity) {

    }


    private void dealState(JsonObjectEntity jsonDataEntity, SensorValueTemplate template) {
        List<SensorValueTemplate> sensorValueList = new ArrayList<>();
        sensorValueList.add(template);
        String sensorValue = JSON.toJSONString(sensorValueList);
        SensorEntity tunnelOvenStateEntity = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName() + STATE)
                .deviceId(jsonDataEntity.getTopic())
                .sensorValue(sensorValue)
                .sensorType(SensorTypeCodeEnum.LABELING_MACHINE_STATE.getCode())
                .sensorTypeName(SensorTypeCodeEnum.LABELING_MACHINE_STATE.getName())
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .build();
        // 推送
        sensorHandler.accessOrMeasure(tunnelOvenStateEntity);
        kafkaCommonMethod.dealState(tunnelOvenStateEntity.getEui(), sensorValue);
    }
}
