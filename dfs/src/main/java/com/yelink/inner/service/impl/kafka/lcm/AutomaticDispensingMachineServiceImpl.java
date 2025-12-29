package com.yelink.inner.service.impl.kafka.lcm;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.constant.RedisKeyPrefix;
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
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author xiong
 * @Date 2021/8/11 11:37
 * 点胶机
 */
@Slf4j
@AllArgsConstructor
@Service("automaticDispensingMachine")
@ConditionalOnProperty(value = "factory", havingValue = "lcm", matchIfMissing = true)
public class AutomaticDispensingMachineServiceImpl implements SensorDataByKafkaService {
    @Autowired
    private SensorHandler sensorHandler;
    @Autowired
    private KafkaCommonMethod kafkaCommonMethod;
    @Autowired
    private RedisTemplate redisTemplate;

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {
        String sensorValue = kafkaCommonMethod.getSensorValue(jsonDataEntity);

        List<SensorValueTemplate> templates = JSON.parseArray(sensorValue, SensorValueTemplate.class);
        Integer total = 0;
        for (SensorValueTemplate template : templates) {

            if (template.getEname().equals(SensorParamEnum.LEFT_PROCESS_COUNT.getEname())
                    || template.getEname().equals(SensorParamEnum.RIGHT_PROCESS_COUNT.getEname())) {
                total += Integer.parseInt(template.getValue());
            }
            //四个时间除以10
            if (template.getEname().equals(SensorParamEnum.LEFT_UP_PROCESS_TIME.getEname())
                    || template.getEname().equals(SensorParamEnum.LEFT_DOWN_PROCESS_TIME.getEname())
                    || template.getEname().equals(SensorParamEnum.RIGHT_UP_PROCESS_TIME.getEname())
                    || template.getEname().equals(SensorParamEnum.RIGHT_DOWN_PROCESS_TIME.getEname())) {
                Double value = MathUtil.divideDouble(Double.parseDouble(template.getValue()), 10.0, 3);
                template.setValue(value.toString());
            }
        }


        templates.add(new SensorValueTemplate(SensorParamEnum.NUMBER, String.valueOf(total)));
        sensorValue = JSONObject.toJSONString(templates);
        // 处理状态
        kafkaCommonMethod.dealDispensingMachineState(jsonDataEntity.getDevName(), sensorValue);
        SensorEntity sensorEntity = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName())
                .deviceId(jsonDataEntity.getTopic())
                .sensorValue(sensorValue)
                .sensorType(SensorTypeCodeEnum.AUTOMATIC_DISPENSING_MACHINE.getCode())
                .sensorTypeName(SensorTypeCodeEnum.AUTOMATIC_DISPENSING_MACHINE.getName())
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .build();

        // 插入sensor_value表
        sensorHandler.accessOrMeasure(sensorEntity);
        // 推送到队列
        kafkaCommonMethod.pushRedisQueue(jsonDataEntity, sensorValue);

        //查询上次计数
        String lastRecordKey = RedisKeyPrefix.getLastRecordKey(sensorEntity.getEui(), SensorParamEnum.NUMBER.getEname());
        Double lastCount = sensorHandler.getLastCount(sensorEntity.getEui(), lastRecordKey, SensorParamEnum.NUMBER.getEname());

        //缓存设置最新值
        redisTemplate.opsForValue().set(lastRecordKey, total.doubleValue());

        //插入计数表
        sensorHandler.insertCount(
                new BigDecimal(total),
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

