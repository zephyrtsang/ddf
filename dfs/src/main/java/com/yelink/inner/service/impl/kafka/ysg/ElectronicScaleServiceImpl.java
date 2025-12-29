package com.yelink.inner.service.impl.kafka.ysg;

import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.constant.sensor.SensorParamEnum;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.constant.target.TargetConst;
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
import java.util.Map;

/**
 * @author zhuang
 * 电子秤数据处理
 * @Date 2021/8/04 16:44
 */
@Slf4j
@AllArgsConstructor
@Service("electronicScale")
@ConditionalOnProperty(value = "factory", havingValue = "ysg", matchIfMissing = true)
public class ElectronicScaleServiceImpl implements SensorDataByKafkaService {
    @Autowired
    private SensorHandler sensorHandler;
    @Autowired
    private KafkaCommonMethod kafkaCommonMethod;

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {

        String sensorValue = getSensorValue(jsonDataEntity);
        SensorEntity electronicScaleEntity = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName())
                .deviceId(jsonDataEntity.getTopic())
                .sensorType(SensorTypeCodeEnum.ELECTRONIC_SCALE.getCode())
                .sensorTypeName(SensorTypeCodeEnum.ELECTRONIC_SCALE.getName())
                .sensorValue(sensorValue)
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .build();
        // 推送
        sensorHandler.accessOrMeasure(electronicScaleEntity);
        // 推送到队列
        kafkaCommonMethod.pushRedisQueue(jsonDataEntity, sensorValue);
        // 更新设备型号及存储到redis数据库
        sensorHandler.updateDeviceModel(jsonDataEntity, sensorValue);
    }

    private String getSensorValue(JsonObjectEntity jsonDataEntity) {
        JSONObject params = jsonDataEntity.getParams();
        List<SensorValueTemplate> sensorValueList = new ArrayList<>();
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            if (entry.getKey().equals(TargetConst.ALLOY_ADDITION_WEIGHT)) {
                String key = entry.getKey();
                String value = String.valueOf(entry.getValue());
                SensorParamEnum sensorParamEnum = SensorParamEnum.getByEname(key);
                if (sensorParamEnum != null) {
                    sensorValueList.add(new SensorValueTemplate(sensorParamEnum, value));
                }
            }
        }
        return JSONObject.toJSONString(sensorValueList);
    }

    @Override
    public void converterAlarm(JsonObjectEntity jsonDataEntity) {
    }
}
