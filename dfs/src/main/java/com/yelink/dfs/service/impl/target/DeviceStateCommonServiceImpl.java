package com.yelink.dfs.service.impl.target;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.device.DevicesStateEnum;
import com.yelink.dfs.constant.target.TargetConst;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.device.dto.MetricsDocument;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsDeviceStateDailyEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceInputRateEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceMaintainEntity;
import com.yelink.dfs.entity.target.record.RecordDevicePauseEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceRunEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceStateEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceStopEntity;
import com.yelink.dfs.mapper.device.DeviceMapper;
import com.yelink.dfs.mapper.target.record.RecordDeviceInputRateMapper;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.common.TargetThresholdCommonService;
import com.yelink.dfs.service.target.DeviceStateCommonService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfs.service.target.metrics.MetricsDeviceStateDailyService;
import com.yelink.dfs.service.target.record.RecordDeviceMaintainService;
import com.yelink.dfs.service.target.record.RecordDevicePauseService;
import com.yelink.dfs.service.target.record.RecordDeviceResumeDailyService;
import com.yelink.dfs.service.target.record.RecordDeviceRunService;
import com.yelink.dfs.service.target.record.RecordDeviceStopCountService;
import com.yelink.dfs.service.target.record.RecordDeviceStopService;
import com.yelink.dfs.service.work.calendar.WorkCalendarService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.MathUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @author zhuang
 * @description 设备状态公共方法
 * @Date 2021/7/6
 */
@Service
@AllArgsConstructor
@Slf4j
public class DeviceStateCommonServiceImpl implements DeviceStateCommonService {

    private RedisTemplate<String, Object> redisTemplate;
    private TargetThresholdCommonService targetThresholdCommonService;
    private TargetModelService targetModelService;
    private RecordDeviceRunService recordDeviceRunService;
    private RecordDevicePauseService recordDevicePauseService;
    private RecordDeviceStopService recordDeviceStopService;
    private DeviceMapper deviceMapper;
    private RecordDeviceStopCountService recordDeviceStopCountService;
    private RecordDeviceInputRateMapper recordDeviceInputRateMapper;
    private WorkCalendarService workCalendarService;
    private RecordDeviceMaintainService recordDeviceMaintainService;
    private MetricsDeviceStateDailyService metricsDeviceStateDailyService;
    private RedissonClient redissonClient;
    private MongoTemplate mongoTemplate;
    private RecordDeviceResumeDailyService recordDeviceResumeDailyService;
    private static final String DATA_VAL = ColumnUtil.getField(MetricsDocument::getDataVal);

    private MessagePushToKafkaService messagePushToKafkaService;

