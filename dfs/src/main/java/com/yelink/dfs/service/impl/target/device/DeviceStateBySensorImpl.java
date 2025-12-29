package com.yelink.dfs.service.impl.target.device;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.constant.device.DevicesStateEnum;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.DeviceSensorEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.device.DeviceSensorService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.sensor.SensorService;
import com.yelink.dfs.service.target.DeviceStateCommonService;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 设备状态指标
 * 通过采集器状态赋予
 *
 * @author shiqidi
 */
@Slf4j
@AllArgsConstructor
@Service(MethodConst.DEVICE_STATE_BY_ONLY_SENSOR)
public class DeviceStateBySensorImpl implements MethodService {

    private DeviceService deviceService;
    private DictService dictService;

    private DeviceSensorService deviceSensorService;
    private SensorService sensorService;
    private DeviceStateCommonService deviceStateCommonService;

    /**
     * 用于手工上报设备状态时统计
     * 工作、暂停、停止时长
     *
     * @param targetModel
     */
    @Async
    @Override
    public void deal(TargetModelEntity targetModel) {
        Date now = new Date();
        Date recordDate = dictService.getRecordDate(now);
        String recordDateStr = DateUtil.format(recordDate, DateUtil.DATE_FORMAT);
        Date outputBeginTime = dictService.getDayOutputBeginTime(now);

        List<DeviceEntity> devices = deviceService.getListByModelId(targetModel.getModelId());
        if(CollUtil.isEmpty(devices)) {
            return;
        }
        // 批量查
        List<Integer> deviceIds = devices.stream().map(DeviceEntity::getDeviceId).collect(Collectors.toList());
        List<DeviceSensorEntity> deviceSensors = deviceSensorService.lambdaQuery().in(DeviceSensorEntity::getDeviceId, deviceIds).list();
        List<String> euiList = deviceSensors.stream().map(DeviceSensorEntity::getEui).distinct().collect(Collectors.toList());
        List<SensorEntity> allSensors = sensorService.getListByEuis(euiList);
        // 按设备id分组
        Map<Integer, Set<String>> deviceIdGroup = deviceSensors.stream().collect(Collectors.groupingBy(DeviceSensorEntity::getDeviceId, Collectors.mapping(DeviceSensorEntity::getEui, Collectors.toSet())));

        for (DeviceEntity device : devices) {
            Set<String> euiSet = deviceIdGroup.getOrDefault(device.getDeviceId(), new HashSet<>());
            // 设备关联的采集器
            List<SensorEntity> sensors = allSensors.stream().filter(e -> euiSet.contains(e.getEui())).collect(Collectors.toList());
            // 存在一个采集器为在线, 则处于运行状态, 否则停机
            int state = sensors.stream().anyMatch(e -> Boolean.TRUE.equals(e.getOnline())) ? DevicesStateEnum.RUNNING.getCode() : DevicesStateEnum.STOP.getCode();
            deviceStateCommonService.dealDeviceStateAndDuration(targetModel, recordDateStr, outputBeginTime, now, state, device);
        }
    }



}
