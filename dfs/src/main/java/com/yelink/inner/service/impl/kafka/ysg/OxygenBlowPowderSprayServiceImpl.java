package com.yelink.inner.service.impl.kafka.ysg;

import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.device.DevicesStateEnum;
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
 * @author zhuang
 * 吹氧喷粉数据处理
 * @Date 2021/8/04 16:44
 */
@Slf4j
@AllArgsConstructor
@Service("oxygenBlowPowderSpray")
@ConditionalOnProperty(value = "factory", havingValue = "ysg", matchIfMissing = true)
public class OxygenBlowPowderSprayServiceImpl implements SensorDataByKafkaService {
    @Autowired
    private SensorHandler sensorHandler;
    @Autowired
    private KafkaCommonMethod kafkaCommonMethod;

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {

        String sensorValue = getSensorValue(jsonDataEntity);
        // 处理状态
        kafkaCommonMethod.dealState(jsonDataEntity.getDevName(), sensorValue);
        SensorEntity parallelFeedingEntity = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName())
                .deviceId(jsonDataEntity.getTopic())
                .sensorType(SensorTypeCodeEnum.OXYGEN_BLOWING_POWDER_SPRAYING.getCode())
                .sensorTypeName(SensorTypeCodeEnum.OXYGEN_BLOWING_POWDER_SPRAYING.getName())
                .sensorValue(sensorValue)
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .build();
        // 推送
        sensorHandler.accessOrMeasure(parallelFeedingEntity);
        // 推送到队列
        kafkaCommonMethod.pushRedisQueue(jsonDataEntity, sensorValue);
        // 更新设备型号及存储到redis数据库
        sensorHandler.updateDeviceModel(jsonDataEntity, sensorValue);
    }

    /**
     * 粤深钢处理吹氧喷粉的状态
     */
    public String getSensorValue(JsonObjectEntity jsonDataEntity) {
        JSONObject params = jsonDataEntity.getParams();
        List<SensorValueTemplate> sensorValueList = new ArrayList<>();

        for (Map.Entry<String, Object> entry : params.entrySet()) {

            SensorParamEnum sensorParamEnum = SensorParamEnum.getByEname(entry.getKey());
            String value = entry.getValue().toString();
            if (SensorParamEnum.OXYGEN_BLOWING_SWITCH == sensorParamEnum ) {
                if (Constant.YES.equals(entry.getValue())) {
                    value = Constant.OPEN;
                } else {
                    value = Constant.CLOSE;
                }
            }
            if (sensorParamEnum != null) {
                sensorValueList.add(new SensorValueTemplate(sensorParamEnum, value));
                if (SensorParamEnum.OXYGEN_FLOW == sensorParamEnum) {
                    if ("0.1".compareTo(entry.getValue().toString()) < 0) {
                        sensorValueList.add(new SensorValueTemplate(SensorParamEnum.DEVICE_STATE, String.valueOf(DevicesStateEnum.RUNNING.getCode())));
                    } else {
                        sensorValueList.add(new SensorValueTemplate(SensorParamEnum.DEVICE_STATE, String.valueOf(DevicesStateEnum.STOP.getCode())));
                    }
                }
            }
        }
        return JSONObject.toJSONString(sensorValueList);
    }

    @Override
    public void converterAlarm(JsonObjectEntity jsonDataEntity) {
    }
}
