package com.yelink.dfs.service.impl.target.metrics.method.workorder;

import cn.hutool.core.bean.BeanUtil;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitRelationEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderHourlySumEntity;
import com.yelink.dfs.entity.order.dto.ShowExtraNameDTO;
import com.yelink.dfs.entity.reporter.dto.CodeReportAccessDTO;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderHourlyEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsWorkOrderHourlyDeltaDTO;
import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfs.event.ReportLineUpdateEvent;
import com.yelink.dfs.event.listener.ReportLineListener;
import com.yelink.dfs.service.code.CodeReportService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfs.service.order.WorkOrderHourlySumService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrderHourlyService;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.NullableDouble;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 生产工单统计
 * @author idea
 */
@Deprecated
@Service("systemCollectWorkOrderHourlyMonitor")
@Slf4j
public class WorkOrderHourlyMonitorImpl extends AbstractMethodServiceImpl implements ReportLineListener {

    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private MetricsWorkOrderHourlyService metricsWorkOrderHourlyService;
    @Resource
    private WorkOrderHourlySumService workOrderHourlySumService;
    @Resource
    private RedissonClient redissonClient;
    @Resource
    private RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService;
    @Resource
    private CodeReportService codeReportService;
    @Resource
    private WorkOrderBasicUnitRelationService workOrderBasicUnitRelationService;

