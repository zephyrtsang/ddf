package com.yelink.inner.service.impl.kafka.yangzj;

import com.alibaba.fastjson.JSON;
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
 * 隧道烘箱机数据处理
 * @Date 2021/5/24 19:47
 */
@Slf4j
@AllArgsConstructor
@Service("tunnelOvenMachine")
@ConditionalOnProperty(value = "factory", havingValue = "yzj", matchIfMissing = true)
public class TunnelOvenMachineServiceImpl implements SensorDataByKafkaService {
    private static final String STATE = "State";
    @Autowired
    private SensorHandler sensorHandler;
    @Autowired
    private KafkaCommonMethod kafkaCommonMethod;

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {
        String sensorValue = getSensorValue(jsonDataEntity);

        deal(jsonDataEntity, sensorValue);
    }

    public void deal(JsonObjectEntity jsonDataEntity, String sensorValue) {
        SensorEntity tunnelOvenMachineEntity = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName())
                .deviceId(jsonDataEntity.getTopic())
                .sensorValue(sensorValue)
                .sensorType(SensorTypeCodeEnum.TUNNEL_OVEN_MACHINE.getCode())
                .sensorTypeName(SensorTypeCodeEnum.TUNNEL_OVEN_MACHINE.getName())
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .build();
        // 推送
        sensorHandler.accessOrMeasure(tunnelOvenMachineEntity);
        // 推送到队列
        kafkaCommonMethod.pushRedisQueue(jsonDataEntity, sensorValue);

        // 更新设备型号及存储到redis数据库
        sensorHandler.updateDeviceModel(jsonDataEntity, sensorValue);
    }

    @Override
    public void converterAlarm(JsonObjectEntity jsonDataEntity) {

    }

    public String getSensorValue(JsonObjectEntity jsonDataEntity) {
        JSONObject params = jsonDataEntity.getParams();
        List<SensorValueTemplate> sensorValueList = new ArrayList<>();
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            String key = entry.getKey();
            double aDouble = Double.parseDouble(entry.getValue().toString());
            String value;
            //除了冷却段温度、预热段温度、加热段温度123，其他都除10
            if (key.equals(SensorParamEnum.COOLING_SECTION_TEMPERATURE.getEname())
                    || key.equals(SensorParamEnum.PREHEATING_TEMPERATURE.getEname())
                    || key.equals(SensorParamEnum.HEATING_TEMPERATURE_ONE.getEname())
                    || key.equals(SensorParamEnum.HEATING_TEMPERATURE_TWO.getEname())
                    || key.equals(SensorParamEnum.HEATING_TEMPERATURE_THREE.getEname())
            ) {
                value = entry.getValue().toString();
            } else {
                value = String.valueOf(MathUtil.round(aDouble / 10, 1));
            }
            SensorParamEnum sensorParamEnum = SensorParamEnum.getByEname(key);
            if (sensorParamEnum != null) {
                SensorValueTemplate template = new SensorValueTemplate(sensorParamEnum, value);
                //将烘箱机的状态独立成采集器，供其他设备使用
                dealState(jsonDataEntity, sensorParamEnum, template);
                sensorValueList.add(template);
            }
        }
        return JSONObject.toJSONString(sensorValueList);
    }

    public void dealState(JsonObjectEntity jsonDataEntity, SensorParamEnum sensorParamEnum, SensorValueTemplate template) {
        if (SensorParamEnum.RUNNING_STATE != sensorParamEnum) {
            return;
        }
        List<SensorValueTemplate> sensorValueList = new ArrayList<>();
        sensorValueList.add(template);
        String sensorValue = JSON.toJSONString(sensorValueList);
        SensorEntity tunnelOvenStateEntity = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName() + STATE)
                .deviceId(jsonDataEntity.getTopic())
                .sensorValue(sensorValue)
                .sensorType(SensorTypeCodeEnum.TUNNEL_OVEN_MACHINE_STATE.getCode())
                .sensorTypeName(SensorTypeCodeEnum.TUNNEL_OVEN_MACHINE_STATE.getName())
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .build();
        // 推送
        sensorHandler.accessOrMeasure(tunnelOvenStateEntity);
        kafkaCommonMethod.dealState(tunnelOvenStateEntity.getEui(), sensorValue);
    }
}
