package com.yelink.inner.service.impl.kafka.yangzj;

import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.constant.sensor.SensorParamEnum;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfscommon.utils.MathUtil;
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
 * @author xiong
 * 通风灭菌柜数据处理
 * @Date 2021/5/24 19:22
 */
@Slf4j
@AllArgsConstructor
@Service("ventilationSterilizedCabinet")
@ConditionalOnProperty(value = "factory", havingValue = "yzj", matchIfMissing = true)
public class VentilationSterilizedCabinetServiceImpl implements SensorDataByKafkaService {
    @Autowired
    private SensorHandler sensorHandler;
    @Autowired
    private KafkaCommonMethod kafkaCommonMethod;

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {
        String sensorValue = getSensorValue(jsonDataEntity);
        // 处理状态
        kafkaCommonMethod.dealState(jsonDataEntity.getDevName(), sensorValue);

        SensorEntity ventilationSterilizedCabinetEntity = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName())
                .deviceId(jsonDataEntity.getTopic())
                .sensorValue(sensorValue)
                .sensorType(SensorTypeCodeEnum.VENTILATION_STERILIZED_CABINET.getCode())
                .sensorTypeName(SensorTypeCodeEnum.VENTILATION_STERILIZED_CABINET.getName())
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .build();
        // 推送
        sensorHandler.accessOrMeasure(ventilationSterilizedCabinetEntity);
        // 推送到队列
        kafkaCommonMethod.pushRedisQueue(jsonDataEntity, sensorValue);
        // 更新设备型号及存储到redis数据库
        sensorHandler.updateDeviceModel(jsonDataEntity, sensorValue);
    }

    public String getSensorValue(JsonObjectEntity jsonDataEntity) {
        JSONObject params = jsonDataEntity.getParams();
        List<SensorValueTemplate> sensorValueList = new ArrayList<>();
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            String key = entry.getKey();
            if (!key.equals(SensorParamEnum.FILTER_PRESSURE.getEname()) && !key.equals(SensorParamEnum.CHAMBER_PRESSURE.getEname())) {
                key = key.toLowerCase();
            }
            double aDouble = Double.parseDouble(entry.getValue().toString());
            String value;
            if (key.equals(SensorParamEnum.T1.getEname()) ||
                    key.equals(SensorParamEnum.T2.getEname()) ||
                    key.equals(SensorParamEnum.T3.getEname()) ||
                    key.equals(SensorParamEnum.T6.getEname()) ||
                    key.equals(SensorParamEnum.PT4.getEname()) ||
                    key.equals(SensorParamEnum.PT5.getEname()) ||
                    key.equals(SensorParamEnum.P1.getEname())
            ) {
                value = String.valueOf(MathUtil.round(aDouble / 10, 1));
            } else {
                value = String.valueOf(aDouble);
            }
            SensorParamEnum sensorParamEnum = SensorParamEnum.getByEname(key);
            if (sensorParamEnum != null) {
                sensorValueList.add(new SensorValueTemplate(sensorParamEnum, value));
            }
        }
        return JSONObject.toJSONString(sensorValueList);
    }

    @Override
    public void converterAlarm(JsonObjectEntity jsonDataEntity) {

    }
}
