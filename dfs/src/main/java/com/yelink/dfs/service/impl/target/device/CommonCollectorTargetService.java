package com.yelink.dfs.service.impl.target.device;

import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.mapper.target.TargetModelMapper;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.common.config.BusinessConfigValueService;
import com.yelink.dfs.service.device.DeviceSensorService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.sensor.SensorService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfscommon.constant.dfs.config.ConfigConstant;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.inner.data.access.JsonObjectEntity;
import com.yelink.inner.data.access.SensorValueTemplate;
import com.yelink.inner.provider.SensorHandler;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;


/**
 * @Description: zengzhengfu
 * @Author: zengzhengfu
 * @Date: 2024/11/7
 */
@Slf4j
@Service
@AllArgsConstructor
public class CommonCollectorTargetService {

    private DeviceService deviceService;
    private DeviceSensorService deviceSensorService;
    private CommonService commonService;
    private TargetModelMapper targetModelMapper;
    private TargetModelService targetModelService;
    private SensorHandler sensorHandler;
    private SensorService sensorService;
    private BusinessConfigValueService businessConfigValueService;
    private static final ConcurrentHashMap<String, Long> targetLatestTimeMap = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Long> rawTimeMap = new ConcurrentHashMap<>();


    public void deal(List<JsonObjectEntity> jsonDataEntities, List<String> sensorValueList, List<SensorEntity> sensorEntityList) {
        //所有原始数据都生成缓存
        sensorService.getSensorRecordEntitiesAndSaveRedisAsync(sensorEntityList);
        HashSet<SensorEntity> rawIntoDB = new HashSet<>();
        String isSaveIot = businessConfigValueService.getValueByRedis(ConfigConstant.IOT_DATA_SAVE);
        if (isSaveIot.equals(ConfigConstant.IOT_DATA_SAVE_ALL)) {
            rawIntoDB.addAll(sensorEntityList);
        }
        for (int i = 0; i < jsonDataEntities.size(); i++) {
            dealSingleIotData(jsonDataEntities.get(i), sensorValueList.get(i), sensorEntityList.get(i), rawIntoDB);
        }
        if (!CollectionUtils.isEmpty(rawIntoDB) && !isSaveIot.equals(ConfigConstant.IOT_DATA_SAVE_NONE)) {
            sensorHandler.accessOrMeasureBatch(new ArrayList<>(rawIntoDB));
        }
    }

    private void dealSingleIotData(JsonObjectEntity jsonObjectEntity, String sensorValues, SensorEntity sensorEntity, HashSet<SensorEntity> rawIntoDB) {
        // 获取采集器绑定的生产设备（可能为一对多）
        String eui = jsonObjectEntity.getDevName();
        List<Integer> deviceList = deviceSensorService.getDeviceIdsBySensor(eui);
        if (CollectionUtils.isEmpty(deviceList)) {
            return;
        }

        List<SensorValueTemplate> sensorValueList = JacksonUtil.parseArray(sensorValues, SensorValueTemplate.class);
        for (Integer deviceId : deviceList) {
            Integer modelId = deviceService.getModelByDeviceId(deviceId);
            //以iot上报的时间为准
            long reportTime = jsonObjectEntity.getDate() != null ? jsonObjectEntity.getDate().getTime() : jsonObjectEntity.getTimestamp();

            //获取需要实时记录的指标名
            List<String> constantTargetList = targetModelMapper.getConstantTargetList(modelId);
            //判断是否包含实时记录指标
            List<SensorValueTemplate> constantSensorValueList = sensorValueList.stream().filter(o -> constantTargetList.contains(o.getEname())).collect(Collectors.toList());

            if (!CollectionUtils.isEmpty(constantSensorValueList)) {
                DeviceEntity deviceEntity = deviceService.getDeviceByRedis(deviceId);
                commonService.dealTargetData(constantSensorValueList, deviceEntity, jsonObjectEntity.getDate());
                rawIntoDB.add(sensorEntity);
                continue;
            }

            List<SensorValueTemplate> list = sensorValueList.stream().filter(o -> !constantTargetList.contains(o.getEname())).collect(Collectors.toList());

            List<SensorValueTemplate> valueTemples = new ArrayList<>();

            for (SensorValueTemplate valueTemplate : list) {
                TargetModelEntity targetModel = targetModelService.getByTargetModelMap(valueTemplate.getEname(), modelId);
                if (targetModel == null) {
                    continue;
                }
                Long interval = getIntervalMillis(targetModel.getFrequency(), targetModel.getFrequencyUnit());
                valueTemplate.setFrequency(interval);
                if (interval == null) {
                    continue;
                }
                //获取上次生成指标的时间
                Long targetLatestTime = getTargetLatestTime(deviceId, valueTemplate.getEname());
                if (targetLatestTime == null || (reportTime - targetLatestTime) >= interval) {
                    valueTemples.add(valueTemplate);
                    putTargetLatestTime(deviceId, valueTemplate.getEname(), reportTime);
                    putRawLatestTime(deviceId, valueTemplate.getEname(), reportTime);
                }
            }
            if (!CollectionUtils.isEmpty(valueTemples)) {
                DeviceEntity deviceEntity = deviceService.getDeviceByRedis(deviceId);
                //处理指标数据
                commonService.dealTargetData(valueTemples, deviceEntity, new Date(reportTime));
                rawIntoDB.add(sensorEntity);
            } else {
                //找到最小频率的指标，在1/2处将原始记录入库
                SensorValueTemplate valueTemplate = list.stream().filter(o -> o.getFrequency() != null).min(Comparator.comparing(SensorValueTemplate::getFrequency)).orElse(null);
                if (valueTemplate != null) {
                    Long frequency = valueTemplate.getFrequency();
                    Long rawLatestTime = getRawLatestTime(deviceId, valueTemplate.getEname());
                    if (rawLatestTime == null || (reportTime - rawLatestTime) >= (frequency / 2)) {
                        rawIntoDB.add(sensorEntity);
                        putRawLatestTime(deviceId, valueTemplate.getEname(), reportTime);
                    }
                }
            }
        }
    }

    private Long getIntervalMillis(Integer frequency, String frequencyUnit) {
        if (frequency == null) {
            return null;
        }
        long millis;
        //分钟的情况较多，放在第一个判断
        if (frequencyUnit.equals(Constant.MINUTE)) {
            millis = 1000L * 60;
        } else if (frequencyUnit.equals(Constant.SECOND)) {
            millis = 1000L;
        } else {
            millis = 1000L * 60 * 60;
        }
        return frequency * millis;
    }

    public Long getTargetLatestTime(Integer deviceId, String targetName) {
        String key = RedisKeyPrefix.getDeviceTargetKey(deviceId, targetName);
        return targetLatestTimeMap.get(key);
    }

    public Long putTargetLatestTime(Integer deviceId, String targetName, Long time) {
        String key = RedisKeyPrefix.getDeviceTargetKey(deviceId, targetName);
        return targetLatestTimeMap.put(key, time);
    }

    public Long getRawLatestTime(Integer deviceId, String targetName) {
        String key = RedisKeyPrefix.getDeviceTargetKey(deviceId, targetName);
        return rawTimeMap.get(key);
    }

    public Long putRawLatestTime(Integer deviceId, String targetName, Long time) {
        String key = RedisKeyPrefix.getDeviceTargetKey(deviceId, targetName);
        return rawTimeMap.put(key, time);
    }


}
