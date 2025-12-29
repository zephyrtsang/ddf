package com.yelink.inner.service.impl.kafka.yangzj;

import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.constant.device.DevicesStateEnum;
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
 * 配液机数据处理
 * @Date 2021/5/24 19:54
 */
@Slf4j
@AllArgsConstructor
@Service("dispenserMachine1500")
@ConditionalOnProperty(value = "factory", havingValue = "yzj", matchIfMissing = true)
public class Dispenser1500MachineServiceImpl implements SensorDataByKafkaService {

    @Autowired
    private SensorHandler sensorHandler;
    @Autowired
    private KafkaCommonMethod kafkaCommonMethod;

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {

        String sensorValue = getSensorValue(jsonDataEntity);
        kafkaCommonMethod.dealState(jsonDataEntity.getDevName(), sensorValue);
        SensorEntity dispenserMachineEntity = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName())
                .deviceId(jsonDataEntity.getTopic())
                .sensorValue(sensorValue)
                .sensorType(SensorTypeCodeEnum.DISPENSER_1500_MACHINE.getCode())
                .sensorTypeName(SensorTypeCodeEnum.DISPENSER_1500_MACHINE.getName())
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .build();
        // 推送
        sensorHandler.accessOrMeasure(dispenserMachineEntity);
        // 推送到队列
        kafkaCommonMethod.pushRedisQueue(jsonDataEntity, sensorValue);
        // 更新设备型号及存储到redis数据库
        sensorHandler.updateDeviceModel(jsonDataEntity, sensorValue);
    }

    public String getSensorValue(JsonObjectEntity jsonDataEntity) {
        JSONObject params = jsonDataEntity.getParams();
        List<SensorValueTemplate> sensorValueList = new ArrayList<>();

        for (Map.Entry<String, Object> entry : params.entrySet()) {
            // 1500配液系统key均为大写，将大写的key转为小写做匹配
            String key = entry.getKey().toLowerCase();
            // 四舍五入保留一位小数
            double aDouble = Double.parseDouble(entry.getValue().toString());
            String value = String.valueOf(MathUtil.round(aDouble, 1));
            SensorParamEnum sensorParamEnum = SensorParamEnum.getByEname(key);
            if (sensorParamEnum != null) {
                sensorValueList.add(new SensorValueTemplate(sensorParamEnum, value));
                if (SensorParamEnum.SIC101 == sensorParamEnum) {
                    if (aDouble > 0) {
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
