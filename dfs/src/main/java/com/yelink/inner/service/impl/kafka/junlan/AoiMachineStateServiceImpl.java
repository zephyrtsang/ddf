package com.yelink.inner.service.impl.kafka.junlan;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.DeviceSensorEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.service.device.DeviceSensorService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.inner.data.access.JsonObjectEntity;
import com.yelink.inner.data.access.SensorValueTemplate;
import com.yelink.inner.provider.SensorHandler;
import com.yelink.inner.service.SensorDataByKafkaService;
import com.yelink.inner.service.impl.kafka.KafkaCommonMethod;
import com.yelink.inner.service.impl.kafka.junlan.consant.JunLanDeviceStateEnum;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author zhaung
 * AOI设备状态数据处理
 * @Date 2022/1/21 09:59
 */
@Slf4j
@AllArgsConstructor
@Service("aoiMachineState")
@ConditionalOnProperty(value = "factory", havingValue = "junlan", matchIfMissing = true)
public class AoiMachineStateServiceImpl implements SensorDataByKafkaService {

    private SensorHandler sensorHandler;
    private KafkaCommonMethod kafkaCommonMethod;
    private DeviceSensorService deviceSensorService;
    private DeviceService deviceService;

    /**
     * 状态编码
     */
    private static final String STATE_CODE = "errorCode";
    private static final String TIME = "time";
    private static final String DEVICE_STATE_NAME = "设备状态";
    private static final String DEVICE_NAME = "aoiMachine";

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {
        JSONObject params = jsonDataEntity.getParams();
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            // 默认为IOT设备采集时间
            Date eventTime = jsonDataEntity.getDate();
            // 获取指标实际采集时间(IOT传的是时间戳)
            if (entry.getKey().equals(TIME)) {
                try {
                    eventTime = DateUtil.convertTimestamp2Date(Long.valueOf(entry.getValue().toString()), DateUtil.DATETIME_FORMAT);
                } catch (ParseException e) {
                    log.error("时间转换异常", e);
                    break;
                }
            }
            // 获取状态
            if (entry.getKey().equals(STATE_CODE)) {
                // 更新设备状态
                Integer stateCode = JunLanDeviceStateEnum.getCodeByIotStateCode(entry.getValue().toString(), DEVICE_NAME);
                // 不处理异常数据
                if (stateCode == null) {
                    return;
                }
                updateDeviceState(jsonDataEntity, stateCode, eventTime);
                // 更新设备状态
                pushData(jsonDataEntity, JunLanDeviceStateEnum.getNameByIotStateCode(entry.getValue().toString(), DEVICE_NAME), eventTime);
            }
            return;
        }
    }

    /**
     * 更新设备状态
     */
    void updateDeviceState(JsonObjectEntity jsonDataEntity, Integer stateCode, Date eventTime) {
        // 通过采集器eui获取绑定的生产设备
        List<DeviceSensorEntity> list = deviceSensorService.getDeviceSensorEntity(jsonDataEntity.getDevName());
        for (DeviceSensorEntity deviceSensorEntity : list) {
            LambdaUpdateWrapper<DeviceEntity> deviceWrapper = new LambdaUpdateWrapper<>();
            deviceWrapper.eq(DeviceEntity::getDeviceId, deviceSensorEntity.getDeviceId())
                    .set(DeviceEntity::getState, stateCode)
                    .set(DeviceEntity::getStateUpdateTime, eventTime);
            deviceService.update(deviceWrapper);
        }
    }

    /**
     * 推送数据
     *
     * @param
     * @return
     */
    private void pushData(JsonObjectEntity jsonDataEntity, String stateValue, Date eventTime) {
        List<SensorValueTemplate> sensorValueList = new ArrayList<>();
        // 获取sensorValue值
        sensorValueList.add(SensorValueTemplate.builder()
                .ename(Constant.STATE).name(DEVICE_STATE_NAME).value(stateValue).build());
        String sensorValue = JSONObject.toJSONString(sensorValueList);
        SensorEntity aoiMachineStateEntity = SensorEntity.builder()
                .eui(jsonDataEntity.getDevName())
                .sensorValue(sensorValue)
                .sensorType(SensorTypeCodeEnum.AOI_MACHINE_STATE.getCode())
                .sensorTypeName(SensorTypeCodeEnum.AOI_MACHINE_STATE.getName())
                .arriveTime(new Date())
                .eventTime(eventTime)
                .build();
        // 推送
        sensorHandler.accessOrMeasure(aoiMachineStateEntity);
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
