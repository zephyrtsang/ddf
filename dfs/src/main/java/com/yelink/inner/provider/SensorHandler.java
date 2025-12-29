package com.yelink.inner.provider;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.sensor.SensorParamEnum;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.sensor.SensorRecordDocument;
import com.yelink.dfs.entity.target.CountEntity;
import com.yelink.dfs.service.sensor.MemoryCalService;
import com.yelink.dfs.service.sensor.SensorRecordService;
import com.yelink.dfs.service.sensor.SensorService;
import com.yelink.dfs.service.target.CountService;
import com.yelink.inner.data.access.JsonObjectEntity;
import com.yelink.inner.data.access.SensorValueTemplate;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 消息发送
 * @author: shuang
 * @time: 2020/6/12
 */
@Slf4j
@Component
@AllArgsConstructor
public class SensorHandler {

    private SensorService sensorService;
    private RedisTemplate redisTemplate;
    private CountService countService;
    private MemoryCalService memoryCalService;
    private SensorRecordService sensorRecordService;
//    private BusinessConfigValueService businessConfigValueService;


    private static final String FIELD_VALUE_KEY = "fieldValue";
    private static final String VALUE_KEY = "value";
    private static final String ATTR_VALUE_KEY = "attrValue";

    /**
     * 不存在则入网，存在则发送测量消息
     *
     * @param sensorEntity
     * @return
     */
    @Async
    public void accessOrMeasure(SensorEntity sensorEntity) {
        if (sensorExist(sensorEntity.getEui())) {
            pushMeasureMessage(sensorEntity);
        } else {
            sensorEntity.setCreateTime(new Date());
            sensorEntity.setUpdateTime(new Date());
            pushAccessNetMessage(sensorEntity);
        }
    }

    @Async
    public void accessOrMeasureBatch(List<SensorEntity> sensorEntities) {
        for (SensorEntity entity : sensorEntities) {
            if (!sensorExist(entity.getEui())) {
                entity.setCreateTime(new Date());
                entity.setUpdateTime(new Date());
                pushAccessNetMessage(entity);
            }
        }
        sensorService.measureBatchMessage(sensorEntities);
    }

    @Async
    public void accessBatch(List<SensorEntity> sensorEntities) {
        Collection<SensorEntity> values = sensorEntities.stream().collect(Collectors.groupingBy(SensorEntity::getEui, Collectors.collectingAndThen(Collectors.toList(), o -> o.get(0)))).values();
        for (SensorEntity entity : values) {
            if (!sensorExist(entity.getEui())) {
                entity.setCreateTime(new Date());
                entity.setUpdateTime(new Date());
                pushAccessNetMessage(entity);
            }
        }
    }

    public void pushMeasureMessage(SensorEntity sensorEntity) {
        try {
            sensorService.measureMessage(sensorEntity);
        } catch (Exception e) {
            log.error("测量消息推送异常 ", e);
        }
    }

    public void pushAccessNetMessage(SensorEntity sensorEntity) {
        try {
            sensorService.sensorAccessNet(sensorEntity);
        } catch (Exception e) {
            log.error("入网消息推送异常 ", e);
        }
    }

    public boolean sensorExist(String eui) {
        return sensorService.sensorExist(eui);
    }

