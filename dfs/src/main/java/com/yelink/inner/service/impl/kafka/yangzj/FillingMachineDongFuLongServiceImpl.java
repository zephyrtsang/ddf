package com.yelink.inner.service.impl.kafka.yangzj;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.alarm.AlarmAddTypeEnum;
import com.yelink.dfs.constant.sensor.SensorParamEnum;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.entity.alarm.AlarmDefinitionEntity;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.FillingMachineDockingAlarmDO;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.service.alarm.AlarmDefinitionService;
import com.yelink.dfs.service.alarm.AlarmService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.ParserSensorDataUtil;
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
@Service("fillingMachineDongFuLong")
@ConditionalOnProperty(value = "factory", havingValue = "yzj", matchIfMissing = true)
public class FillingMachineDongFuLongServiceImpl implements SensorDataByKafkaService {


    @Autowired
    private SensorHandler sensorHandler;
    @Autowired
    private KafkaCommonMethod kafkaCommonMethod;
    @Autowired
    private AlarmService alarmService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private AlarmDefinitionService alarmDefinitionService;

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
            SensorParamEnum sensorParamEnum = SensorParamEnum.getByEname(entry.getKey());
            Object value = entry.getValue();
            if (sensorParamEnum != null && value != null) {
                sensorValueList.add(new SensorValueTemplate(sensorParamEnum, value.toString()));
            }
        }
        String sensorValue = JSONObject.toJSONString(sensorValueList);
        // 推送消息到sensor_record表、sensor表、redis
        messagePush(jsonDataEntity, sensorValue, jsonDataEntity.getDataType());
    }

    /**
     * 消息推送
     *
     * @param
     * @return
     */
    private void messagePush(JsonObjectEntity jsonDataEntity, String sensorValue, String dataType) {
        SensorEntity fillingMachineEntity = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName())
                .sensorValue(sensorValue)
                .sensorType(SensorTypeCodeEnum.FILLING_MACHINE_DONG_FU_LONG.getCode())
                .sensorTypeName(SensorTypeCodeEnum.FILLING_MACHINE_DONG_FU_LONG.getName())
                .arriveTime(new Date())
                .eventTime(jsonDataEntity.getDate())
                .createTime(new Date())
                .build();
        // 推送(推送到sensor_record、sensor表)
        sensorHandler.accessOrMeasure(fillingMachineEntity);
        // 推送到队列
        //kafkaCommonMethod.pushRedisQueue(jsonDataEntity, sensorValue);
        kafkaCommonMethod.pushRedisQueueByInfix(jsonDataEntity, sensorValue, dataType);
        // 更新设备型号及存储到redis数据库
        sensorHandler.updateDeviceModel(jsonDataEntity, sensorValue);
    }

    @Override
    public void converterAlarm(JsonObjectEntity jsonDataEntity) {
        // 获取sensorValue值
        JSONObject params = jsonDataEntity.getParams();
        // 获取设备告警list列表
        JSONArray jsonArray = params.getJSONArray(Constant.LIST);
        List<FillingMachineDockingAlarmDO> fillingMachineDockingAlarmDOS = JSONArray.parseArray(jsonArray.toJSONString(), FillingMachineDockingAlarmDO.class);
        for (FillingMachineDockingAlarmDO fillingMachineDockingAlarmDO : fillingMachineDockingAlarmDOS) {
            String devName = jsonDataEntity.getDevName();
            DeviceEntity deviceEntity = deviceService.getByDeviceCode(devName);
            if (deviceEntity == null) {
                return;
            }
            Date reportTime = DateUtil.parse(fillingMachineDockingAlarmDO.getFirstTime(), DateUtil.DATETIME_FORMAT);
            deviceEntity.setAlarmDesc(fillingMachineDockingAlarmDO.getAlarmMsg());

            String alarmDefinitionCode = String.valueOf(ParserSensorDataUtil.ELFHash(fillingMachineDockingAlarmDO.getAlarmMsg()));

            AlarmDefinitionEntity alarmDefinitionEntity;
            alarmDefinitionEntity = alarmDefinitionService.getOneByAlarmDefinitionCode(alarmDefinitionCode);
            if (alarmDefinitionEntity == null) {
                alarmDefinitionEntity = AlarmDefinitionEntity.builder()
                        .alarmDefinitionCode(alarmDefinitionCode)
                        .alarmClassifyName(fillingMachineDockingAlarmDO.getAlarmMsg())
                        .dataSources(AlarmAddTypeEnum.AUTO.getCode())
                        .build();
                alarmDefinitionService.save(alarmDefinitionEntity);
            }
            alarmService.dealDeviceAutoReportAlarm(deviceEntity, null, reportTime, jsonDataEntity.getDevName(), alarmDefinitionEntity);
        }
    }
}