    @Override
    public void deal(TargetModelEntity entity) {
        RLock lock = redissonClient.getLock("WORK_ORDER_HOURLY");
        try {
            int waitTime = 3;
            int leaseTime = 180;
            if (lock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS)) {
                dealData(entity);
            }
        } catch (Exception e) {
            log.error("处理工单每小时监控遇到问题: {}", e.getMessage());
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
    private void dealData(TargetModelEntity entity) {
        // 时间
        Date now = new Date();
        Date recordTime = DateUtil.getTimeIgnoreMs(now);
        Date endTime = DateUtil.addHour(recordTime, 1);
        // 先查工单
        List<WorkOrderEntity> workOrders = workOrderService.lambdaQuery()
                .in(WorkOrderEntity::getState, WorkOrderStateEnum.INVESTMENT.getCode(), WorkOrderStateEnum.HANG_UP.getCode())
                .or(wrapper -> wrapper
                        .eq(WorkOrderEntity::getState, WorkOrderStateEnum.FINISHED.getCode())
                        .ge(WorkOrderEntity::getStateChangeTime, recordTime)
                        .lt(WorkOrderEntity::getStateChangeTime, endTime)
                )
                .list();
        if(CollectionUtils.isEmpty(workOrders)) {
            log.info("[工单每小时监控]: 当前没有正在投产的工单");
            return;
        }
        workOrderService.showWorkOrdersExtraName(workOrders, ShowExtraNameDTO.builder().material(true).build());
        List<String> workOrderNumbers = workOrders.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());

        // 首次不良
        Map<String, List<RecordWorkOrderUnqualifiedEntity>> unqualifiedRecordsMap = recordWorkOrderUnqualifiedService.workOrderUnqualifiedRecordsMap(workOrderNumbers, recordTime, endTime);

        // 每个工单分组： 当前记录时间（整点）的delta数据
        List<MetricsWorkOrderHourlyEntity> lastDeltaRecords = metricsWorkOrderHourlyService.lambdaQuery()
                .in(MetricsWorkOrderHourlyEntity::getWorkOrderNumber, workOrderNumbers)
                .eq(MetricsWorkOrderHourlyEntity::getRecordTime, recordTime)
                .list();
        Map<String, MetricsWorkOrderHourlyEntity> lastDeltaRecordMap = lastDeltaRecords.stream().collect(Collectors.toMap(MetricsWorkOrderHourlyEntity::getWorkOrderNumber, Function.identity(), (v1, v2) -> v2));

        // 扫码相关
        Map<String, Integer> directAccessMap = codeReportService.accessQuantityMap(CodeReportAccessDTO.builder()
                .isFirstUnqualified(false)
                .relationNumbers(workOrderNumbers)
                .reportTimeDown(recordTime)
                .reportTimeUp(endTime)
                .build()
        );
        // 生产基本单元
        Map<String, List<WorkOrderBasicUnitRelationEntity>> basicUnitMap = workOrderBasicUnitRelationService.groupByWorkOrderNumbers(workOrderNumbers);

        // 要保存的数据
        List<WorkOrderHourlySumEntity> sumMonitorSaveList = new ArrayList<>();
        List<MetricsWorkOrderHourlyEntity> deltaMonitorSaveList = new ArrayList<>();

        for (WorkOrderEntity workOrder: workOrders) {
            try {
                String workOrderNumber = workOrder.getWorkOrderNumber();
                String materialCode = workOrder.getMaterialCode();
                String materialName = workOrder.getMaterialName();
                double produceQuantity = Optional.ofNullable(workOrder.getFinishCount()).orElse(0d);
                double unqualifiedQuantity = Optional.ofNullable(workOrder.getUnqualified()).orElse(0d);
                double inputQuantity = Optional.ofNullable(workOrder.getInputTotal()).orElse(0d);
                // 生产基本单元
                List<WorkOrderBasicUnitRelationEntity> basicUnitRelations = basicUnitMap.getOrDefault(workOrderNumber, Collections.emptyList()).stream()
                        .filter(e -> Objects.equals(workOrder.getWorkCenterType(), e.getWorkCenterType()))
                        .collect(Collectors.toList());

                // 查最近2条求和的
                List<WorkOrderHourlySumEntity> lastSums = workOrderHourlySumService.getLast2(workOrderNumber, recordTime);

                MetricsWorkOrderHourlyEntity delta;
                WorkOrderHourlySumEntity sum = new WorkOrderHourlySumEntity();
                sum.setWorkOrderNumber(workOrderNumber);
                sum.setProduceQuantity(produceQuantity);
                sum.setUnqualifiedQuantity(unqualifiedQuantity);
                sum.setInputQuantity(inputQuantity);

                // 插入一条新的： 之前没有记录
                if (CollectionUtils.isEmpty(lastSums)) {
                    delta = BeanUtil.copyProperties(sum, MetricsWorkOrderHourlyEntity.class);

                } else {
                    // 插入一条新的： 当前时间 - 最后一条的记录时间 > 1h
                    WorkOrderHourlySumEntity lastSum = lastSums.get(0);
                    if (DateUtil.addHour(now, -1).compareTo(lastSum.getRecordTime()) > 0) {
                        delta = deltaMonitor(sum, lastSum);

                        // 其他的都是更新: sum与delta都要赋予id
                    } else {
                        // 如果只有一条，则不需要减去差量，直接用总的
                        if (lastSums.size() == 1) {
                            delta = BeanUtil.copyProperties(sum, MetricsWorkOrderHourlyEntity.class);
                        } else {
                            // 不止一条，用倒数第二条做差量
                            WorkOrderHourlySumEntity last2Sum = lastSums.get(1);
                            delta = deltaMonitor(sum, last2Sum);
                        }
                        MetricsWorkOrderHourlyEntity lastDelta = lastDeltaRecordMap.get(workOrderNumber);
                        delta.setId(Optional.ofNullable(lastDelta).map(MetricsWorkOrderHourlyEntity::getId).orElse(null));
                        sum.setId(lastSum.getId());
                    }
                }
                // 建造delta的其他数据
                buildOtherProps(delta);
                delta.setMaterialCode(materialCode);
                delta.setMaterialName(materialName);
                delta.setTime(now);
                delta.setRecordTime(recordTime);
                // v3.21
                delta.setWorkCenterType(workOrder.getWorkCenterType());
                delta.setProductionBasicUnitId(basicUnitRelations.stream().map(e -> e.getProductionBasicUnitId().toString()).collect(Collectors.joining(Constant.SEP)));
                delta.setProductionBasicUnitName(basicUnitRelations.stream().map(WorkOrderBasicUnitRelationEntity::getProductionBasicUnitName).collect(Collectors.joining(Constant.SEP)));

                // 不良品记录数(去重) / 不良项记录数(不去重)
                List<RecordWorkOrderUnqualifiedEntity> unqualifiedReports = unqualifiedRecordsMap.getOrDefault(workOrderNumber, Collections.emptyList());
//                double unqualifiedRecordQuantity = unqualifiedReports.stream().map(RecordWorkOrderUnqualifiedEntity::getSequenceId).distinct().count();
//                delta.setUnqualifiedRecordQuantity(unqualifiedRecordQuantity);
                delta.setUnqualifiedRecordItemQuantity((double) unqualifiedReports.size());
                // 直通数 = 流水码标记为产出的 - (维修记录在此批流水码中且去重)
                double directAccessQuantity = directAccessMap.getOrDefault(workOrderNumber, 0);
                delta.setDirectAccessQuantity(directAccessQuantity);

                // 求和数据构建
                buildOtherProps(sum);
                sum.setTime(now);
                sum.setRecordTime(recordTime);
                sumMonitorSaveList.add(sum);
                deltaMonitorSaveList.add(delta);
            }catch (Exception e) {
                log.error("出现问题了！工单：{}, msg: {}" ,workOrder.getWorkOrderId(), e.toString());
            }

        }
        metricsWorkOrderHourlyService.saveOrUpdateBatch(deltaMonitorSaveList);
        workOrderHourlySumService.saveOrUpdateBatch(sumMonitorSaveList);
        targetAlarmService.triggerAlarmInner(entity, deltaMonitorSaveList);
    }

