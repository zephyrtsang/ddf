package com.yelink.dfs.service.impl.target.record;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.device.DevicesStateEnum;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.DeviceResumeEditDTO;
import com.yelink.dfs.entity.device.dto.DeviceResumeSelectDTO;
import com.yelink.dfs.entity.device.vo.DeviceResumeVO;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceResumeDailyEntity;
import com.yelink.dfs.mapper.target.record.RecordDeviceResumeDailyMapper;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.order.OrderExecuteSeqService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.target.record.RecordDeviceResumeDailyService;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author shiqidi
 */
@Slf4j
@Service
public class RecordDeviceResumeDailyServiceImpl extends ServiceImpl<RecordDeviceResumeDailyMapper, RecordDeviceResumeDailyEntity> implements RecordDeviceResumeDailyService {

    @Resource
    private DictService dictService;

    @Resource
    private OrderExecuteSeqService orderExecuteSeqService;
    @Resource
    @Lazy
    private WorkOrderService workOrderService;
    @Resource
    private MaterialService materialService;
    @Resource
    private DeviceService deviceService;
    @Resource
    private ModelService modelService;
    @Resource
    private RedissonClient redissonClient;

    private static final String DEAL_LOCK = "DEVICE_RESUME_LOCK:";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleDeviceResumeDaily(DeviceEntity entity, Integer oldState, Integer curState) {
        RLock lock = redissonClient.getLock(DEAL_LOCK + entity.getDeviceCode());
        try {
            int waitTime = 0;
            int leaseTime = 10;
            if (lock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS)) {
                deal(entity, oldState, curState);
            }else {
                log.warn("设备[{}]履历等待锁超时, oldState:{}, curState:{}", entity, oldState, curState);
            }
        } catch (Exception e) {
            //解锁
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
            log.error("设备[{}]履历更新加锁失败", entity.getDeviceName(), e);
        }
    }

    private void deal(DeviceEntity entity, Integer oldState, Integer curState) {
        log.info("【设备履历处理】设备id:{}, oldState:{}, curState:{}", entity.getDeviceId(), oldState, curState);
        Date now = new Date();
        Date recordDate = dictService.getRecordDate(now);
        Date naturalDate = DateUtil.dateSub(now);
        // 开始的时间, 默认以现在为准
        Date startTime = now;
        RecordDeviceResumeDailyEntity last = lambdaQuery()
                .eq(RecordDeviceResumeDailyEntity::getDeviceId, entity.getDeviceId())
                .orderByDesc(RecordDeviceResumeDailyEntity::getId)
                .last("limit 1 ")
                .one();
        // 设备关联的工单
        String workOrderNumber = orderExecuteSeqService.getCalOrderByDeviceId(entity.getDeviceId());
        WorkOrderEntity workOrder = StringUtils.isEmpty(workOrderNumber)? null : workOrderService.lambdaQuery().eq(WorkOrderEntity::getWorkOrderNumber, workOrderNumber).one();
        Integer workOrderState = Optional.ofNullable(workOrder).map(WorkOrderEntity::getState).orElse(null);
        // 会导致分隔的条件
        // 1. 设备状态改变
        if(last != null) {
            oldState = last.getDeviceState();
        }
        boolean stateChange = !Objects.equals(curState, oldState);
        // 2. last == null
        // --->
        boolean split = stateChange || last == null;

        if(last != null && last.getEndTime() == null) {
            // 防止多台机器时间不一致导致多条数据
            if(now.before(last.getRecordTime())) {
                return;
            }
            // 3.1 关联的工单改变
            boolean workOrderNumberChange = !Objects.equals(workOrderNumber, last.getWorkOrderNumber());
            // 3.2 工单状态改变
            boolean workOrderStateChange = !Objects.equals(workOrderState, last.getWorkOrderState());
            // 3.3 自然日||首班时间 改变
            Date lastNaturalDate = DateUtil.dateSub(last.getRecordTime());
            boolean naturalChange = !naturalDate.equals(lastNaturalDate) ;
            boolean recordChange = !recordDate.equals(last.getRecordDate());
            // 开始时间需要以分隔时间为准
            if(naturalChange) {
                startTime = naturalDate;
            }
            if(recordChange) {
                startTime = dictService.getBeginTimeByReportDate(recordDate);
            }
            split = split || workOrderNumberChange || workOrderStateChange || naturalChange || recordChange ;
            // 若分隔 -> 处理旧的尾部时间
            if(split) {
                // 上一轮的结束时间 = 本次开始时间 - 1s
                Date lastEndTime = DateUtil.addSec(startTime, -1);
                last.setEndTime(lastEndTime);
            }
            // 其他值的处理
            // 没有尾部时间则取当前时间
            Date tempEndTime = last.getEndTime() != null? last.getEndTime(): now;
            long lastDelta = tempEndTime.getTime() - last.getStartTime().getTime();
            last.setDurationH(calDurationH(lastDelta));
            last.setUpdateTime(now);
            last.setRecordTime(now);
            this.updateById(last);
            log.info("【设备履历处理】设备id:{}. 【更新】履历id:{}, 设备状态:{}, 记录日期：{}", entity.getDeviceId(), last.getId(), last.getDeviceState(), last.getRecordDate());
        }

        // 若没有旧的 || 分隔 -> 增加一条新的数据
        if(split) {
            long delta = now.getTime() - startTime.getTime();
            RecordDeviceResumeDailyEntity newOne = RecordDeviceResumeDailyEntity.builder()
                    .deviceId(entity.getDeviceId())
                    .deviceState(curState)
                    .recordDate(recordDate)
                    .recordTime(now)
                    .workOrderNumber(workOrderNumber)
                    .workOrderState(workOrderState)
                    .materialCode(Optional.ofNullable(workOrder).map(WorkOrderEntity::getMaterialCode).orElse(null))
                    .startTime(startTime)
                    .durationH(calDurationH(delta))
                    .createTime(now)
                    .build();
            this.save(newOne);
            log.info("【设备履历处理】设备id:{}. 【新增】履历id:{}, 设备状态:{}, 记录日期：{}", entity.getDeviceId(), newOne.getId(), newOne.getDeviceState(), newOne.getRecordDate());
        }
    }

    private BigDecimal calDurationH(long delta) {
        BigDecimal divisor = BigDecimal.valueOf(1000 * 60 * 60);
        return BigDecimal.valueOf(delta).divide(divisor, 2, RoundingMode.HALF_UP);
    }


    @Override
    public Page<DeviceResumeVO> getPage(DeviceResumeSelectDTO dto) {
        // 查物料
        LambdaQueryWrapper<RecordDeviceResumeDailyEntity> wrapper = Wrappers.lambdaQuery(RecordDeviceResumeDailyEntity.class);
        if(StringUtils.isNotEmpty(dto.getMaterialName()) || StringUtils.isNotEmpty(dto.getMaterialCode())) {
            List<MaterialEntity> materials = materialService.lambdaQuery()
                    .like(StringUtils.isNotEmpty(dto.getMaterialName()), MaterialEntity::getName, dto.getMaterialName())
                    .like(StringUtils.isNotEmpty(dto.getMaterialCode()), MaterialEntity::getCode, dto.getMaterialCode())
                    .list();
            if(CollUtil.isEmpty(materials)) {
                return new Page<>();
            }
            List<String> materialCodes = materials.stream().map(MaterialEntity::getCode).collect(Collectors.toList());
            wrapper.in(RecordDeviceResumeDailyEntity::getMaterialCode, materialCodes);
        }
        // 查工单
        if(StringUtils.isNotEmpty(dto.getWorkOrderNumber())) {
            List<WorkOrderEntity> workOrders = workOrderService.lambdaQuery().like(WorkOrderEntity::getWorkOrderNumber, dto.getWorkOrderNumber()).list();
            if(CollUtil.isEmpty(workOrders)) {
                return new Page<>();
            }
            List<String> workOrderNumbers = workOrders.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
            wrapper.in(RecordDeviceResumeDailyEntity::getWorkOrderNumber, workOrderNumbers);
        }
        if(StringUtils.isNotEmpty(dto.getDeviceCode()) || StringUtils.isNotEmpty(dto.getDeviceName())) {
            List<DeviceEntity> devices = deviceService.lambdaQuery()
                    .like(StringUtils.isNotEmpty(dto.getDeviceCode()), DeviceEntity::getDeviceCode, dto.getDeviceCode())
                    .like(StringUtils.isNotEmpty(dto.getDeviceName()), DeviceEntity::getDeviceName, dto.getDeviceName())
                    .list();
            if(CollUtil.isEmpty(devices)) {
                return new Page<>();
            }
            List<Integer> deviceIds = devices.stream().map(DeviceEntity::getDeviceId).collect(Collectors.toList());
            wrapper.in(RecordDeviceResumeDailyEntity::getDeviceId, deviceIds);
        }

        wrapper.in(CollUtil.isNotEmpty(dto.getDeviceState()), RecordDeviceResumeDailyEntity::getDeviceState, dto.getDeviceState());
        wrapper.between(StringUtils.isNotBlank(dto.getStartTimeLower()) && StringUtils.isNotBlank(dto.getStartTimeUpper()),
                RecordDeviceResumeDailyEntity::getStartTime, dto.getStartTimeLower(), dto.getStartTimeUpper());
        wrapper.between(StringUtils.isNotBlank(dto.getEndTimeLower()) && StringUtils.isNotBlank(dto.getEndTimeUpper()),
                RecordDeviceResumeDailyEntity::getEndTime, dto.getEndTimeLower(), dto.getEndTimeUpper());
        wrapper.eq(StringUtils.isNotEmpty(dto.getRecordDate()), RecordDeviceResumeDailyEntity::getRecordDate, dto.getRecordDate());
        wrapper.eq(dto.getDeviceId() != null, RecordDeviceResumeDailyEntity::getDeviceId, dto.getDeviceId());
        wrapper.orderByDesc(RecordDeviceResumeDailyEntity::getId);
        Page<RecordDeviceResumeDailyEntity> page = page(dto.sortPage(), wrapper);
        Page<DeviceResumeVO> result = JacksonUtil.convertPage(page, DeviceResumeVO.class);
        showName(result.getRecords());
        return result;
    }

    private void showName(List<DeviceResumeVO> records) {
        if(CollUtil.isEmpty(records)) {
            return ;
        }
        // 设备信息
        Set<Integer> deviceIdSet = records.stream().map(DeviceResumeVO::getDeviceId).collect(Collectors.toSet());
        List<DeviceEntity> devices = deviceService.listByIds(deviceIdSet);
        Map<Integer, DeviceEntity> deviceIdMap = devices.stream().collect(Collectors.toMap(DeviceEntity::getDeviceId, Function.identity()));
        Map<Integer, String> modelIdNameMap = new HashMap<>();
        List<Integer> modelIds = devices.stream().map(DeviceEntity::getModelId).filter(Objects::nonNull).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(modelIds)) {
            modelIdNameMap = modelService.listByIds(modelIds).stream().collect(Collectors.toMap(ModelEntity::getId, ModelEntity::getName));
        }
        // 物料 --> 可能为空
        Set<String> materialCodeSet = records.stream().map(DeviceResumeVO::getMaterialCode).collect(Collectors.toSet());
        Map<String, MaterialEntity> materialCodeMap = CollUtil.isEmpty(materialCodeSet)?  Collections.emptyMap() :
                materialService.lambdaQuery().in(MaterialEntity::getCode, materialCodeSet).list()
                        .stream().collect(Collectors.toMap(MaterialEntity::getCode, Function.identity()));

        for (DeviceResumeVO e : records) {
            DeviceEntity device = deviceIdMap.get(e.getDeviceId());
            if(device != null) {
                e.setDeviceName(device.getDeviceName());
                e.setDeviceCode(device.getDeviceCode());
                e.setTypeCode(device.getTypeCode());
                e.setTypeName(device.getTypeName());
                e.setModelName(modelIdNameMap.get(device.getModelId()));
            }
            MaterialEntity material = materialCodeMap.get(e.getMaterialCode());
            if(material != null) {
                e.setMaterialName(material.getName());
            }
            e.setDeviceStateName(DevicesStateEnum.getNameByCode(e.getDeviceState()));
            e.setWorkOrderStateName(WorkOrderStateEnum.getNameByCode(e.getWorkOrderState()));
        };
    }

    @Override
    public void edit(DeviceResumeEditDTO dto) {
        lambdaUpdate()
                .set(RecordDeviceResumeDailyEntity::getReason, dto.getReason())
                .eq(RecordDeviceResumeDailyEntity::getId, dto.getId())
                .update();
    }
}
