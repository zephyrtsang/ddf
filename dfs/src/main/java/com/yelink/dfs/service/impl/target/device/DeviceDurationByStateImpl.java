package com.yelink.dfs.service.impl.target.device;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yelink.dfs.constant.device.DevicesStateEnum;
import com.yelink.dfs.constant.target.TargetConst;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.MetricsDocument;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceInputRateEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceMaintainEntity;
import com.yelink.dfs.entity.target.record.RecordDevicePauseEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceRunEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceStateEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceStopEntity;
import com.yelink.dfs.mapper.device.DeviceMapper;
import com.yelink.dfs.mapper.target.record.RecordDeviceInputRateMapper;
import com.yelink.dfs.mapper.target.record.RecordDeviceMaintainMapper;
import com.yelink.dfs.mapper.target.record.RecordDevicePauseMapper;
import com.yelink.dfs.mapper.target.record.RecordDeviceRunMapper;
import com.yelink.dfs.mapper.target.record.RecordDeviceStopMapper;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.TargetThresholdCommonService;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfs.service.work.calendar.WorkCalendarService;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.MathUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.scheduling.annotation.Async;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 工位指标处理
 * 所有的key都是model(大写)+target中缀+id
 *
 * @author zengzhengfu
 * @Date 2021-03-03 15:47
 */
@Slf4j
@AllArgsConstructor
public class DeviceDurationByStateImpl implements MethodService {

    private DeviceMapper deviceMapper;
    private RecordDeviceRunMapper recordDeviceRunMapper;
    private RecordDevicePauseMapper recordDevicePauseMapper;
    private RecordDeviceStopMapper recordDeviceStopMapper;
    private TargetThresholdCommonService targetThresholdCommonService;
    private TargetModelService targetModelService;
    private DictService dictService;
    private RecordDeviceInputRateMapper recordDeviceInputRateMapper;
    private WorkCalendarService workCalendarService;
    private RecordDeviceMaintainMapper recordDeviceMaintainMapper;
    private MongoTemplate mongoTemplate;
    private static final String TIME = ColumnUtil.getField(MetricsDocument::getTime);
    private static final String DEVICE_ID = ColumnUtil.getField(MetricsDocument::getDeviceId);

