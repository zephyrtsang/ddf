package com.yelink.inner.service.impl.kafka.yangzj;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.constant.Constant;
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
import java.util.Map;

/**
 * @author xiong
 * 空调系统数据处理
 * @Date 2021/7/13 20:47
 */
@Slf4j
@AllArgsConstructor
@Service("airConditioningSystem")
@ConditionalOnProperty(value = "factory", havingValue = "yzj", matchIfMissing = true)
public class AirConditioningSystemServiceImpl implements SensorDataByKafkaService {
    @Autowired
    private SensorHandler sensorHandler;
    @Autowired
    private KafkaCommonMethod kafkaCommonMethod;

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {
        String sensorValue = getSensorValue(jsonDataEntity);
        SensorEntity airConditioningSystemEntity = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName())
                .deviceId(jsonDataEntity.getTopic())
                .sensorValue(sensorValue)
                .sensorType(SensorTypeCodeEnum.AIR_CONDITIONING_SYSTEM.getCode())
                .sensorTypeName(SensorTypeCodeEnum.AIR_CONDITIONING_SYSTEM.getName())
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .build();
        // 推送
        sensorHandler.accessOrMeasure(airConditioningSystemEntity);
        // 推送到队列
        kafkaCommonMethod.pushRedisQueue(jsonDataEntity, sensorValue);
        // 更新设备型号及存储到redis数据库
        sensorHandler.updateDeviceModel(jsonDataEntity, sensorValue);
    }

    private String getSensorValue(JsonObjectEntity jsonDataEntity) {
        // 获取sensorValue值
        JSONObject params = jsonDataEntity.getParams();
        // 获取设备指标list列表
        JSONArray jsonArray = params.getJSONArray(Constant.LIST);
        List<SensorValueTemplate> sensorValueList = new ArrayList<>();
        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject jsonObject = jsonArray.getJSONObject(i);
            for (Map.Entry<String, Object> entry : jsonObject.entrySet()) {
                String value = String.valueOf(entry.getValue());
                SensorParamEnum sensorParamEnum = SensorParamEnum.getByEname(entry.getKey());
                if (sensorParamEnum != null) {
                    sensorValueList.add(new SensorValueTemplate(sensorParamEnum, value));
                }
            }
        }
        return JSON.toJSONString(sensorValueList);
    }


    @Override
    public void converterAlarm(JsonObjectEntity jsonDataEntity) {

    }
}