    @Async
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void dealDeviceStateAndDuration(TargetModelEntity targetModel,
                                           String recordDateStr, Date outputBeginTime, Date now,
                                           Integer state, DeviceEntity entity) {

        Integer deviceId = entity.getDeviceId();
        String deviceCode = entity.getDeviceCode();
        Date recordDate = DateUtil.parse(recordDateStr, DateUtil.DATE_FORMAT);

        //获取最新的状态记录
        String deviceStateKey = RedisKeyPrefix.getDeviceStateKey(deviceId);
        RecordDeviceStateEntity lastStateEntity = getLastStateRecord(deviceId, deviceStateKey, outputBeginTime);

        //1.添加到RecordDeviceStateMapper表中
        RecordDeviceStateEntity currentStateEntity = RecordDeviceStateEntity.builder().deviceId(deviceId)
                .typeCode(entity.getTypeCode()).dataVal(String.valueOf(state)).state(state).time(now).maintenanceState(entity.getMaintenanceState()).build();
        Map<String, Object> map = BeanUtil.beanToMap(currentStateEntity);
        //recordDeviceStateMapper.insert(currentStateEntity);
        mongoTemplate.insert(map, ColumnUtil.getTableName(currentStateEntity));

        //设置缓存
        IndicatorEntityDTO stateIndicator = IndicatorEntityDTO.builder().deviceId(deviceId).dataVal(String.valueOf(state)).time(DateUtil.dateTimeStr(now)).build();
        redisTemplate.opsForValue().set(RedisKeyPrefix.getDeviceTargetKey(deviceId, Constant.DEVICE_STATE), JSON.toJSONString(stateIndicator));

        //设置现在的记录
        redisTemplate.opsForValue().set(deviceStateKey, JSON.toJSONString(currentStateEntity));

        //状态改变更新设备状态字段
        Integer oldState = lastStateEntity.getState();
        Integer currentState = currentStateEntity.getState();
        boolean stateChange = !state.equals(oldState);
        // 更新设备实体
        DeviceEntity updateDevice = DeviceEntity.builder().deviceId(deviceId).state(currentState).build();
        if (stateChange) {
            updateDevice.setStateUpdateTime(now);
        }
        deviceMapper.updateById(updateDevice);
        //停机次数
        if (stateChange && DevicesStateEnum.STOP.getCode() == currentState) {
            recordDeviceStopCountService.addStopCount(deviceId, entity.getTypeCode(), now);
        }

        //状态改变需要更新原有状态的时长
        if (stateChange) {
            if (oldState == DevicesStateEnum.RUNNING.getCode()) {
                RecordDeviceRunEntity recordDeviceRunEntity = getRecordDeviceRunEntity(recordDateStr, outputBeginTime, now, entity, deviceId, recordDate);
                updateDeviceRun(recordDeviceRunEntity, recordDateStr, true);
            } else if (oldState == DevicesStateEnum.SUSPEND.getCode()) {
                RecordDevicePauseEntity recordDevicePauseEntity = getRecordDevicePauseEntity(recordDateStr, outputBeginTime, now, entity, deviceId, recordDate);
                updateDevicePause(recordDevicePauseEntity, recordDateStr, true);
            } else {
                RecordDeviceStopEntity recordDeviceStopEntity = getRecordDeviceStopEntity(recordDateStr, outputBeginTime, now, entity, deviceId, recordDate);
                updateDeviceStop(recordDeviceStopEntity, recordDateStr, true);
            }
        }

        Long interval = currentStateEntity.getTime().getTime() - lastStateEntity.getTime().getTime();
        Integer incrDurationSec = (interval.intValue()) / 1000;
        if (currentState == DevicesStateEnum.RUNNING.getCode()) {
            String runDurationKey = RedisKeyPrefix.getDeviceTodayRunningDuration(deviceId, recordDateStr);
            Integer running = (Integer) redisTemplate.opsForValue().get(runDurationKey);
            if (running == null) {
                RecordDeviceRunEntity recordDeviceRunEntity = recordDeviceRunService.getByDeviceIdAndDate(deviceId, recordDate);
                if (recordDeviceRunEntity != null) {
                    running = recordDeviceRunEntity.getRunning() * 60;
                } else {
                    running = 0;
                }
            }
            running += incrDurationSec;
            int runningMin = running / 60;

            RecordDeviceRunEntity recordDeviceRunEntity = getRecordDeviceRunEntity(recordDateStr, outputBeginTime, now, entity, deviceId, recordDate);
            recordDeviceRunEntity.setRunning(runningMin);
            updateDeviceRun(recordDeviceRunEntity, recordDateStr, false);

            //更新设备状态持续时间每日聚合表
            updateDayUnion(entity, recordDate, runningMin, DevicesStateEnum.RUNNING.getCode(), recordDate);
            redisTemplate.opsForValue().set(runDurationKey, running, 24, TimeUnit.HOURS);
            judgeThreshold(targetModel.getModelId(), TargetConst.DEVICE_RUNNING_DURATION, runningMin, deviceId, deviceCode, now);
            //设置缓存
            IndicatorEntityDTO build = IndicatorEntityDTO.builder().deviceId(deviceId).dataVal(String.valueOf(runningMin)).time(DateUtil.dateTimeStr(now)).build();
            redisTemplate.opsForValue().set(RedisKeyPrefix.getDeviceTargetKey(deviceId, Constant.DEVICE_RUNNING_DURATION), JSON.toJSONString(build));
            //聚合
            /*String tableName = RecordDeviceRunEntity.class.getAnnotation(TableName.class).value();
            String fieldName = ColumnUtil.getTableField(RecordDeviceRunEntity::getRunning);
            indicatorService.aggregation(tableName, fieldName, entity.getDeviceId(), String.valueOf(runningMin), now, null);*/
        } else if (currentState == DevicesStateEnum.SUSPEND.getCode()) {
            String suspendDurationKey = RedisKeyPrefix.getDeviceTodaySuspendDuration(deviceId, recordDateStr);
            Integer suspend = (Integer) redisTemplate.opsForValue().get(suspendDurationKey);
            if (suspend == null) {
                RecordDevicePauseEntity recordDevicePauseEntity = recordDevicePauseService.getByDeviceIdAndDate(deviceId, recordDate);
                if (recordDevicePauseEntity != null) {
                    suspend = recordDevicePauseEntity.getPause() * 60;
                } else {
                    suspend = 0;
                }
            }
            suspend += incrDurationSec;
            int suspendMin = suspend / 60;

            RecordDevicePauseEntity recordDevicePauseEntity = getRecordDevicePauseEntity(recordDateStr, outputBeginTime, now, entity, deviceId, recordDate);
            recordDevicePauseEntity.setPause(suspendMin);
            updateDevicePause(recordDevicePauseEntity, recordDateStr, false);

            //更新设备状态持续时间每日聚合表
            updateDayUnion(entity, recordDate, suspendMin, DevicesStateEnum.SUSPEND.getCode(), outputBeginTime);
            redisTemplate.opsForValue().set(suspendDurationKey, suspend, 24, TimeUnit.HOURS);
            judgeThreshold(targetModel.getModelId(), TargetConst.DEVICE_PAUSE_DURATION, suspendMin, deviceId, deviceCode, now);
            //设置缓存
            IndicatorEntityDTO build = IndicatorEntityDTO.builder().deviceId(deviceId).dataVal(String.valueOf(suspendMin)).time(DateUtil.dateTimeStr(now)).build();
            redisTemplate.opsForValue().set(RedisKeyPrefix.getDeviceTargetKey(deviceId, Constant.DEVICE_PAUSE_DURATION), JSON.toJSONString(build));
            //聚合
            /*String tableName = RecordDevicePauseEntity.class.getAnnotation(TableName.class).value();
            String fieldName = ColumnUtil.getTableField(RecordDevicePauseEntity::getPause);
            indicatorService.aggregation(tableName, fieldName, entity.getDeviceId(), String.valueOf(suspendMin), now, null);*/
        } else {
            String stopDurationKey = RedisKeyPrefix.getDeviceTodayStopDuration(deviceId, recordDateStr);
            Integer stop = (Integer) redisTemplate.opsForValue().get(stopDurationKey);

            String stopOnWorkDurationKey = RedisKeyPrefix.getDeviceTodayStopOnWorkDuration(deviceId, recordDateStr);
            Integer stopOnWork = (Integer) redisTemplate.opsForValue().get(stopOnWorkDurationKey);

            if (stop == null) {
                RecordDeviceStopEntity recordDeviceStopEntity = recordDeviceStopService.getByDeviceIdAndDate(deviceId, recordDate);
                if (recordDeviceStopEntity != null) {
                    stop = recordDeviceStopEntity.getStop() * 60;
                } else {
                    stop = 0;
                }
            }
            boolean inWorkTime = workCalendarService.inWorkTime(deviceId, ModelEnum.DEVICE.getType(), now);
            if (inWorkTime) {
                if (stopOnWork == null) {
                    RecordDeviceStopEntity latestEntity = recordDeviceStopService.getByDeviceIdAndDate(deviceId, recordDate);
                    stopOnWork = latestEntity == null || latestEntity.getStopOnWork() == null ? 0 : latestEntity.getStopOnWork() * 60;
                }
                stopOnWork = (stopOnWork + incrDurationSec);
            }
            stopOnWork = stopOnWork == null ? null : stopOnWork / 60;

            stop += incrDurationSec;
            int stopMin = stop / 60;

            RecordDeviceStopEntity recordDeviceStopEntity = getRecordDeviceStopEntity(recordDateStr, outputBeginTime, now, entity, deviceId, recordDate);
            recordDeviceStopEntity.setStop(stopMin);
            recordDeviceStopEntity.setStopOnWork(stopOnWork);
            updateDeviceStop(recordDeviceStopEntity, recordDateStr, false);

            //更新设备状态持续时间每日聚合表
            updateDayUnion(entity, recordDate, stopMin, DevicesStateEnum.STOP.getCode(), outputBeginTime);
            redisTemplate.opsForValue().set(stopDurationKey, stop, 24, TimeUnit.HOURS);
            redisTemplate.opsForValue().set(stopOnWorkDurationKey, stopOnWork, 24, TimeUnit.HOURS);
            judgeThreshold(targetModel.getModelId(), TargetConst.DEVICE_STOP_DURATION, stopMin, deviceId, deviceCode, now);
            //设置缓存
            IndicatorEntityDTO build = IndicatorEntityDTO.builder().deviceId(deviceId).dataVal(String.valueOf(stopMin)).time(DateUtil.dateTimeStr(now)).build();
            redisTemplate.opsForValue().set(RedisKeyPrefix.getDeviceTargetKey(deviceId, Constant.DEVICE_STOP_DURATION), JSON.toJSONString(build));
            //聚合
            /*String tableName = RecordDeviceStopEntity.class.getAnnotation(TableName.class).value();
            String fieldName = ColumnUtil.getTableField(RecordDeviceStopEntity::getStop);
            indicatorService.aggregation(tableName, fieldName, entity.getDeviceId(), String.valueOf(stopMin), now, null);*/
        }
        //计算设备维修时长
        if (entity.getMaintenanceState()) {
            String maintainDurationKey = RedisKeyPrefix.getDeviceTodayMaintainDuration(deviceId, recordDateStr);
            Integer maintain = (Integer) redisTemplate.opsForValue().get(maintainDurationKey);
            if (maintain == null) {
                RecordDeviceMaintainEntity recordDeviceMaintainEntity = recordDeviceMaintainService.getByDeviceIdAndDate(deviceId, recordDate);
                if (recordDeviceMaintainEntity != null) {
                    maintain = recordDeviceMaintainEntity.getMaintain() * 60;
                } else {
                    maintain = 0;
                }
            }
            maintain += incrDurationSec;
            int maintainMin = maintain / 60;

            RecordDeviceMaintainEntity recordDeviceMaintainEntity = getRecordDeviceMaintainEntity(recordDateStr, outputBeginTime, now, entity, deviceId, recordDate);
            recordDeviceMaintainEntity.setMaintain(maintainMin);
            updateDeviceMaintain(recordDeviceMaintainEntity, recordDateStr, false);

            redisTemplate.opsForValue().set(maintainDurationKey, maintain, 24, TimeUnit.HOURS);
            //设置缓存
            IndicatorEntityDTO build = IndicatorEntityDTO.builder().deviceId(deviceId).dataVal(String.valueOf(maintainMin)).time(DateUtil.dateTimeStr(now)).build();
            redisTemplate.opsForValue().set(RedisKeyPrefix.getDeviceTargetKey(deviceId, Constant.DEVICE_MAINTAIN_DURATION), JSON.toJSONString(build));
            //聚合
            /*String tableName = RecordDeviceMaintainEntity.class.getAnnotation(TableName.class).value();
            String fieldName = ColumnUtil.getTableField(RecordDeviceMaintainEntity::getMaintain);
            indicatorService.aggregation(tableName, fieldName, entity.getDeviceId(), String.valueOf(maintainMin), now, null);*/
        }
        updateInputRate(targetModel.getModelId(), recordDateStr, now, entity, deviceId);

        recordDeviceResumeDailyService.handleDeviceResumeDaily(entity, oldState, currentState);
        if (stateChange) {
            // 如果状态发生变更，需要发布状态变更消息
            entity.setStateName(DevicesStateEnum.getNameByCode(entity.getState()));
            messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_VALUE_CHAIN_STATE_TOPIC, KafkaMessageTypeEnum.PRODUCTION_EQUIPMENT_STATUS_CHANGE_MESSAGE);
        }
    }

    private RecordDeviceRunEntity getRecordDeviceRunEntity(String recordDateStr, Date outputBeginTime, Date now, DeviceEntity entity, Integer deviceId, Date recordDate) {
        String deviceRunKey = RedisKeyPrefix.getDeviceRunEntity(deviceId, recordDateStr);
        RecordDeviceRunEntity recordDeviceRunEntity = JSONObject.parseObject((String) redisTemplate.opsForValue().get(deviceRunKey), RecordDeviceRunEntity.class);

        if (recordDeviceRunEntity != null) {
            return recordDeviceRunEntity;
        }

        recordDeviceRunEntity = recordDeviceRunService.getByDeviceIdAndDate(deviceId, recordDate);

        if (recordDeviceRunEntity != null) {
            return recordDeviceRunEntity;
        }

        //兼容旧数据
        recordDeviceRunEntity = recordDeviceRunService.getLatestEntity(deviceId, outputBeginTime);
        if (recordDeviceRunEntity == null) {
            //昨日数据入库
            String lastDayRunKey = RedisKeyPrefix.getDeviceRunEntity(deviceId, DateUtil.dateStr(DateUtil.addDate(recordDate, -1)));
            RecordDeviceRunEntity lastDayRecord = JSONObject.parseObject((String) redisTemplate.opsForValue().get(lastDayRunKey), RecordDeviceRunEntity.class);
            if (lastDayRecord != null) {
                recordDeviceRunService.updateById(RecordDeviceRunEntity.builder().id(lastDayRecord.getId()).running(lastDayRecord.getRunning()).build());
            }
            //新一天数据
            recordDeviceRunEntity = RecordDeviceRunEntity.builder().deviceId(deviceId).typeCode(entity.getTypeCode()).running(0).build();
        }
        recordDeviceRunEntity.setId(null);
        recordDeviceRunEntity.setTime(recordDate);
        recordDeviceRunEntity.setLastUpdateTime(now);
        recordDeviceRunService.save(recordDeviceRunEntity);

        return recordDeviceRunEntity;
    }

    private void updateDeviceRun(RecordDeviceRunEntity entity, String recordDateStr, boolean direct) {
        Boolean getLock = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.getDeviceRunDurationIntoDb(entity.getDeviceId()), 1, 5, TimeUnit.MINUTES);
        if (getLock || direct) {
            RecordDeviceRunEntity build = RecordDeviceRunEntity.builder().id(entity.getId()).running(entity.getRunning()).build();
            boolean success = recordDeviceRunService.updateById(build);
            if (!success) {
                entity.setId(null);
                recordDeviceRunService.save(entity);
            }
        }

        String deviceRunKey = RedisKeyPrefix.getDeviceRunEntity(entity.getDeviceId(), recordDateStr);
        redisTemplate.opsForValue().set(deviceRunKey, JSON.toJSONString(entity), 24, TimeUnit.HOURS);
    }

    private RecordDevicePauseEntity getRecordDevicePauseEntity(String recordDateStr, Date outputBeginTime, Date now, DeviceEntity entity, Integer deviceId, Date recordDate) {
        String devicePauseKey = RedisKeyPrefix.getDevicePauseEntity(deviceId, recordDateStr);
        RecordDevicePauseEntity recordDevicePauseEntity = JSONObject.parseObject((String) redisTemplate.opsForValue().get(devicePauseKey), RecordDevicePauseEntity.class);

        if (recordDevicePauseEntity != null) {
            return recordDevicePauseEntity;
        }

        recordDevicePauseEntity = recordDevicePauseService.getByDeviceIdAndDate(deviceId, recordDate);

        if (recordDevicePauseEntity != null) {
            return recordDevicePauseEntity;
        }

        //兼容旧数据
        recordDevicePauseEntity = recordDevicePauseService.getLatestEntity(deviceId, outputBeginTime);
        if (recordDevicePauseEntity == null) {
            //昨日数据入库
            String lastDayPauseKey = RedisKeyPrefix.getDevicePauseEntity(deviceId, DateUtil.dateStr(DateUtil.addDate(recordDate, -1)));
            RecordDevicePauseEntity lastDayRecord = JSONObject.parseObject((String) redisTemplate.opsForValue().get(lastDayPauseKey), RecordDevicePauseEntity.class);
            if (lastDayRecord != null) {
                recordDevicePauseService.updateById(RecordDevicePauseEntity.builder().id(lastDayRecord.getId()).pause(lastDayRecord.getPause()).build());
            }
            //新一天数据
            recordDevicePauseEntity = RecordDevicePauseEntity.builder().deviceId(deviceId).typeCode(entity.getTypeCode()).pause(0).build();
        }
        recordDevicePauseEntity.setId(null);
        recordDevicePauseEntity.setTime(recordDate);
        recordDevicePauseEntity.setLastUpdateTime(now);
        recordDevicePauseService.save(recordDevicePauseEntity);


        return recordDevicePauseEntity;
    }

    private void updateDevicePause(RecordDevicePauseEntity entity, String recordDateStr, boolean direct) {
        Boolean getLock = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.getDevicePauseDurationIntoDb(entity.getDeviceId()), 1, 5, TimeUnit.MINUTES);
        if (getLock || direct) {
            RecordDevicePauseEntity build = RecordDevicePauseEntity.builder().id(entity.getId()).pause(entity.getPause()).build();
            boolean success = recordDevicePauseService.updateById(build);
            if (!success) {
                entity.setId(null);
                recordDevicePauseService.save(entity);
            }
        }

        String devicePauseKey = RedisKeyPrefix.getDevicePauseEntity(entity.getDeviceId(), recordDateStr);
        redisTemplate.opsForValue().set(devicePauseKey, JSON.toJSONString(entity), 24, TimeUnit.HOURS);
    }

    private RecordDeviceStopEntity getRecordDeviceStopEntity(String recordDateStr, Date outputBeginTime, Date now, DeviceEntity entity, Integer deviceId, Date recordDate) {
        String deviceStopKey = RedisKeyPrefix.getDeviceStopEntity(deviceId, recordDateStr);
        RecordDeviceStopEntity recordDeviceStopEntity = JSONObject.parseObject((String) redisTemplate.opsForValue().get(deviceStopKey), RecordDeviceStopEntity.class);

        if (recordDeviceStopEntity != null) {
            return recordDeviceStopEntity;
        }

        recordDeviceStopEntity = recordDeviceStopService.getByDeviceIdAndDate(deviceId, recordDate);

        if (recordDeviceStopEntity != null) {
            return recordDeviceStopEntity;
        }

        //兼容旧数据
        recordDeviceStopEntity = recordDeviceStopService.getLatestEntity(deviceId, outputBeginTime);
        if (recordDeviceStopEntity == null) {
            //昨日数据入库
            String lastDayStopKey = RedisKeyPrefix.getDeviceStopEntity(deviceId, DateUtil.dateStr(DateUtil.addDate(recordDate, -1)));
            RecordDeviceStopEntity lastDayRecord = JSONObject.parseObject((String) redisTemplate.opsForValue().get(lastDayStopKey), RecordDeviceStopEntity.class);
            if (lastDayRecord != null) {
                recordDeviceStopService.updateById(RecordDeviceStopEntity.builder().id(lastDayRecord.getId()).stop(lastDayRecord.getStop()).stopOnWork(lastDayRecord.getStopOnWork()).build());
            }
            //新一天数据
            recordDeviceStopEntity = RecordDeviceStopEntity.builder().deviceId(deviceId).typeCode(entity.getTypeCode()).stop(0).build();
        }
        recordDeviceStopEntity.setId(null);
        recordDeviceStopEntity.setTime(recordDate);
        recordDeviceStopEntity.setLastUpdateTime(now);
        recordDeviceStopService.save(recordDeviceStopEntity);


        return recordDeviceStopEntity;
    }

    private void updateDeviceStop(RecordDeviceStopEntity entity, String recordDateStr, boolean direct) {
        Boolean getLock = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.getDeviceStopDurationIntoDb(entity.getDeviceId()), 1, 5, TimeUnit.MINUTES);
        if (Boolean.TRUE.equals(getLock) || direct) {
            boolean success = recordDeviceStopService.updateById(RecordDeviceStopEntity.builder().id(entity.getId()).stop(entity.getStop()).stopOnWork(entity.getStopOnWork()).build());
            if (!success) {
                entity.setId(null);
                recordDeviceStopService.save(entity);
            }
        }

        String deviceStopKey = RedisKeyPrefix.getDeviceStopEntity(entity.getDeviceId(), recordDateStr);
        redisTemplate.opsForValue().set(deviceStopKey, JSON.toJSONString(entity), 24, TimeUnit.HOURS);
    }

    private RecordDeviceMaintainEntity getRecordDeviceMaintainEntity(String recordDateStr, Date outputBeginTime, Date now, DeviceEntity entity, Integer deviceId, Date recordDate) {
        String deviceMaintainKey = RedisKeyPrefix.getDeviceMaintainEntity(deviceId, recordDateStr);
        RecordDeviceMaintainEntity recordDeviceMaintainEntity = JSONObject.parseObject((String) redisTemplate.opsForValue().get(deviceMaintainKey), RecordDeviceMaintainEntity.class);

        if (recordDeviceMaintainEntity != null) {
            return recordDeviceMaintainEntity;
        }

        recordDeviceMaintainEntity = recordDeviceMaintainService.getByDeviceIdAndDate(deviceId, recordDate);

        if (recordDeviceMaintainEntity != null) {
            return recordDeviceMaintainEntity;
        }

        //兼容旧数据
        recordDeviceMaintainEntity = recordDeviceMaintainService.getLatestEntity(deviceId, outputBeginTime);
        if (recordDeviceMaintainEntity == null) {
            //昨日数据入库
            String lastDayMaintainKey = RedisKeyPrefix.getDeviceMaintainEntity(deviceId, DateUtil.dateStr(DateUtil.addDate(recordDate, -1)));
            RecordDeviceMaintainEntity lastDayRecord = JSONObject.parseObject((String) redisTemplate.opsForValue().get(lastDayMaintainKey), RecordDeviceMaintainEntity.class);
            if (lastDayRecord != null) {
                recordDeviceMaintainService.updateById(RecordDeviceMaintainEntity.builder().id(lastDayRecord.getId()).maintain(lastDayRecord.getMaintain()).build());
            }
            //新一天数据
            recordDeviceMaintainEntity = RecordDeviceMaintainEntity.builder().deviceId(deviceId).typeCode(entity.getTypeCode()).maintain(0).build();
        }
        recordDeviceMaintainEntity.setId(null);
        recordDeviceMaintainEntity.setTime(recordDate);
        recordDeviceMaintainEntity.setLastUpdateTime(now);
        recordDeviceMaintainService.save(recordDeviceMaintainEntity);

        return recordDeviceMaintainEntity;
    }

    private void updateDeviceMaintain(RecordDeviceMaintainEntity entity, String recordDateStr, boolean direct) {
        Boolean getLock = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.getDeviceMaintainDurationIntoDb(entity.getDeviceId()), 1, 5, TimeUnit.MINUTES);
        if (getLock || direct) {
            RecordDeviceMaintainEntity build = RecordDeviceMaintainEntity.builder().id(entity.getId()).maintain(entity.getMaintain()).build();
            boolean success = recordDeviceMaintainService.updateById(build);
            if (!success) {
                entity.setId(null);
                recordDeviceMaintainService.save(entity);
            }
        }

        String deviceMaintainKey = RedisKeyPrefix.getDeviceMaintainEntity(entity.getDeviceId(), recordDateStr);
        redisTemplate.opsForValue().set(deviceMaintainKey, JSON.toJSONString(entity), 24, TimeUnit.HOURS);
    }


    private void updateDayUnion(DeviceEntity device, Date recordDate, int duration, int code, Date outputBeginTime) {
        Integer deviceId = device.getDeviceId();
        String deviceName = device.getDeviceName();
        //1、查询缓存，如果缓存没有数据，则查询数据库，将数据库的数据设置进缓存
        String durationUnionKey = RedisKeyPrefix.getDeviceStateDurationDayUnion(deviceId);
        String json = (String) redisTemplate.opsForValue().get(durationUnionKey);
        MetricsDeviceStateDailyEntity entity = JSONObject.parseObject(json, MetricsDeviceStateDailyEntity.class);
        if (entity == null) {
            RecordDeviceRunEntity recordDeviceRunEntity = recordDeviceRunService.getLatestEntity(deviceId, outputBeginTime);
            RecordDevicePauseEntity recordDevicePauseEntity = recordDevicePauseService.getLatestEntity(deviceId, outputBeginTime);
            RecordDeviceStopEntity recordDeviceStopEntity = recordDeviceStopService.getLatestEntity(deviceId, outputBeginTime);
            entity = MetricsDeviceStateDailyEntity.builder()
                    .deviceId(deviceId)
                    .deviceName(deviceName)
                    .running(recordDeviceRunEntity == null ? 0 : recordDeviceRunEntity.getRunning())
                    .pause(recordDevicePauseEntity == null ? 0 : recordDevicePauseEntity.getPause())
                    .stop(recordDeviceStopEntity == null ? 0 : recordDeviceStopEntity.getStop())
                    .build();
        }
        //每隔一段时间更新一次
        if (code == DevicesStateEnum.RUNNING.getCode()) {
            entity.setRunning(duration);
        } else if (code == DevicesStateEnum.SUSPEND.getCode()) {
            entity.setPause(duration);
        } else {
            entity.setStop(duration);
        }
        entity.setRecordDate(recordDate);
        entity.setTime(new Date());
        // 设置缓存
        redisTemplate.opsForValue().set(durationUnionKey, JSON.toJSONString(entity));
        RLock lock = redissonClient.getLock(RedisKeyPrefix.getDeviceStateDurationDayUnionIntoDb(deviceId));
        try {
            int waitTime = 1;
            int leaseTime = 30;
            if (lock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS)) {
                metricsDeviceStateDailyService.saveOrUpdateDaily(entity);
            }
        } catch (InterruptedException e) {
            log.error("处理设备状态指标加锁遇到问题: {}", e.getMessage());
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }


    private RecordDeviceStateEntity getLastStateRecord(Integer deviceId, String deviceStateKey, Date outputBeginTime) {
        RecordDeviceStateEntity lastStateRecord = JSON.parseObject((String) redisTemplate.opsForValue().get(deviceStateKey), RecordDeviceStateEntity.class);
        if (lastStateRecord == null) {
            /*LambdaQueryWrapper<RecordDeviceStateEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(RecordDeviceStateEntity::getDeviceId, deviceId)
                    .orderByDesc(RecordDeviceStateEntity::getTime).last("limit 1");
            lastStateRecord = recordDeviceStateMapper.selectOne(wrapper);*/

            Query query = new Query().limit(1);
            query.addCriteria(Criteria.where(ColumnUtil.getField(RecordDeviceStateEntity::getDeviceId)).is(deviceId));
            //增加时间限制，减少查询性能消耗
            query.addCriteria(Criteria.where(ColumnUtil.getField(RecordDeviceStateEntity::getTime)).gte(DateUtil.addDate(outputBeginTime,-1))
                    .andOperator(Criteria.where(ColumnUtil.getField(RecordDeviceStateEntity::getTime)).lte(new Date())));
            query.with(Sort.by(Sort.Order.desc(ColumnUtil.getField(RecordDeviceStateEntity::getTime))));
            query.fields().exclude("_id");
            Map map = mongoTemplate.findOne(query, Map.class, ColumnUtil.getTableName(new RecordDeviceStateEntity()));
            lastStateRecord = JacksonUtil.convertObject(map, RecordDeviceStateEntity.class);
        }
        //最后一次记录时间早于今天起始时间
        if (lastStateRecord == null) {
            lastStateRecord = RecordDeviceStateEntity.builder().state(DevicesStateEnum.STOP.getCode())
                    .deviceId(deviceId).time(outputBeginTime).maintenanceState(false).build();
        }
        if (lastStateRecord.getTime().getTime() < outputBeginTime.getTime()) {
            lastStateRecord.setTime(outputBeginTime);
        }
        return lastStateRecord;
    }

    private void judgeThreshold(Integer modelId, String targetName, Integer value, Integer deviceId, String deviceCode, Date now) {
        //判断是否在工作时间段内，不在时间段内不产生告警
        boolean inWorkTime = workCalendarService.inWorkTime(deviceId, ModelEnum.DEVICE.getType(), now);
        if (!inWorkTime) {
            return;
        }
        // 阈值判断
        QueryWrapper<TargetModelEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(TargetModelEntity::getModelId, modelId)
                .eq(TargetModelEntity::getTargetName, targetName);
        TargetModelEntity modelEntity = targetModelService.getOne(wrapper);
        targetThresholdCommonService.judgeThreshold(modelEntity, value, deviceId, deviceCode);
    }

    private void updateInputRate(Integer modelId, String recordDateStr, Date now, DeviceEntity entity, Integer deviceId) {
        //如果没配指标则不处理
        QueryWrapper<TargetModelEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(TargetModelEntity::getModelId, modelId)
                .eq(TargetModelEntity::getTargetName, TargetConst.DEVICE_INPUT_RATE);
        TargetModelEntity modelEntity = targetModelService.getOne(wrapper);
        if (modelEntity == null) {
            return;
        }

        //设备投入率
        Integer run = (Integer) redisTemplate.opsForValue().get(RedisKeyPrefix.getDeviceTodayRunningDuration(deviceId, recordDateStr));
        Integer pause = (Integer) redisTemplate.opsForValue().get(RedisKeyPrefix.getDeviceTodaySuspendDuration(deviceId, recordDateStr));
        run = run == null ? 0 : run;
        pause = pause == null ? 0 : pause;
        Double workDurationUpToNow = workCalendarService.getWorkDurationUpToNow(deviceId, ModelEnum.DEVICE.getType(), now);
        double duration = run + pause;
        if (workDurationUpToNow != null && workDurationUpToNow != 0) {
            duration = workDurationUpToNow * 60;
        }
        Double deviceInputRate = duration == 0 ? 0 : MathUtil.round((double) run / duration, 4);
        RecordDeviceInputRateEntity recordDeviceInputRateEntity = RecordDeviceInputRateEntity.builder()
                .deviceId(entity.getDeviceId())
                .inputRate(deviceInputRate)
                .time(now)
                .build();
        recordDeviceInputRateMapper.insert(recordDeviceInputRateEntity);
    }
}