    public SensorEntity getSensorByEui(String eui) {
        QueryWrapper<SensorEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SensorEntity::getEui, eui);
        return sensorService.getOne(queryWrapper);
    }


    /**
     * 更新设备型号
     *
     * @param
     * @return
     */
    public void updateDeviceModel(JsonObjectEntity jsonDataEntity, String sensorValue) {
        // 获取deviceId
        /*LambdaQueryWrapper<DeviceSensorEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(DeviceSensorEntity::getEui, jsonDataEntity.getDevName()).last("limit 1");
        DeviceSensorEntity deviceSensorEntity = deviceSensorService.getOne(qw);
        if (deviceSensorEntity == null) {
            return;
        }
        // 更新设备型号
        LambdaUpdateWrapper<DeviceEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(DeviceEntity::getDeviceId, deviceSensorEntity.getDeviceId())
                .set(DeviceEntity::getSpModel, DeviceModelEnum.LAMP_EXAMINERS.getCode());
        deviceService.update(updateWrapper);
        LambdaUpdateWrapper<SensorEntity> sensorUw = new LambdaUpdateWrapper<>();
        sensorUw.eq(SensorEntity::getEui, deviceSensorEntity.getEui())
                .set(SensorEntity::getSpModel, DeviceModelEnum.LAMP_EXAMINERS.getCode());
        sensorService.update(sensorUw);*/
    }

    /**
     * 机器手环正常态阈值
     *
     * @param config
     * @return
     */
    public JSONObject getProfileConfig(List<JSONObject> config) {
        JSONObject configJson = new JSONObject();
        for (JSONObject object : config) {
            List<JSONObject> fieldList = (List<JSONObject>) object.get(FIELD_VALUE_KEY);
            for (JSONObject field : fieldList) {
                configJson.put(field.getString(ATTR_VALUE_KEY), field.getFloat(VALUE_KEY));
            }
        }
        return configJson;
    }

    /**
     * 获取最新的值
     *
     * @param eui
     * @param lastRecordKey
     * @return
     */
