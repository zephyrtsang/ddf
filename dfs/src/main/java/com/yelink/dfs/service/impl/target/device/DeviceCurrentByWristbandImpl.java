package com.yelink.dfs.service.impl.target.device;

import com.alibaba.fastjson.JSON;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.sensor.SensorParamEnum;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.constant.target.TargetConst;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.mapper.device.DeviceSensorMapper;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.common.RedisService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.inner.data.access.SensorValueTemplate;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zengzhengfu
 * @date 2021/8/7 10:33
 */
@Slf4j
@AllArgsConstructor
@Service(MethodConst.EPT_AUTO_COLLECT)
public class DeviceCurrentByWristbandImpl implements MethodService {

    private DeviceService deviceService;
    private DeviceSensorMapper deviceSensorMapper;
    private RedisService redisService;
    private CommonService commonService;

    @Async
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deal(TargetModelEntity targetModel) {
        List<DeviceEntity> list = deviceService.lambdaQuery().eq(DeviceEntity::getModelId, targetModel.getModelId()).list();

        for (DeviceEntity entity : list) {
            dealDeviceCurrent(entity);
        }
    }


    private void dealDeviceCurrent(DeviceEntity entity) {
        // 查询出关联的采集设备
        Integer deviceId = entity.getDeviceId();
        List<SensorEntity> sensorEntities = deviceSensorMapper.getSensorByDeviceId(deviceId);
        Map<String, String> map = new HashMap<>(10);

        List<SensorEntity> collect = sensorEntities.stream().filter(o -> o.getSensorType().equals(SensorTypeCodeEnum.WRISTBAND.getCode())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(collect)) {
            return;
        }
        SensorEntity sensorEntity = collect.get(0);

        // 目前只有机器手环可以采集电流，在缓存中得到最新的一条
        String key = RedisKeyPrefix.DEVICE_SENSOR_VALUE + sensorEntity.getEui() + "_" + entity.getDeviceId();
        String sensorValue = redisService.popData(key);
        List<SensorValueTemplate> sensorValueTemplates = JSON.parseArray(sensorValue, SensorValueTemplate.class);
        if (CollectionUtils.isEmpty(sensorValueTemplates)) {
            return;
        }
        for (SensorValueTemplate template : sensorValueTemplates) {
            if (template.getEname().equals(SensorParamEnum.WRISTBAND_IA.getEname())) {
                map.put(TargetConst.IA, template.getValue());
                template.setEname(TargetConst.IA);
            }
            if (template.getEname().equals(SensorParamEnum.WRISTBAND_IB.getEname())) {
                map.put(TargetConst.IB, template.getValue());
                template.setEname(TargetConst.IB);
            }
            if (template.getEname().equals(SensorParamEnum.WRISTBAND_IC.getEname())) {
                map.put(TargetConst.IC, template.getValue());
                template.setEname(TargetConst.IC);
            }
            if (template.getEname().equals(SensorParamEnum.WRISTBAND_UA.getEname())) {
                template.setEname(TargetConst.UA);
            }
            if (template.getEname().equals(SensorParamEnum.WRISTBAND_UB.getEname())) {
                template.setEname(TargetConst.UB);
            }
            if (template.getEname().equals(SensorParamEnum.WRISTBAND_UC.getEname())) {
                template.setEname(TargetConst.UC);
            }
            if (template.getEname().equals(SensorParamEnum.WRISTBAND_EPT.getEname())) {
                template.setEname(TargetConst.EPT);
            }
            if (template.getEname().equals(SensorParamEnum.WRISTBAND_PT.getEname())) {
                template.setEname(TargetConst.PT);
            }
            if (template.getEname().equals(SensorParamEnum.WRISTBAND_QT.getEname())) {
                template.setEname(TargetConst.QT);
            }
        }
        getDeviation(map, sensorValueTemplates);
        if (map.size() > 0) {
            commonService.dealTargetData(sensorValueTemplates, entity, null);
        }
    }

    private void getDeviation(Map<String, String> map, List<SensorValueTemplate> sensorValueTemplates) {
        Double ia = Double.valueOf(map.get(TargetConst.IA));
        Double ib = Double.valueOf(map.get(TargetConst.IB));
        Double ic = Double.valueOf(map.get(TargetConst.IC));
        Double min = ia < ib ? ia : ib;
        min = min < ic ? min : ic;
        Double max = ia > ib ? ia : ib;
        max = max > ic ? max : ic;
        SensorValueTemplate build = SensorValueTemplate.builder()
                .ename(TargetConst.CURRENT_DEVIATION)
                .value(String.valueOf(max - min))
                .build();
        sensorValueTemplates.add(build);
    }

}