    /**
     * 工位工作、暂停、停止时长计算
     *
     * @param targetModel
     */
    @Async
    @Override
    public void deal(TargetModelEntity targetModel) {
        log.debug("countDeviceTime开始");
        Date now = new Date();
        Date begin = dictService.getDayOutputBeginTime(now);
        QueryWrapper<DeviceEntity> qw = new QueryWrapper<>();
        qw.lambda().eq(DeviceEntity::getModelId, targetModel.getModelId());
        List<DeviceEntity> list = deviceMapper.selectList(qw);
        for (DeviceEntity entity : list) {
            Integer deviceId = entity.getDeviceId();
            String deviceCode = entity.getDeviceCode();

            /*QueryWrapper<RecordDeviceStateEntity> stateWrapper = new QueryWrapper<>();
            stateWrapper.lambda().eq(RecordDeviceStateEntity::getDeviceId, deviceId)
                    .ge(RecordDeviceStateEntity::getTime, begin)
                    .orderByAsc(RecordDeviceStateEntity::getTime);
            List<RecordDeviceStateEntity> stateEntities = recordDeviceStateMapper.selectList(stateWrapper);*/

            Query query = new Query();
            query.addCriteria(Criteria.where(DEVICE_ID).is(deviceId));
            query.addCriteria(Criteria.where(TIME).gte(begin));
            query.with(Sort.by(Sort.Order.asc(TIME)));
            query.fields().exclude("_id");
            List<Map> maps = mongoTemplate.find(query, Map.class, ColumnUtil.getTableName(new RecordDeviceStateEntity()));
            List<RecordDeviceStateEntity> stateEntities = JSON.parseArray(JSON.toJSONString(maps), RecordDeviceStateEntity.class);


            //取出小于开始时间的一条记录
            /*QueryWrapper<RecordDeviceStateEntity> firstStateWrapper = new QueryWrapper<>();
            firstStateWrapper.lambda().eq(RecordDeviceStateEntity::getDeviceId, deviceId)
                    .lt(RecordDeviceStateEntity::getTime, begin)
                    .orderByDesc(RecordDeviceStateEntity::getTime)
                    .last("limit 1");

            RecordDeviceStateEntity firstState = recordDeviceStateMapper.selectOne(firstStateWrapper);*/

            Query query2 = new Query().limit(1);
            query2.addCriteria(Criteria.where(DEVICE_ID).is(deviceId));
            query2.addCriteria(Criteria.where(TIME).lt(begin));
            query2.with(Sort.by(Sort.Order.desc(TIME)));
            query.fields().exclude("_id");

            Map one = mongoTemplate.findOne(query, Map.class, ColumnUtil.getTableName(new RecordDeviceStateEntity()));
            RecordDeviceStateEntity firstState = JSON.parseObject(JSON.toJSONString(one), RecordDeviceStateEntity.class);
            if (CollectionUtils.isEmpty(stateEntities) && firstState == null) {
                //完全没有记录状态，不进行统计
                continue;
            }
            if (firstState == null) {
                firstState = RecordDeviceStateEntity.builder().state(DevicesStateEnum.STOP.getCode()).maintenanceState(false).build();
            }
            //开始时间插入一条记录
            firstState.setTime(begin);
            stateEntities.add(0, firstState);
            //结束时间插入一条记录,取该集合最后一条记录的状态
            RecordDeviceStateEntity lastStateEntity = stateEntities.get(stateEntities.size() - 1);
            stateEntities.add(RecordDeviceStateEntity.builder()
                    .deviceId(lastStateEntity.getDeviceId())
                    .state(lastStateEntity.getState())
                    .time(now)
                    .maintenanceState(lastStateEntity.getMaintenanceState())
                    .build());


            int start = 0;
            long runSize = 0, pauseSize = 0, stopSize = 0, maintainSize = 0;
            for (int i = 0; i < stateEntities.size() - 1; i++) {
                RecordDeviceStateEntity stateEntity = stateEntities.get(i);
                long interval = stateEntities.get(i + 1).getTime().getTime() - stateEntities.get(start).getTime().getTime();
                if (stateEntity.getState().equals(DevicesStateEnum.RUNNING.getCode())) {
                    runSize += interval;
                }
                if (stateEntity.getState().equals(DevicesStateEnum.SUSPEND.getCode())) {
                    pauseSize += interval;
                }
                if (stateEntity.getState().equals(DevicesStateEnum.STOP.getCode())) {
                    stopSize += interval;
                }
                //维修时长计算
                if (stateEntity.getMaintenanceState()) {
                    maintainSize += interval;
                }
                start = i + 1;
            }
            int run = (int) (runSize / (1000 * 60));
            int pause = (int) (pauseSize / (1000 * 60));
            int stop = (int) (stopSize / (1000 * 60));
            int maintain = (int) (maintainSize / (1000 * 60));
            RecordDeviceRunEntity runEntity = RecordDeviceRunEntity.builder().deviceId(deviceId).running(run).time(now).build();
            recordDeviceRunMapper.insert(runEntity);
            RecordDevicePauseEntity pauseEntity = RecordDevicePauseEntity.builder().deviceId(deviceId).pause(pause).time(now).build();
            recordDevicePauseMapper.insert(pauseEntity);
            RecordDeviceStopEntity stopEntity = RecordDeviceStopEntity.builder().deviceId(deviceId).stop(stop).time(now).build();
            recordDeviceStopMapper.insert(stopEntity);
            RecordDeviceMaintainEntity maintainEntity = RecordDeviceMaintainEntity.builder().deviceId(deviceId).maintain(maintain).time(now).build();
            recordDeviceMaintainMapper.insert(maintainEntity);

            //设备投入率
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


            // 阈值判断
            QueryWrapper<TargetModelEntity> runWrapper = new QueryWrapper<>();
            runWrapper.lambda().eq(TargetModelEntity::getModelId, targetModel.getModelId())
                    .eq(TargetModelEntity::getTargetName, TargetConst.DEVICE_RUNNING_DURATION);
            TargetModelEntity runModelEntity = targetModelService.getOne(runWrapper);
            targetThresholdCommonService.judgeThreshold(runModelEntity, runEntity.getRunning(), deviceId, deviceCode);
            QueryWrapper<TargetModelEntity> pauseWrapper = new QueryWrapper<>();
            pauseWrapper.lambda().eq(TargetModelEntity::getModelId, targetModel.getModelId())
                    .eq(TargetModelEntity::getTargetName, TargetConst.DEVICE_PAUSE_DURATION);
            TargetModelEntity pauseModelEntity = targetModelService.getOne(pauseWrapper);
            targetThresholdCommonService.judgeThreshold(pauseModelEntity, pauseEntity.getPause(), deviceId, deviceCode);
            QueryWrapper<TargetModelEntity> stopWrapper = new QueryWrapper<>();
            stopWrapper.lambda().eq(TargetModelEntity::getModelId, targetModel.getModelId())
                    .eq(TargetModelEntity::getTargetName, TargetConst.DEVICE_STOP_DURATION);
            TargetModelEntity stopModelEntity = targetModelService.getOne(stopWrapper);
            targetThresholdCommonService.judgeThreshold(stopModelEntity, stopEntity.getStop(), deviceId, deviceCode);

            if (recordDeviceInputRateEntity != null) {
                QueryWrapper<TargetModelEntity> inputRateWrapper = new QueryWrapper<>();
                inputRateWrapper.lambda().eq(TargetModelEntity::getModelId, targetModel.getModelId())
                        .eq(TargetModelEntity::getTargetName, TargetConst.DEVICE_INPUT_RATE);
                TargetModelEntity inputRateModelEntity = targetModelService.getOne(inputRateWrapper);
                targetThresholdCommonService.judgeThreshold(inputRateModelEntity, recordDeviceInputRateEntity.getInputRate(), deviceId, deviceCode);
            }
        }
    }


}
