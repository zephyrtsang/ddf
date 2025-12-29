package com.yelink.dfs.service.impl.sensor;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.sensor.SensorParamEnum;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.DeviceSensorEntity;
import com.yelink.dfs.entity.sensor.SensorRecordDocument;
import com.yelink.dfs.entity.target.CountEntity;
import com.yelink.dfs.entity.target.CounterTargetConfigEntity;
import com.yelink.dfs.mapper.common.DictMapper;
import com.yelink.dfs.service.common.config.BusinessConfigValueService;
import com.yelink.dfs.service.device.DeviceSensorService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.model.FacCalEuiService;
import com.yelink.dfs.service.sensor.MemoryCalApplyService;
import com.yelink.dfs.service.sensor.MemoryCalService;
import com.yelink.dfs.service.sensor.SensorRecordService;
import com.yelink.dfs.service.target.CounterTargetConfigService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.constant.dfs.config.ConfigConstant;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.entity.dfs.FacCalEuiEntity;
import com.yelink.inner.data.access.SensorValueTemplate;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.yelink.dfs.constant.RedisKeyPrefix.MEMORY_CAL_TASK_ITEM;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-03 11:16
 */
@Slf4j
@Service
public class MemoryCalServiceImpl implements MemoryCalService {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    @Resource
    private DictMapper dictMapper;
    @Resource
    private FacCalEuiService facCalEuiService;
    @Lazy
    @Resource
    private RedissonClient redissonClient;
    @Resource
    private SensorRecordService sensorRecordService;
    @Resource
    private DeviceSensorService deviceSensorService;
    @Resource
    private DeviceService deviceService;
    @Resource
    private CounterTargetConfigService counterTargetConfigService;
    @Resource
    private BusinessConfigValueService businessConfigValueService;

