package com.yelink.dfs.service.impl.target.device;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yelink.dfs.constant.sensor.SensorParamEnum;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceVoltageEntity;
import com.yelink.dfs.mapper.device.DeviceMapper;
import com.yelink.dfs.mapper.device.DeviceSensorMapper;
import com.yelink.dfs.mapper.target.record.RecordDeviceVoltageMapper;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.inner.data.access.SensorValueTemplate;
import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.Async;

import java.util.Date;
import java.util.List;

/**
 * @author yejiarun
 * @date 2021/3/13 10:33
 */

@AllArgsConstructor
//@Service(MethodConst.DEVICE_VOLTAGE_BY_WRISTBAND)
public class DeviceVoltageByWristbandImpl implements MethodService {

    private DeviceMapper deviceMapper;
    private DeviceSensorMapper deviceSensorMapper;
    private RecordDeviceVoltageMapper recordDeviceVoltageMapper;

    @Async
    @Override
    public void deal(TargetModelEntity targetModel) {
        QueryWrapper<DeviceEntity> qw = new QueryWrapper<>();
        qw.lambda().eq(DeviceEntity::getModelId, targetModel.getModelId());
        List<DeviceEntity> list = deviceMapper.selectList(qw);
        for (DeviceEntity entity : list) {
            dealDeviceVoltage(entity);
        }
    }

    private void dealDeviceVoltage(DeviceEntity entity) {
        //查询出关联的采集设备
        List<SensorEntity> sensorEntities = deviceSensorMapper.getSensorByDeviceId(entity.getDeviceId());
        RecordDeviceVoltageEntity voltageEntity = new RecordDeviceVoltageEntity();
        for (SensorEntity sensorEntity : sensorEntities) {
            if (sensorEntity.getSensorType().equals(SensorTypeCodeEnum.WRISTBAND.getCode())) {
                //目前只有机器手环可以采集电压
                String sensorValue = sensorEntity.getSensorValue();
                List<SensorValueTemplate> sensorValueTemplates = JSON.parseArray(sensorValue, SensorValueTemplate.class);

                sensorValueTemplates.forEach(template -> {
                    if (template.getEname().equals(SensorParamEnum.WRISTBAND_UA.getEname())) {
                        voltageEntity.setUa(template.getValue());
                    }
                    if (template.getEname().equals(SensorParamEnum.WRISTBAND_UB.getEname())) {
                        voltageEntity.setUb(template.getValue());
                    }
                    if (template.getEname().equals(SensorParamEnum.WRISTBAND_UC.getEname())) {
                        voltageEntity.setUc(template.getValue());
                    }
                });
                break;
            }
        }
        //有值才记录
        if (voltageEntity.getUa() != null || voltageEntity.getUb() != null || voltageEntity.getUc() != null) {
            voltageEntity.setDeviceId(entity.getDeviceId());
            voltageEntity.setTime(new Date());
            recordDeviceVoltageMapper.insert(voltageEntity);
        }
    }

}