    /**
     * 求两个统计的差值
     * @param now 当前总的
     * @param before 上一次总的
     * @return deltaMonitor
     */
    private MetricsWorkOrderHourlyEntity deltaMonitor(WorkOrderHourlySumEntity now, WorkOrderHourlySumEntity before) {
        double produceQuantity = now.getProduceQuantity() - before.getProduceQuantity();
        double unqualifiedQuantity = now.getUnqualifiedQuantity() - before.getUnqualifiedQuantity();
        double inputQuantity = now.getInputQuantity() - before.getInputQuantity();
        MetricsWorkOrderHourlyEntity result = new MetricsWorkOrderHourlyEntity();
        result.setWorkOrderNumber(now.getWorkOrderNumber());
        result.setProduceQuantity(produceQuantity);
        result.setUnqualifiedQuantity(unqualifiedQuantity);
        result.setInputQuantity(inputQuantity);
        return result;
    }
    private void buildOtherProps(WorkOrderHourlySumEntity monitor) {
        double produceQuantity = monitor.getProduceQuantity();
        double unqualifiedQuantity = monitor.getUnqualifiedQuantity();
        double inputQuantity = monitor.getInputQuantity();
        monitor.setQualifiedRate(NullableDouble.of(produceQuantity).div(produceQuantity + unqualifiedQuantity).cal());
        monitor.setMakingQuantity(inputQuantity - produceQuantity);
    }

    @Override
    public void reportLineChangeListener(ReportLineUpdateEvent event) {
        if(noExists()) {
            return;
        }
        log.info("[工单小时进度]: 监听到reportLine发生改变--开始");
        ReportLineEntity newEntity = event.getNewEntity();
        ReportLineEntity oldEntity = event.getOldEntity();
        // 没有新的值，直接返回
        if(newEntity == null) {
            return;
        }
        // 工单号
        String workOrderNumber = newEntity.getWorkOrder();
        Date newRecordTime = DateUtil.getTimeIgnoreMs(newEntity.getReportTime());
        double newFinishCount = Optional.ofNullable(newEntity.getFinishCount()).orElse(0d);
        double newUnqualified = Optional.ofNullable(newEntity.getUnqualified()).orElse(0d);
        MetricsWorkOrderHourlyDeltaDTO newDelta = MetricsWorkOrderHourlyDeltaDTO.builder()
                .workOrderNumber(workOrderNumber)
                .deltaProduceQuantity(newFinishCount)
                .deltaUnqualifiedQuantity(newUnqualified)
                .recordTime(newRecordTime)
                .build();
        double totalDeltaFinishCount = newFinishCount;
        double totalDeltaUnqualified = newUnqualified;

        // 由于当前小时的计算会受到快照的影响，这里需要更新快照
        // 为了性能，只更新最近的两条 [例如当前时间为15:35, 则更新record_time为15:00, 14:00(没有则往前找)]
        List<WorkOrderHourlySumEntity> lastSums = workOrderHourlySumService.getLast2(workOrderNumber, null);
        if(CollectionUtils.isEmpty(lastSums)) {
            return;
        }
        // 旧的
        if(oldEntity != null) {
            Date oldRecordTime = DateUtil.getTimeIgnoreMs(oldEntity.getReportTime());
            double oldFinishCount = Optional.ofNullable(oldEntity.getFinishCount()).orElse(0d);
            double oldUnqualified = Optional.ofNullable(oldEntity.getUnqualified()).orElse(0d);
            totalDeltaFinishCount -= oldFinishCount;
            totalDeltaUnqualified -= oldUnqualified;
            // 新旧都在同一个小时 -> 只更新一条
            if(newRecordTime.equals(oldRecordTime)) {
                newDelta.setDeltaProduceQuantity(totalDeltaFinishCount);
                newDelta.setDeltaUnqualifiedQuantity(totalDeltaUnqualified);
            }else {
                // 旧的也要更新
                MetricsWorkOrderHourlyDeltaDTO oldDelta = MetricsWorkOrderHourlyDeltaDTO.builder()
                        .workOrderNumber(workOrderNumber)
                        .deltaProduceQuantity(-oldFinishCount)
                        .deltaUnqualifiedQuantity(-oldUnqualified)
                        .recordTime(oldRecordTime)
                        .build();
                metricsWorkOrderHourlyService.updateDelta(oldDelta);
            }
        }
        metricsWorkOrderHourlyService.updateDelta(newDelta);

        // 将最终的差量更新就行, 这里将totalDelta的值直接拿来计算即可
        for(WorkOrderHourlySumEntity sum: lastSums) {
            sum.setProduceQuantity(sum.getProduceQuantity() + totalDeltaFinishCount);
            sum.setUnqualifiedQuantity(sum.getUnqualifiedQuantity() + totalDeltaUnqualified);
            sum.setTime(new Date());
            workOrderHourlySumService.updateById(sum);
        }
        log.info("[工单小时进度]: 监听到reportLine发生改变--完成");
    }
}
