package com.yelink.inner.service.impl.kafka.yangzj;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.sensor.SensorParamEnum;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.entity.device.dto.WashingMachineACX160DO;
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

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author zhuangwq
 * 灌装机数据处理
 * @Date 2021/7/14 19:51
 */
@Slf4j
@AllArgsConstructor
@Service("bottleWashingMachineACX160")
@ConditionalOnProperty(value = "factory", havingValue = "yzj", matchIfMissing = true)
public class WashingMachineACX160ServiceImpl implements SensorDataByKafkaService {
    @Autowired
    private SensorHandler sensorHandler;
    @Autowired
    private KafkaCommonMethod kafkaCommonMethod;

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {
        // 获取sensorValue值
        JSONObject params = jsonDataEntity.getParams();
        // 获取设备指标list列表
        JSONArray jsonArray = params.getJSONArray(Constant.LIST);
        if (jsonArray == null) {
            return;
        }
        JSONObject object = JSON.parseObject(JSONObject.toJSONString(jsonArray.get(0)));
        List<SensorValueTemplate> sensorValueList = new ArrayList<>();
        for (Map.Entry<String, Object> entry : object.entrySet()) {
            String ename = WashingMachineACX160DO.getEnameByParam(entry.getKey());
            SensorParamEnum sensorParamEnum = SensorParamEnum.getByEname(ename);
            if (sensorParamEnum != null) {
                sensorValueList.add(new SensorValueTemplate(sensorParamEnum, entry.getValue().toString()));
            }
        }

        String sensorValue = JSONObject.toJSONString(sensorValueList);
        // 推送消息到sensor_record表、sensor表、redis
        messagePush(jsonDataEntity, sensorValue);
    }

    /**
     * 消息推送
     *
     * @param
     * @return
     */
    private void messagePush(JsonObjectEntity jsonDataEntity, String sensorValue) {
        SensorEntity entity = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName())
                .sensorValue(sensorValue)
                .sensorType(SensorTypeCodeEnum.BOTTLE_WASHING_MACHINE_ACX160.getCode())
                .sensorTypeName(SensorTypeCodeEnum.BOTTLE_WASHING_MACHINE_ACX160.getName())
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .createTime(new Date())
                .build();
        // 推送(推送到sensor_record、sensor表)
        sensorHandler.accessOrMeasure(entity);
        // 推送到队列
        kafkaCommonMethod.pushRedisQueue(jsonDataEntity, sensorValue);
    }

    @Override
    public void converterAlarm(JsonObjectEntity jsonDataEntity) {

    }
}


