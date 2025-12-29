package com.yelink.inner.service.impl.kafka.yangzj;

import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.constant.target.TargetConst;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.service.impl.common.WorkPropertise;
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
 * @author zengzhengfu
 * 捡漏机数据处理
 * @Date 2021/5/24 19:38
 */
@Slf4j
@AllArgsConstructor
@Service("leakPicker")
@ConditionalOnProperty(value = "factory", havingValue = "yzj", matchIfMissing = true)
public class LeakPickerServiceImpl implements SensorDataByKafkaService {
    @Autowired
    private SensorHandler sensorHandler;
    @Autowired
    private KafkaCommonMethod kafkaCommonMethod;
    @Autowired
    private WorkPropertise workPropertise;

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {
        // 独立的捡漏机
        String sensorValue = kafkaCommonMethod.getSensorValue(jsonDataEntity);
        // 处理状态
        kafkaCommonMethod.dealState(jsonDataEntity.getDevName(), sensorValue);
        messagePush(jsonDataEntity, sensorValue);
    }

    /**
     * 消息推送
     *
     * @param
     * @return
     */
    public void messagePush(JsonObjectEntity jsonDataEntity, String sensorValue) {
        // 针对处理灯检hv1~hv4的指标数据
        if (jsonDataEntity.getProductKey().equals(workPropertise.getLampExaminersTopic())) {
            String newEui = jsonDataEntity.getDevName() + TargetConst.LEAK_PICKER;
            String oldEui = jsonDataEntity.getDevName();
            jsonDataEntity.setDevName(newEui);
            SensorEntity lampLabelingMachineEntity = SensorEntity.builder()
                    .eui(newEui)
                    .deviceId(jsonDataEntity.getTopic())
                    .sensorValue(sensorValue)
                    .sensorType(SensorTypeCodeEnum.LEAK_PICKER.getCode())
                    .sensorTypeName(SensorTypeCodeEnum.LEAK_PICKER.getName())
                    .arriveTime(new Date())
                    .eventTime(jsonDataEntity.getDate())
                    .build();
            // 推送
            sensorHandler.accessOrMeasure(lampLabelingMachineEntity);
            // 推送到队列
            kafkaCommonMethod.pushRedisQueue(jsonDataEntity, sensorValue);
            jsonDataEntity.setDevName(oldEui);
        } else {
            SensorEntity labelingMachineEntity = SensorEntity.builder()
                    .eui(jsonDataEntity.getDevName())
                    .deviceId(jsonDataEntity.getTopic())
                    .sensorValue(sensorValue)
                    .sensorType(SensorTypeCodeEnum.LEAK_PICKER.getCode())
                    .sensorTypeName(SensorTypeCodeEnum.LEAK_PICKER.getName())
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
    }

    @Override
    public void converterAlarm(JsonObjectEntity jsonDataEntity) {

    }
}
