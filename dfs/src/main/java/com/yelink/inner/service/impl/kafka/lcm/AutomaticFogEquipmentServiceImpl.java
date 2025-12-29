package com.yelink.inner.service.impl.kafka.lcm;

import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.sensor.SensorParamEnum;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.inner.data.access.JsonObjectEntity;
import com.yelink.inner.provider.SensorHandler;
import com.yelink.inner.service.SensorDataByKafkaService;
import com.yelink.inner.service.impl.kafka.KafkaCommonMethod;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author xiong
 * @Date 2021/7/5 15:09
 * 全自动FOG设备
 */
@Slf4j
@AllArgsConstructor
@Service("automaticFogEquipment")
@ConditionalOnProperty(value = "factory", havingValue = "lcm", matchIfMissing = true)
public class AutomaticFogEquipmentServiceImpl implements SensorDataByKafkaService {
    @Autowired
    private SensorHandler sensorHandler;
    @Autowired
    private KafkaCommonMethod kafkaCommonMethod;
    @Autowired
    private RedisTemplate redisTemplate;

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {


        String sensorValue = kafkaCommonMethod.getSensorValue(jsonDataEntity);
        // 处理状态
        kafkaCommonMethod.dealLcmState(jsonDataEntity.getDevName(), sensorValue);
        SensorEntity sensorEntity = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName())
                .deviceId(jsonDataEntity.getTopic())
                .sensorValue(sensorValue)
                .sensorType(SensorTypeCodeEnum.AUTOMATIC_FOG_EQUIPMENT.getCode())
                .sensorTypeName(SensorTypeCodeEnum.AUTOMATIC_FOG_EQUIPMENT.getName())
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .build();

        // 推送
        sensorHandler.accessOrMeasure(sensorEntity);
        // 推送到队列
        kafkaCommonMethod.pushRedisQueue(jsonDataEntity, sensorValue);

        //查询上次计数
        String lastRecordKey = RedisKeyPrefix.getLastRecordKey(sensorEntity.getEui(), SensorParamEnum.NUMBER.getEname());
        Double lastCount = sensorHandler.getLastCount(sensorEntity.getEui(), lastRecordKey, SensorParamEnum.NUMBER.getEname());

        //fog数量特殊处理，现场会有校准的情况，校准时会上报数量为0，会影响后续产量计算逻辑
        BigDecimal number = (BigDecimal) jsonDataEntity.getParams().get(SensorParamEnum.NUMBER.getEname());

        //缓存设置最新值
        redisTemplate.opsForValue().set(lastRecordKey, number.doubleValue());

        //插入计数表
        sensorHandler.insertCount(
                number,
                sensorEntity.getEui(),
                jsonDataEntity.getDate() == null ? new Date() : jsonDataEntity.getDate(),
                lastCount
        );
    }


    @Override
    public void converterAlarm(JsonObjectEntity jsonDataEntity) {
        kafkaCommonMethod.occurAlarm(jsonDataEntity);
    }
}
