package com.yelink.inner.service.impl.kafka.yangzj;

import com.alibaba.fastjson.JSON;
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

import java.util.Date;
import java.util.Iterator;
import java.util.List;

/**
 * @author xiong
 * 灌装机数据处理
 * @Date 2021/5/24 19:51
 */
@Slf4j
@AllArgsConstructor
@Service("fillingMachine")
@ConditionalOnProperty(value = "factory", havingValue = "yzj", matchIfMissing = true)
public class FillingMachineServiceImpl implements SensorDataByKafkaService {
    @Autowired
    private SensorHandler sensorHandler;
    @Autowired
    private KafkaCommonMethod kafkaCommonMethod;

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {
        String sensorValue = kafkaCommonMethod.getSensorValue(jsonDataEntity);

        List<SensorValueTemplate> sensorValueTemplates = JSON.parseArray(sensorValue, SensorValueTemplate.class);
        Iterator<SensorValueTemplate> iterator = sensorValueTemplates.iterator();
        Integer numUnderTenThousand = 0;
        while (iterator.hasNext()) {
            SensorValueTemplate template = iterator.next();
            //该指标实际为生产总量万以下的数量
            if (template.getEname().equals(SensorParamEnum.INTO_BOTTLE_NUMBER.getEname())) {
                numUnderTenThousand = Integer.parseInt(template.getValue());
                iterator.remove();
            }
        }

        for (SensorValueTemplate template : sensorValueTemplates) {
            //该指标获取的是生产总量万以上的数值，原指标名为出瓶数量,现加上万以下数量得出总量
            if (template.getEname().equals(SensorParamEnum.OUT_BOTTLE_NUMBER.getEname())) {
                Integer numAboveTenThousand = Integer.parseInt(template.getValue()) * 10000;
                template.setValue(String.valueOf(numAboveTenThousand + numUnderTenThousand));
            }
        }
        sensorValue = JSON.toJSONString(sensorValueTemplates);
        // 处理状态
        kafkaCommonMethod.dealState(jsonDataEntity.getDevName(), sensorValue);
        SensorEntity fillingMachineEntity = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName())
                .deviceId(jsonDataEntity.getTopic())
                .sensorType(SensorTypeCodeEnum.FILLING_MACHINE.getCode())
                .sensorTypeName(SensorTypeCodeEnum.FILLING_MACHINE.getName())
                .sensorValue(sensorValue)
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .build();
        // 推送
        sensorHandler.accessOrMeasure(fillingMachineEntity);
        // 推送到队列
        kafkaCommonMethod.pushRedisQueue(jsonDataEntity, sensorValue);
        // 更新设备型号及存储到redis数据库
        sensorHandler.updateDeviceModel(jsonDataEntity, sensorValue);
    }

    @Override
    public void converterAlarm(JsonObjectEntity jsonDataEntity) {
        kafkaCommonMethod.occurAlarm(jsonDataEntity);
    }


}


