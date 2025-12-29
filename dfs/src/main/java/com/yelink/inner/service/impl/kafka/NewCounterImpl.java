package com.yelink.inner.service.impl.kafka;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.sensor.SensorParamEnum;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.target.CountEntity;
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
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author xiong
 * @Date 2021/7/6 16:25
 * 新计数器对接
 */
@Slf4j
@AllArgsConstructor
@Service(Constant.NEW_COUNTER)
public class NewCounterImpl implements SensorBatchDataByKafkaService {

    private SensorHandler sensorHandler;
    private RedisTemplate redisTemplate;
    private SensorTargetService sensorTargetService;


    @Override
    public void converterData(List<JsonObjectEntity> jsonDataEntities) {
        List<SensorEntity> list = new ArrayList<>();
        List<CountEntity> countEntities = new ArrayList<>();
        for (JsonObjectEntity jsonDataEntity : jsonDataEntities) {
            String sensorValue = getSensorValue(jsonDataEntity);
            SensorEntity sensorEntity = SensorEntity.builder()
                    .eui(jsonDataEntity.getDevName())
                    .transMode(SensorTransmissionMode.WIFI)
                    .sensorType(SensorTypeCodeEnum.COUNTER_SENSOR.getCode())
                    .sensorTypeName(SensorTypeCodeEnum.COUNTER_SENSOR.getName())
                    .supportSetDown(false)
                    .initSensorValue(JSON.toJSONString(jsonDataEntity))
                    .brand(SensorBrandFirm.BRAND)
                    .firm(SensorBrandFirm.BRAND)
                    .spModel(SensorBrandFirm.YELINK_COUNTER)
                    .modelName(IotDataHandleModelConstant.MODEL_NAME_DC_INNER)
                    .deviceId(jsonDataEntity.getTopic())
                    .eventTime(jsonDataEntity.getDate())
                    .sensorValue(sensorValue)
                    .productId(ProductInfoConstant.YELINK_COUNTER_PRODUCT_ID)
                    .build();
            list.add(sensorEntity);

            //查询上次计数
            String lastRecordKey = RedisKeyPrefix.getLastRecordKey(sensorEntity.getEui(),SensorParamEnum.COUNTER_COUNT.getEname());
            Double lastCount = sensorHandler.getLastCount(sensorEntity.getEui(), lastRecordKey, SensorParamEnum.COUNTER_COUNT.getEname());

            //数量特殊处理，现场会有重启清0的情况，存入des中方便计算
            String numberStr = (String) jsonDataEntity.getParams().get(SensorParamEnum.COUNTER_COUNT.getEname());
            BigDecimal number = new BigDecimal(numberStr);

            // 判断是否丢弃数据
            if (number.compareTo(BigDecimal.ZERO) != 0) {
                CountEntity build = CountEntity.builder()
                        .eui(sensorEntity.getEui())
                        .count(number.doubleValue())
                        .createTime(jsonDataEntity.getDate() == null ? new Date() : jsonDataEntity.getDate())
                        .lastCount(lastCount)
                        .targetName(Constant.PARAM_COUNT)
                        .build();
                countEntities.add(build);

                //缓存设置最新值
                redisTemplate.opsForValue().set(lastRecordKey, number.doubleValue());
            }
            //计数器计算状态
            sensorTargetService.parseInnerCounterTarget(sensorEntity.getEui(), number.doubleValue(), lastCount);
        }

        //计数逻辑
        sensorHandler.insertCountBatch(countEntities);

        //入库
        sensorHandler.accessOrMeasureBatch(list);

        //log.info("一次计算总耗时：{}毫秒", (System.currentTimeMillis() - a));

    }

    public String getSensorValue(JsonObjectEntity jsonDataEntity) {
        JSONObject params = jsonDataEntity.getParams();
        String count = params.getString(SensorParamEnum.COUNTER_COUNT.getEname());
        List<SensorValueTemplate> sensorValueList = new ArrayList<>();
        sensorValueList.add(new SensorValueTemplate(SensorParamEnum.COUNTER_COUNT, count));

        return JSONObject.toJSONString(sensorValueList);
    }

    @Override
    public void converterAlarm(List<JsonObjectEntity> jsonDataEntity) {

    }
}
