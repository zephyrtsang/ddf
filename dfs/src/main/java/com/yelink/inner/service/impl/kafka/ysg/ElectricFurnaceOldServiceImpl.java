package com.yelink.inner.service.impl.kafka.ysg;

import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.constant.device.DevicesStateEnum;
import com.yelink.dfs.constant.sensor.SensorParamEnum;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.service.device.DeviceSensorService;
import com.yelink.dfs.service.device.DeviceService;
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
 * 电炉设备
 *
 * @author xiong
 * @Date 2021/8/4 10:27
 */
@Slf4j
@AllArgsConstructor
@Service("electricFurnaceOld")
@ConditionalOnProperty(value = "factory", havingValue = "ysg", matchIfMissing = true)
public class ElectricFurnaceOldServiceImpl implements SensorDataByKafkaService {
    @Autowired
    private SensorHandler sensorHandler;
    @Autowired
    private KafkaCommonMethod kafkaCommonMethod;
    @Autowired
    private DeviceSensorService deviceSensorService;
    @Autowired
    private DeviceService deviceService;

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {
//        String sensorValue = kafkaCommonMethod.getSensorValue(jsonDataEntity);
        String sensorValue = getSensorValue(jsonDataEntity);
        // 处理状态
//        kafkaCommonMethod.dealLcmState(jsonDataEntity.getDevName(), sensorValue);
        // 处理状态
        kafkaCommonMethod.dealState(jsonDataEntity.getDevName(), sensorValue);
        SensorEntity electricFurnace = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName())
                .deviceId(jsonDataEntity.getTopic())
                .sensorValue(sensorValue)
                .sensorType(SensorTypeCodeEnum.ELECTRIC_FURNACE_OLD.getCode())
                .sensorTypeName(SensorTypeCodeEnum.ELECTRIC_FURNACE_OLD.getName())
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .build();
        // 推送
        sensorHandler.accessOrMeasure(electricFurnace);
        // 推送到队列
        kafkaCommonMethod.pushRedisQueue(jsonDataEntity, sensorValue);
    }


    /**
     * 粤深钢处理电炉的状态
     */
    public String getSensorValue(JsonObjectEntity jsonDataEntity) {
        JSONObject params = jsonDataEntity.getParams();
        List<SensorValueTemplate> sensorValueList = new ArrayList<>();

        for (Map.Entry<String, Object> entry : params.entrySet()) {

            SensorParamEnum sensorParamEnum = SensorParamEnum.getByEname(entry.getKey());
            if (sensorParamEnum != null) {
                sensorValueList.add(new SensorValueTemplate(sensorParamEnum, entry.getValue().toString()));
                if (SensorParamEnum.PHASE_CURRENT_A.equals(sensorParamEnum)) {
                    if ("5".compareTo(entry.getValue().toString()) < 0) {
                        sensorValueList.add(new SensorValueTemplate(SensorParamEnum.DEVICE_STATE, String.valueOf(DevicesStateEnum.RUNNING.getCode())));
                    } else {
                        sensorValueList.add(new SensorValueTemplate(SensorParamEnum.DEVICE_STATE, String.valueOf(DevicesStateEnum.STOP.getCode())));
                    }
                    continue;
                } else if (SensorParamEnum.HYDRAULIC_SYSTEM_PRESSURE.equals(sensorParamEnum)) {
                    if ("2".compareTo(entry.getValue().toString()) < 0) {
                        sensorValueList.add(new SensorValueTemplate(SensorParamEnum.DEVICE_STATE, String.valueOf(DevicesStateEnum.RUNNING.getCode())));
                    } else {
                        sensorValueList.add(new SensorValueTemplate(SensorParamEnum.DEVICE_STATE, String.valueOf(DevicesStateEnum.STOP.getCode())));
                    }
                    continue;
                } else if (SensorParamEnum.RTN_WATER_TEMP_A_ONE.equals(sensorParamEnum)) {
                    if ("40".compareTo(entry.getValue().toString()) < 0) {
                        sensorValueList.add(new SensorValueTemplate(SensorParamEnum.DEVICE_STATE, String.valueOf(DevicesStateEnum.RUNNING.getCode())));
                    } else {
                        sensorValueList.add(new SensorValueTemplate(SensorParamEnum.DEVICE_STATE, String.valueOf(DevicesStateEnum.STOP.getCode())));
                    }
                    continue;
                }
            }
        }
        return JSONObject.toJSONString(sensorValueList);
    }

    @Override
    public void converterAlarm(JsonObjectEntity jsonDataEntity) {
        //新的告警处理方法，适用于一个采集器对应多个设备的情况
        kafkaCommonMethod.occurAlarm(jsonDataEntity);
    }

}
