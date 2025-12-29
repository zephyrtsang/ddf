package com.yelink.inner.service.impl.kafka.ysg;

import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.constant.sensor.SensorParamEnum;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.service.furnace.LaboratoryReportService;
import com.yelink.inner.data.access.JsonObjectEntity;
import com.yelink.inner.data.access.SensorValueTemplate;
import com.yelink.inner.provider.SensorHandler;
import com.yelink.inner.service.KafkaWebSocketPublisher;
import com.yelink.inner.service.SensorDataByKafkaService;
import com.yelink.inner.service.impl.kafka.KafkaCommonMethod;
import com.yelink.notice.constant.TopicEnum;
import com.yelink.notice.entity.MessageContent;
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
 * 光谱仪数据接收
 *
 * @author huangxiaochneg
 * @Date 2021/8/4 10:27
 */
@Slf4j
@AllArgsConstructor
@Service("spectrograph")
@ConditionalOnProperty(value = "factory", havingValue = "ysg", matchIfMissing = true)
public class SpectrographServiceImpl implements SensorDataByKafkaService {
    @Autowired
    private LaboratoryReportService laboratoryReportService;
    @Autowired
    private KafkaCommonMethod kafkaCommonMethod;
    @Autowired
    private SensorHandler sensorHandler;
    @Autowired
    private KafkaWebSocketPublisher kafkaWebSocketPublisher;

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {
        //处理化验数据
        dealSpectrograph(jsonDataEntity);

        String sensorValue = this.getSensorValue(jsonDataEntity);
        // 处理状态
        SensorEntity electricFurnace = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName())
                .deviceId(jsonDataEntity.getTopic())
                .sensorValue(sensorValue)
                .sensorType(SensorTypeCodeEnum.SPECTROGRAPH.getCode())
                .sensorTypeName(SensorTypeCodeEnum.SPECTROGRAPH.getName())
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .build();
        // 推送
        sensorHandler.accessOrMeasure(electricFurnace);
        // 推送到队列
        kafkaCommonMethod.pushRedisQueue(jsonDataEntity, sensorValue);
    }

    private void dealSpectrograph(JsonObjectEntity jsonDataEntity) {
        log.debug("拿到化验数据");
        JSONObject sensorValue = jsonDataEntity.getParams();
        if (sensorValue == null) {
            return;
        }
        // 添加化验记录
        laboratoryReportService.addSpecimen(sensorValue, false, 0, null);
        //向app发送数据更新消息
        kafkaWebSocketPublisher.sendMessage(TopicEnum.LABORATORY_SPECIMEN_TOPIC.getTopic().replace("+",""), MessageContent.builder()
                .time(new Date())
                .message(true).build());
    }

    @Override
    public void converterAlarm(JsonObjectEntity jsonDataEntity) {
        log.info("光谱仪告警消息未处理");
    }

    private static final String ELEMENT = "element";

    /**
     * 处理光谱仪数据需要加上“element”
     *
     * @param jsonDataEntity
     * @return
     */
    public String getSensorValue(JsonObjectEntity jsonDataEntity) {
        JSONObject params = jsonDataEntity.getParams();
        List<SensorValueTemplate> sensorValueList = new ArrayList<>();
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            String key = ELEMENT + entry.getKey();
            String value = String.valueOf(entry.getValue());
            SensorParamEnum sensorParamEnum = SensorParamEnum.getByEname(key);
            if (sensorParamEnum != null) {
                sensorValueList.add(new SensorValueTemplate(sensorParamEnum, value));
            }
        }
        return JSONObject.toJSONString(sensorValueList);
    }
}