/*    public String getLastCount(String eui, String lastRecordKey, String targetName) {
        //缓存获取最新值
        String lastValue = (String) redisTemplate.opsForValue().get(lastRecordKey);

        if (StringUtils.isNotBlank(lastValue)) {
            return lastValue;
        }
        //数据库获取最新值
        SensorRecordEntity latestRecord = sensorRecordService.getLatestRecord(eui);
        if (latestRecord != null) {
            String countValue = getCountValue(latestRecord.getSensorValue(), targetName);
            redisTemplate.opsForValue().set(lastRecordKey, String.valueOf(countValue));
            return countValue;
        }
        return null;


    }
    private String getCountValue(String sensorValue, String targetName) {
        List<SensorValueTemplate> templates = JSON.parseArray(sensorValue, SensorValueTemplate.class);
        List<SensorValueTemplate> collect = templates.stream().filter(o -> o.getEname().equals(targetName)).collect(Collectors.toList());
        SensorValueTemplate template = collect.get(0);
        return template.getValue();
    }
    */
    public Double getLastCount(String eui, String lastRecordKey, String countTargetName) {
        //缓存获取最新值
        Double lastValue = (Double) redisTemplate.opsForValue().get(lastRecordKey);

        if (lastValue != null) {
            return lastValue;
        }
        //数据库获取最新值
        SensorRecordDocument latestRecord = sensorRecordService.getLatestRecordByRedis(eui);
        if (latestRecord == null) {
            return null;
        }
        List<SensorValueTemplate> sensorValues = JSON.parseArray(latestRecord.getSensorValue(), SensorValueTemplate.class);

        for (SensorValueTemplate sensorValue : sensorValues) {
            if (!sensorValue.getEname().equals(countTargetName)) {
                continue;
            }
            Double countValue = Double.valueOf(sensorValue.getValue());
            redisTemplate.opsForValue().set(lastRecordKey, countValue);

            return countValue;
        }
        return null;
    }


    /**
     * 设备入库逻辑，0不入库
     * 0的下一个数据、小于上次上报值的数据做标记
     *
     * @param number
     * @param eui
     * @param createTime
     * @param lastCount
     */
    public void insertCount(BigDecimal number, String eui, Date createTime, Double lastCount) {
        //不为0才入count表
        if (number.intValue() == 0) {
            return;
        }

        CountEntity build = CountEntity.builder()
                .eui(eui)
                .count(number.doubleValue())
                .createTime(createTime)
                .build();
        //上次数据为0或者上次计数大于本次，这次做标记
        if (lastCount == null || lastCount == 0 || lastCount > number.doubleValue()) {
            build.setRemark(Constant.ZERO_VALUE);
        }

        //插入计数表
        if (redisTemplate.hasKey(RedisKeyPrefix.getCalTmpList(build.getEui(), SensorParamEnum.NUMBER.getEname()))
                && redisTemplate.hasKey(RedisKeyPrefix.getUpdateEuiMarkKey(build.getEui()))) {
            //异步执行
            countService.saveAsync(build);
        } else {
            //缓存中无队列证明是重启，需要同步插入获取id
            countService.save(build);
        }
        //查询计数器与更新对象之间的关系，如果没有则不做内存计算
        /*if (facCalEuiService.getCountByEui(eui) == 0) {
            //如果没有对象可以更新，则删除队列，避免造成影响
            redisTemplate.delete(RedisKeyPrefix.getCalTmpList(build.getEui()));
            return;
        }*/
        ArrayList<CountEntity> countEntities = new ArrayList<>();
        memoryCalService.calAccumulationInMemory(countEntities, false);
    }

    public void insertCountBatch(List<CountEntity> countEntities) {
        Map<String, List<CountEntity>> collect = countEntities.stream().collect(Collectors.groupingBy(o -> o.getEui() + o.getTargetName()));
        for (Map.Entry<String, List<CountEntity>> entry : collect.entrySet()) {
            memoryCalService.calAccumulationInMemory(entry.getValue(), false);
        }
    }

    public String getAlarmConfig(String eui) {
        QueryWrapper<SensorEntity> queryWrapper = new QueryWrapper<>();
        LambdaQueryWrapper<SensorEntity> lambda = queryWrapper.lambda();
        lambda.select(SensorEntity::getAlarmConfig);
        lambda.eq(SensorEntity::getEui, eui);
        SensorEntity one = sensorService.getOne(queryWrapper);
        if (one == null) {
            return null;
        }
        return one.getAlarmConfig();
    }

    public boolean updateAlarmConfig(String eui, String config) {
        UpdateWrapper<SensorEntity> updateWrapper = new UpdateWrapper<>();
        LambdaUpdateWrapper<SensorEntity> lambda = updateWrapper.lambda();
        lambda.set(SensorEntity::getAlarmConfig, config);
        lambda.eq(SensorEntity::getEui, eui);
        return sensorService.update(updateWrapper);
    }

    /**
     * 判断该数据是否需要丢弃
     *
     * @param number
     * @param lastCount
     * @return
     */
    /*public boolean isValid(Double number, Double lastCount) {
        //抛弃为0的数据
        if (number.equals(0.0)) {
            return false;
        }
        //查询配置的差值
        Double configCount = getCounterConfigDValue();

        // 如果当前数减去上次的数量超过配置的值，则丢弃
        if (lastCount != null && number - lastCount > configCount) {
            return false;
        }

        //场景：突然变小后又恢复
        //此时判断变小的数据，如果是清零的情况是可以接受的，如果变小的数据是一个很大的数值则抛弃
        if (lastCount != null && number < lastCount && number > configCount) {
            return false;
        }
        return true;
    }*/

    /**
     * 计数的差值配置，超过配置则丢弃
     *
     * @return
     */
    /*public Double getCounterConfigDValue() {
        //先从缓存取
        String key = RedisKeyPrefix.getBusinessConfigKey(ConfigConstant.PRODUCTION_AUTO_REPORT_CONFIG_OVER_LIMIT);
        String value = (String) redisTemplate.opsForValue().get(key);
        if (StringUtils.isNotBlank(value)) {
            return Double.parseDouble(value);
        }
        //从数据库获取
        value = businessConfigValueService.getValue(ConfigConstant.PRODUCTION_AUTO_REPORT_CONFIG_OVER_LIMIT);
        if (StringUtils.isBlank(value)) {
            value = "100";
        }
        value = String.valueOf(JSON.parseObject(value, Double.class));

        redisTemplate.opsForValue().set(key, value);
        return Double.parseDouble(value);
    }*/

}
