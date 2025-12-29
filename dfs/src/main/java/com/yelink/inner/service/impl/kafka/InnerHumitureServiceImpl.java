package com.yelink.inner.service.impl.kafka;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.constant.sensor.SensorParamEnum;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.inner.constant.IotDataHandleModelConstant;
import com.yelink.inner.constant.ProductInfoConstant;
import com.yelink.inner.constant.SensorBrandFirm;
import com.yelink.inner.constant.SensorTransmissionMode;
import com.yelink.inner.data.access.JsonObjectEntity;
import com.yelink.inner.data.access.SensorValueTemplate;
import com.yelink.inner.provider.SensorHandler;
import com.yelink.inner.service.SensorBatchDataByKafkaService;
import com.yelink.inner.service.SensorTargetService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;


/**
 * @Description: 温湿度
 * @Author: zhengfu
 * @Date: 2020/10/18
 */
@Slf4j
@AllArgsConstructor
//@Service("innerHumiture")
public class InnerHumitureServiceImpl implements SensorBatchDataByKafkaService {

    private SensorHandler sensorHandler;
    private SensorTargetService sensorTargetService;

    @Override
    public void converterData(List<JsonObjectEntity> jsonDataEntities) {
        List<SensorEntity> list = new ArrayList<>();

        for (JsonObjectEntity jsonDataEntity : jsonDataEntities) {

            String sensorValue = getSensorValue(jsonDataEntity);
            List<SensorValueTemplate> sensorValueTemplates = JSON.parseArray(sensorValue, SensorValueTemplate.class);
            //湿度*100
            for (SensorValueTemplate template : sensorValueTemplates) {
                if (template.getEname().equals(SensorParamEnum.INNER_HUMITURE_HUMIDITY.getEname())) {
                    Double humiture = Double.valueOf(template.getValue());
                    template.setValue(String.valueOf(Math.round(humiture * 100)));
                }
            }
            sensorValue = JSON.toJSONString(sensorValueTemplates);
            SensorEntity innerHumitureEntity = SensorEntity.builder()
                    .eui(jsonDataEntity.getDevName())
                    .transMode(SensorTransmissionMode.LORA)
                    .sensorType(SensorTypeCodeEnum.TEMPERATURE_AND_HUMIDITY_SENSOR.getCode())
                    .sensorTypeName(SensorTypeCodeEnum.TEMPERATURE_AND_HUMIDITY_SENSOR.getName())
                    .initSensorValue(JSON.toJSONString(jsonDataEntity))
                    .supportSetDown(false)
                    .brand(SensorBrandFirm.BRAND)
                    .firm(SensorBrandFirm.BRAND)
                    .spModel(SensorBrandFirm.YELINK_HUMITURE_SP_MODEL)
                    .modelName(IotDataHandleModelConstant.MODEL_NAME_DC_INNER)
                    .deviceId(jsonDataEntity.getTopic())
                    .eventTime(jsonDataEntity.getDate())
                    .sensorValue(sensorValue)
                    .productId(ProductInfoConstant.YELINK_HUMITURE_PRODUCT_ID)
                    .build();

            list.add(innerHumitureEntity);
            sensorTargetService.pushIntoRedisQueue(innerHumitureEntity);
        }

        //入库
        sensorHandler.accessOrMeasureBatch(list);
    }

    public String getSensorValue(JsonObjectEntity jsonDataEntity) {
        JSONObject params = jsonDataEntity.getParams();
        String temperature = params.getString(SensorParamEnum.INNER_HUMITURE_TEMPERATURE.getEname());
        String humidity = params.getString(SensorParamEnum.INNER_HUMITURE_HUMIDITY.getEname());

        List<SensorValueTemplate> sensorValueList = new ArrayList<>();
        sensorValueList.add(new SensorValueTemplate(SensorParamEnum.INNER_HUMITURE_TEMPERATURE, temperature));
        sensorValueList.add(new SensorValueTemplate(SensorParamEnum.INNER_HUMITURE_HUMIDITY, humidity));

        return JSONObject.toJSONString(sensorValueList);
    }

    @Override
    public void converterAlarm(List<JsonObjectEntity> jsonDataEntity) {

    }

}


