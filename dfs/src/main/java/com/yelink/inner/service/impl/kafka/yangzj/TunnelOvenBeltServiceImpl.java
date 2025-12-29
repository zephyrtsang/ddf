package com.yelink.inner.service.impl.kafka.yangzj;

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
@Service("tunnelOvenBelt")
@ConditionalOnProperty(value = "factory", havingValue = "yzj", matchIfMissing = true)
public class TunnelOvenBeltServiceImpl implements SensorDataByKafkaService {
    @Autowired
    private SensorHandler sensorHandler;
    @Autowired
    private KafkaCommonMethod kafkaCommonMethod;

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {
        String sensorValue = this.getSensorValue(jsonDataEntity);
        //扬子江传送带速度进行换算
        //sensorValue
        SensorEntity tunnelOvenMachineEntity = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName())
                .deviceId(jsonDataEntity.getTopic())
                .sensorValue(sensorValue)
                .sensorType(SensorTypeCodeEnum.TUNNEL_OVEN_BELT.getCode())
                .sensorTypeName(SensorTypeCodeEnum.TUNNEL_OVEN_BELT.getName())
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .build();
        // 推送
        sensorHandler.accessOrMeasure(tunnelOvenMachineEntity);
        // 推送到队列
//        kafkaCommonMethod.pushRedisQueueByInfix(jsonDataEntity, sensorValue, SensorParamEnum.BELT_SPEED.getEname());
        kafkaCommonMethod.pushRedisQueue(jsonDataEntity, sensorValue);

        // 更新设备型号
        sensorHandler.updateDeviceModel(jsonDataEntity, sensorValue);
    }

    @Override
    public void converterAlarm(JsonObjectEntity jsonDataEntity) {

    }

    /**
     * 单独为传送带速度正比转换写的方法
     *
     * @param jsonDataEntity
     * @return
     */
    private String getSensorValue(JsonObjectEntity jsonDataEntity) {
        JSONObject params = jsonDataEntity.getParams();
        List<SensorValueTemplate> sensorValueList = new ArrayList<>();
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            String key = entry.getKey();
            String value = String.valueOf(entry.getValue());
            Double valueTemp = Double.valueOf(value);
            //、传送带速度正比转换
            //0-1000电压正比0-149mm/min
            Double val = MathUtil.round((valueTemp * 149 / 1000), 2);
            SensorParamEnum sensorParamEnum = SensorParamEnum.getByEname(key);
            if (sensorParamEnum != null) {
                sensorValueList.add(new SensorValueTemplate(sensorParamEnum, String.valueOf(val)));
            }
        }
        return JSONObject.toJSONString(sensorValueList);
    }

}
