package com.yelink.inner.service.impl.kafka;

import com.alibaba.fastjson.JSON;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.target.CountEntity;
import com.yelink.dfs.service.impl.target.device.CommonCollectorTargetService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.inner.constant.SensorServiceNameConstant;
import com.yelink.inner.data.access.JsonObjectEntity;
import com.yelink.inner.provider.SensorHandler;
import com.yelink.inner.service.SensorBatchDataByKafkaService;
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
 * @Date 2021/9/23 11:32
 */
@Slf4j
@AllArgsConstructor
@Service(SensorServiceNameConstant.COMMON_COLLECTOR)
public class CommonCollectorServiceImpl implements SensorBatchDataByKafkaService {

    private SensorHandler sensorHandler;
    private KafkaCommonMethod kafkaCommonMethod;
    private RedisTemplate redisTemplate;
    private TargetModelService targetModelService;
    private CommonCollectorTargetService commonCollectorTargetService;

    @Override
    public void converterData(List<JsonObjectEntity> jsonDataEntities) {
        List<SensorEntity> sensorEntityList = new ArrayList<>();
        List<CountEntity> countEntities = new ArrayList<>();
        List<String> sensorValueList = new ArrayList<>();

        for (JsonObjectEntity jsonDataEntity : jsonDataEntities) {

            String sensorValue = kafkaCommonMethod.getSensorValueByTargetModel(jsonDataEntity);
            SensorEntity sensorEntity = SensorEntity.builder()
                    .eui(jsonDataEntity.getDevName())
                    .deviceId(jsonDataEntity.getTopic())
                    .sensorValue(sensorValue)
                    .sensorType(SensorTypeCodeEnum.COMMON_COLLECTOR.getCode())
                    .sensorTypeName(SensorTypeCodeEnum.COMMON_COLLECTOR.getName())
                    .initSensorValue(JSON.toJSONString(jsonDataEntity))
                    .arriveTime(new Date())
                    .eventTime(jsonDataEntity.getDate())
                    .build();
            sensorEntityList.add(sensorEntity);

            sensorValueList.add(sensorValue);

            //查询是否有计数指标
            //String targetName = (String) redisTemplate.opsForValue().get(RedisKeyPrefix.COUNT_SENSOR + sensorEntity.getEui());
            List<String> targetNames = targetModelService.getCountTargetByEui(sensorEntity.getEui());

            for (String targetName : targetNames) {
                String lastRecordKey = RedisKeyPrefix.getLastRecordKey(sensorEntity.getEui(), targetName);

                //存在计数指标
                //现场会有重启清0的情况
                Double lastCount = sensorHandler.getLastCount(sensorEntity.getEui(), lastRecordKey, targetName);
                Object currentCount = jsonDataEntity.getParams().get(targetName);
                if (currentCount != null) {
                    BigDecimal number = new BigDecimal(String.valueOf(currentCount));
                    // 抛弃0
                    if (number.compareTo(BigDecimal.ZERO) != 0) {
                        CountEntity build = CountEntity.builder()
                                .eui(sensorEntity.getEui())
                                .createTime(jsonDataEntity.getDate() == null ? new Date() : jsonDataEntity.getDate())
                                .count(number.doubleValue())
                                .lastCount(lastCount)
                                .targetName(targetName)
                                .build();
                        countEntities.add(build);

                        //缓存设置最新值
                        redisTemplate.opsForValue().set(lastRecordKey, number.doubleValue());
                    }
                }
            }
        }

        // 保存原始数据及生成指标
        commonCollectorTargetService.deal(jsonDataEntities, sensorValueList, sensorEntityList);

        //计数逻辑
        sensorHandler.insertCountBatch(countEntities);

        //判断是否新建
        sensorHandler.accessBatch(sensorEntityList);

    }

    @Override
    public void converterAlarm(List<JsonObjectEntity> jsonDataEntities) {
        for (JsonObjectEntity jsonDataEntity : jsonDataEntities) {
            kafkaCommonMethod.occurAlarm(jsonDataEntity);
        }
    }

}
