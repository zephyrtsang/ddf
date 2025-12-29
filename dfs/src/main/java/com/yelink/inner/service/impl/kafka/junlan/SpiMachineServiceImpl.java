package com.yelink.inner.service.impl.kafka.junlan;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.entity.device.dto.junlan.SpiMachineDO;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.inner.data.access.JsonObjectEntity;
import com.yelink.inner.data.access.SensorValueTemplate;
import com.yelink.inner.provider.SensorHandler;
import com.yelink.inner.service.SensorDataByKafkaService;
import com.yelink.inner.service.impl.kafka.KafkaCommonMethod;
import com.yelink.inner.service.impl.kafka.junlan.consant.JunLanSPIDataEnum;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * @author zhuang
 * SPI设备数据处理(采集电路板的不良信息)
 * @Date 2022/4/2 14:59
 */
@Slf4j
@AllArgsConstructor
@Service("spiMachine")
@ConditionalOnProperty(value = "factory", havingValue = "junlan", matchIfMissing = true)
public class SpiMachineServiceImpl implements SensorDataByKafkaService {

    private SensorHandler sensorHandler;
    private KafkaCommonMethod kafkaCommonMethod;

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {
        JSONObject params = jsonDataEntity.getParams();
        // 获取设备指标list列表
        JSONArray jsonArray = params.getJSONArray(Constant.LIST);
        if (jsonArray == null) {
            return;
        }
        List<SensorValueTemplate> sensorValueList = new ArrayList<>();
        List<SpiMachineDO> spiMachineDOS = jsonArray.toJavaList(SpiMachineDO.class);
        for (SpiMachineDO spiMachineDO : spiMachineDOS) {
            JSONObject jsonObject = JSONObject.parseObject(JSON.toJSONString(spiMachineDO));
            Set<String> fieldNames = jsonObject.keySet();
            for (String fieldName : fieldNames) {
                String fieldValue = jsonObject.get(fieldName).toString();
                String fieldCname = JunLanSPIDataEnum.getNameByCode(fieldName);
                // 拼接生成不良信息
                sensorValueList.add(SensorValueTemplate.builder()
                        .ename(fieldName).name(fieldCname).value(fieldValue).build());
            }
            String sensorValue = JSONObject.toJSONString(sensorValueList);
            SensorEntity spiMachineStateEntity = SensorEntity.builder()
                    .eui(jsonDataEntity.getDevName())
                    .sensorValue(sensorValue)
                    .sensorType(SensorTypeCodeEnum.SPI_MACHINE.getCode())
                    .sensorTypeName(SensorTypeCodeEnum.SPI_MACHINE.getName())
                    .arriveTime(new Date())
                    .eventTime(DateUtil.parse(spiMachineDO.getInspectTime(), DateUtil.DATETIME_FORMAT))
                    .build();
            // 推送
            sensorHandler.accessOrMeasure(spiMachineStateEntity);
            // 推送到队列
            kafkaCommonMethod.pushRedisQueue(jsonDataEntity, sensorValue);
            // 更新设备型号及存储到redis数据库
            sensorHandler.updateDeviceModel(jsonDataEntity, sensorValue);
        }


    }

    @Override
    public void converterAlarm(JsonObjectEntity jsonDataEntity) {
        kafkaCommonMethod.occurAlarm(jsonDataEntity);
    }


}