    @Override
    public void calAccumulationInMemory(List<CountEntity> countEntities, boolean isTask) {
        String eui = countEntities.get(0).getEui();
        String targetName = countEntities.get(0).getTargetName();
        RLock lock = redissonClient.getLock(RedisKeyPrefix.DEAL_MEMORY_LIST + eui + Constant.UNDERLINE + targetName);
        try {
            int waitTime = 30;
            int leaseTime = 30;
            if (lock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS)) {
                String taskKey = MEMORY_CAL_TASK_ITEM + eui + Constant.SPECIAL_SEP + targetName;
                //先删除定时器(避免处理时间过长时，定时任务加重阻塞)
                redisTemplate.delete(taskKey);
                //操作calTmpList加锁，只有一个线程能操作该队列
                dealMemoryList(countEntities, eui, targetName, isTask);
                //起定时器
                if (!isTask) {
                    redisTemplate.opsForValue().set(taskKey, 0, getTaskInterval(), TimeUnit.MILLISECONDS);
                }
            }
        } catch (InterruptedException e) {
            log.error("", e);
            Thread.currentThread().interrupt();
        } finally {
            //解锁
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    private void dealMemoryList(List<CountEntity> countEntities, String eui, String targetName, boolean isTask) {
        //calTmpList存map，map保存时间戳和数量
        String listJson = (String) redisTemplate.opsForValue().get(RedisKeyPrefix.getCalTmpList(eui, targetName));
        List<CountEntity> calTmpList = JSON.parseArray(listJson, CountEntity.class);
        Double count;

        CountEntity lastCountEntity;

        if (isTask) {
            lastCountEntity = calTmpList.get(calTmpList.size() - 1);
            //定时任务触发的
            count = getCountByList(calTmpList);
        } else {
            if (CollectionUtils.isEmpty(calTmpList)) {
                calTmpList = initCalTmpList(eui, targetName);
            }
            calTmpList.addAll(countEntities);

            Date firstCreateTime = calTmpList.get(0).getCreateTime();
            lastCountEntity = calTmpList.get(calTmpList.size() - 1);
            if (lastCountEntity.getCreateTime().getTime() - firstCreateTime.getTime() < getCalInterval()) {
                //没到执行时间，放入队列
                redisTemplate.opsForValue().set(RedisKeyPrefix.getCalTmpList(eui, targetName), JSON.toJSONString(calTmpList));
                return;
            }

            //到了执行时间开始执行
            count = getCountByList(calTmpList);
        }

        if (count != 0) {
            //更新对象
            List<FacCalEuiEntity> listByEui = getFacCalEuiEntities(eui, targetName);

            for (FacCalEuiEntity entity : listByEui) {
                MemoryCalApplyService memoryCalApplyService = (MemoryCalApplyService) SpringUtil.getBean(entity.getType() + Constant.MCA_SERVICE);
                try {
                    long a = System.currentTimeMillis();
                    memoryCalApplyService.deal(eui, null, count, entity);
                    StringBuilder sb = new StringBuilder();
                    sb.append(eui).append("处理时间：").append(entity.getType()).append(":").append((System.currentTimeMillis() - a)).append("毫秒,")
                            .append("计数值：").append(count);
                    log.info(sb.toString());
                } catch (Exception e) {
                    log.error("内存计算结果更新过程发生错误：", e);
                }
            }
        }
        //将本次上报数放入缓存中
        List<CountEntity> newCalTmpList = new ArrayList<>();
        newCalTmpList.add(lastCountEntity);
        redisTemplate.opsForValue().set(RedisKeyPrefix.getCalTmpList(eui, targetName), JSON.toJSONString(newCalTmpList));
    }

    /**
     * 获取更新对象
     *
     * @param eui
     * @param targetName
     * @return
     */
    private List<FacCalEuiEntity> getFacCalEuiEntities(String eui, String targetName) {
        //1、查询采集设备绑定的生产设备
        List<FacCalEuiEntity> listByEui = new ArrayList<>();
        List<DeviceSensorEntity> list = deviceSensorService.lambdaQuery()
                .select(DeviceSensorEntity::getDeviceId)
                .eq(DeviceSensorEntity::getEui, eui).list();
        //2、根据生产设备查询排队工单
        for (DeviceSensorEntity deviceSensorEntity : list) {
            DeviceEntity deviceEntity = deviceService.getDeviceByRedis(deviceSensorEntity.getDeviceId());
            List<CounterTargetConfigEntity> counterTargetEntities = counterTargetConfigService.lambdaQuery()
                    .eq(CounterTargetConfigEntity::getModelId, deviceEntity.getModelId())
                    .eq(CounterTargetConfigEntity::getRelateTargetName, targetName)
                    .list();
            for (CounterTargetConfigEntity counterTargetConfigEntity : counterTargetEntities) {
                listByEui.add(
                        FacCalEuiEntity.builder()
//                                .type(Constant.REPORT_LINE)
                                .type(counterTargetConfigEntity.getCountObject())
                                .eui(eui)
                                .fid(deviceEntity.getFid())
                                .deviceId(deviceEntity.getDeviceId())
                                .build()
                );
            }
        }
        listByEui.addAll(facCalEuiService.getListByEui(eui, targetName));
        return listByEui;
    }

    /**
     * 初始化队列（重放）
     *
     * @param eui
     * @param targetName
     * @return
     */
    private List<CountEntity> initCalTmpList(String eui, String targetName) {
        List<CountEntity> calTmpList = new ArrayList<>();
        //row表获取最后一条记录
        SensorRecordDocument latestRecord = sensorRecordService.getLatestRecordByRedis(eui);
        if (latestRecord == null) {
            return calTmpList;
        }

        if (StringUtils.isBlank(targetName)) {
            targetName = SensorParamEnum.COUNTER_COUNT.getEname();
        }

        List<SensorValueTemplate> sensorValues = JSON.parseArray(latestRecord.getSensorValue(), SensorValueTemplate.class);
        for (SensorValueTemplate sensorValue : sensorValues) {
            if (!sensorValue.getEname().equals(targetName)) {
                continue;
            }
            calTmpList.add(
                    CountEntity.builder()
                            .count(Double.valueOf(sensorValue.getValue()))
                            .createTime(latestRecord.getCreateTime())
                            .targetName(targetName)
                            .build()
            );
            break;
        }
        return calTmpList;
    }

    private Double getCountByList(List<CountEntity> calTmpList) {
        double count = 0.0;
        for (int i = 1; i < calTmpList.size(); i++) {
            Double current = calTmpList.get(i).getCount();
            Double previous = calTmpList.get(i - 1).getCount();
            count += calCount(current, previous);
        }
        return count;
    }

    /**
     * 判断该数据是否需要丢弃
     *
     * @param current
     * @param previous
     * @return
     */
    public double calCount(Double current, Double previous) {
        //查询配置的差值
        Double configCount = getCounterConfigDValue();
        double count = new BigDecimal(current.toString()).subtract(new BigDecimal(previous.toString())).doubleValue();

        if (count >= 0) {
            // 如果当前数减去上次的数量超过配置的值，则返回0
            return count > configCount ? 0 : count;
        }
        //count<0，则视为清零后再上数据，current超过配置则返回0
        return current > configCount ? 0 : current;
    }

    /**
     * 计数的差值配置，超过配置则丢弃
     *
     * @return
     */
    public Double getCounterConfigDValue() {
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
    }

    /**
     * 获取计算时间间隔(milliseconds)
     *
     * @return
     */
    private long getCalInterval() {
        String interval = (String) redisTemplate.opsForValue().get(RedisKeyPrefix.CAL_INTERVAL);
        if (!StringUtils.isEmpty(interval)) {
            return Long.parseLong(interval);
        } else {
            //查询数据库配置
            LambdaQueryWrapper<DictEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(DictEntity::getType, Constant.MEMORY_CAL_INTERVAL);
            DictEntity dict = dictMapper.selectOne(wrapper);
            if (dict != null) {
                redisTemplate.opsForValue().set(RedisKeyPrefix.CAL_INTERVAL, dict.getCode());
                return Long.parseLong(dict.getCode());
            }
        }
        return 5000L;
    }

    /**
     * 获取定时任务时间间隔
     *
     * @return
     */
    private long getTaskInterval() {
        return (long) (getCalInterval() * 1.5);
    }

    @Override
    public void calByTask(String eui, String targetName) {
        Boolean lock = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.MEMORY_CAL_TASK_LOCK_ + eui + targetName, 0, 3, TimeUnit.SECONDS);
        if (lock == null || !lock) {
            return;
        }
        ArrayList<CountEntity> countEntities = new ArrayList<>();
        countEntities.add(CountEntity.builder().eui(eui).targetName(targetName).build());

        calAccumulationInMemory(countEntities, true);
        redisTemplate.delete(RedisKeyPrefix.MEMORY_CAL_TASK_LOCK_ + eui + targetName);

    }

}
