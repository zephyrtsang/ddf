package com.yelink.dfs.service.impl.target.metrics.method.line;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.constant.code.MaintainTypeEnum;
import com.yelink.dfs.entity.order.RecordWorkOrderDayCountEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.event.WorkOrderDayCountDeleteEvent;
import com.yelink.dfs.event.WorkOrderDayCountRelateDeleteEvent;
import com.yelink.dfs.event.WorkOrderDayCountRelateUpdateEvent;
import com.yelink.dfs.event.WorkOrderDayCountUpdateEvent;
import com.yelink.dfs.event.listener.WorkOrderDayCountListener;
import com.yelink.dfs.event.listener.WorkOrderDayCountRelateListener;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfs.entity.attendance.AttendanceEntity;
import com.yelink.dfs.entity.attendance.dto.AttendanceRecordDTO;
import com.yelink.dfs.entity.attendance.vo.AttendanceRecordVO;
import com.yelink.dfs.entity.capacity.vo.CapacityVO;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderLineDayCountEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderPlanEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsLineDailyEntity;
import com.yelink.dfs.entity.target.record.RecordWorkOrderStateEntity;
import com.yelink.dfs.service.attendance.AttendanceRecordService;
import com.yelink.dfs.service.attendance.AttendanceService;
import com.yelink.dfs.service.capacity.CapacityService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.maintain.MaintainRecordService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.order.RecordWorkOrderLineDayCountService;
import com.yelink.dfs.service.order.WorkOrderPlanService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.target.metrics.MetricsLineDailyService;
import com.yelink.dfs.service.target.record.RecordWorkOrderStateService;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.NullableDouble;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 产线每日统计
 * @author idea
 */
@Slf4j
@Service("lineDaily")
public class LineDailyImpl extends AbstractMethodServiceImpl implements WorkOrderDayCountListener, WorkOrderDayCountRelateListener {
    @Resource
    private MetricsLineDailyService metricsLineDailyService;
    @Resource
    private DictService dictService;
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private AttendanceRecordService attendanceRecordService;
    @Resource
    private AttendanceService attendanceService;
    @Resource
    private RecordWorkOrderLineDayCountService recordWorkOrderLineDayCountService;
    @Resource
    private RecordWorkOrderStateService recordWorkOrderStateService;
    @Resource
    private ProductionLineService productionLineService;
    @Resource
    private WorkOrderPlanService workOrderPlanService;
    @Resource
    private MaintainRecordService maintainRecordService;
    @Resource
    private CapacityService capacityService;
    @Resource
    private RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService;

    @Override
    public void deal(TargetModelEntity entity) {
        List<MetricsLineDailyEntity> results = dealData(new Date());
        targetAlarmService.triggerAlarmInner(entity, results);
    }

    private List<MetricsLineDailyEntity> dealData(Date curTime) {
        // 记录日期
        Date recordDate = dictService.getRecordDate(curTime);
        // 开始时间 - 结束时间
        Date startTime = dictService.getDayOutputBeginTime(curTime);
        Date endTime = DateUtil.addDate(startTime, 1);

        List<MetricsLineDailyEntity> results = productionLineService.list().stream().map(e -> MetricsLineDailyEntity.builder()
                .lineId(e.getProductionLineId())
                .lineName(e.getName())
                .time(new Date())
                .recordDate(recordDate)
                .build()
        ).collect(Collectors.toList());

        List<RecordWorkOrderLineDayCountEntity> allOrderCountRecords = recordWorkOrderLineDayCountService.lambdaQuery()
                .isNotNull(RecordWorkOrderLineDayCountEntity::getLineId)
                .eq(RecordWorkOrderLineDayCountEntity::getTime, recordDate)
                .list();
        // --------- 工单数----------
        // 1. 当日需要生产工单数
        // 1.1 今日完成的工单
        List<RecordWorkOrderStateEntity> orderStateRecords = recordWorkOrderStateService.lambdaQuery()
                .select(RecordWorkOrderStateEntity::getWorkOrder)
                .between(RecordWorkOrderStateEntity::getTime, startTime, endTime)
                .eq(RecordWorkOrderStateEntity::getState, WorkOrderStateEnum.FINISHED.getCode())
                .list();
        List<String> todayFinishOrderNumbers = orderStateRecords.stream().map(RecordWorkOrderStateEntity::getWorkOrder).collect(Collectors.toList());
        // 1.2 今日有产量的工单
        List<RecordWorkOrderLineDayCountEntity> todayHasCountRecords = allOrderCountRecords.stream().filter(e -> e.getCount() != null && e.getCount() > 0).collect(Collectors.toList());
        List<String> todayHasCountOrderNumber = todayHasCountRecords.stream().map(RecordWorkOrderLineDayCountEntity::getWorkOrderNumber).collect(Collectors.toList());
        List<WorkOrderEntity> allNeedWorkOrders = workOrderService.lambdaQuery()
                // * 必须是产线下的
                .isNotNull(WorkOrderEntity::getLineId)
                .and(w1 -> {
                    // 1.1(今日完成的工单) + 1.2(今日有产量的工单)
                    Set<String> calWorkOrderNumber = Stream.of(todayFinishOrderNumbers, todayHasCountOrderNumber).flatMap(Collection::stream).collect(Collectors.toSet());
                    w1.or(CollUtil.isNotEmpty(calWorkOrderNumber), o -> o.in(WorkOrderEntity::getWorkOrderNumber, calWorkOrderNumber));
                    // 1.3计划完成时间小于等于今天且未完成的工单
                    w1.or(o -> o
                            .in(WorkOrderEntity::getState,
                                    WorkOrderStateEnum.RELEASED.getCode(),
                                    WorkOrderStateEnum.INVESTMENT.getCode(),
                                    WorkOrderStateEnum.HANG_UP.getCode()
                            )
                            .le(WorkOrderEntity::getEndDate, startTime)
                    );
                }).list();

        // 2. 计划生产工单数量
        // 2.1 工单今日存在日计划数
        List<WorkOrderPlanEntity> allWorkOrderPlans = workOrderPlanService.lambdaQuery()
                .eq(WorkOrderPlanEntity::getTime, recordDate)
                .list();
        List<WorkOrderPlanEntity> todayHasPlans = allWorkOrderPlans.stream().filter(e -> e.getPlanQuantity() != null && e.getPlanQuantity() > 0).collect(Collectors.toList());
        List<String> todayHasPlanWorkOrderNumbers = todayHasPlans.stream().map(WorkOrderPlanEntity::getWorkOrderNumber).collect(Collectors.toList());
        List<WorkOrderEntity> allPlanWorkOrders = CollUtil.isEmpty(todayHasPlanWorkOrderNumbers)? Collections.emptyList() : workOrderService.lambdaQuery()
                .isNotNull(WorkOrderEntity::getLineId)
                .in(WorkOrderEntity::getWorkOrderNumber, todayHasPlanWorkOrderNumbers)
                .in(WorkOrderEntity::getState,
                        WorkOrderStateEnum.RELEASED.getCode(),
                        WorkOrderStateEnum.INVESTMENT.getCode(),
                        WorkOrderStateEnum.HANG_UP.getCode(),
                        WorkOrderStateEnum.FINISHED.getCode()
                )
                // 2.3 以上需要除去 今日完成的工单
                .notIn(CollUtil.isNotEmpty(todayFinishOrderNumbers), WorkOrderEntity::getWorkOrderNumber, todayFinishOrderNumbers)
                .list();

        // 3 当日已完成工单数 = 需完成工单数中已完成(完成 | 关闭)的工单计数
        List<WorkOrderEntity> allFinishedWorkOrders = allNeedWorkOrders.stream()
                .filter(e -> WorkOrderStateEnum.FINISHED.getCode().equals(e.getState()) || WorkOrderStateEnum.CLOSED.getCode().equals(e.getState()))
                .collect(Collectors.toList());

        Map<Integer, List<WorkOrderEntity>> needMap = allNeedWorkOrders.stream().collect(Collectors.groupingBy(WorkOrderEntity::getLineId));
        Map<Integer, List<WorkOrderEntity>> planMap = allPlanWorkOrders.stream().collect(Collectors.groupingBy(WorkOrderEntity::getLineId));
        Map<Integer, List<WorkOrderEntity>> finishedMap = allFinishedWorkOrders.stream().collect(Collectors.groupingBy(WorkOrderEntity::getLineId));
        Map<Integer, List<RecordWorkOrderLineDayCountEntity>> actualMap = todayHasCountRecords.stream().collect(Collectors.groupingBy(RecordWorkOrderLineDayCountEntity::getLineId));
        for(MetricsLineDailyEntity r: results) {
            List<WorkOrderEntity> needWorkOrders = needMap.getOrDefault(r.getLineId(), Collections.emptyList());
            List<WorkOrderEntity> planWorkOrders = planMap.getOrDefault(r.getLineId(), Collections.emptyList());
            List<WorkOrderEntity> finishedWorkOrders = finishedMap.getOrDefault(r.getLineId(), Collections.emptyList());
            List<RecordWorkOrderLineDayCountEntity> actualWorkOrders = actualMap.getOrDefault(r.getLineId(), Collections.emptyList());
            double needOrderQuantity = needWorkOrders.size();
            double planOrderQuantity = planWorkOrders.size();
            double actualOrderQuantity = actualWorkOrders.size();
            double finishedOrderQuantity = finishedWorkOrders.size();
            r.setNeedOrderQuantity(needOrderQuantity);
            r.setPlanOrderQuantity(planOrderQuantity);
            r.setActualOrderQuantity(actualOrderQuantity);
            r.setFinishedOrderQuantity(finishedOrderQuantity);
            r.setFinishedOrderRate(NullableDouble.of(finishedOrderQuantity).div(needOrderQuantity).cal());
        }

        // --------- 产品数----------
        // 1.1按产线分组的每日统计
        Map<Integer, List<RecordWorkOrderLineDayCountEntity>> lineIdDayCountMap = allOrderCountRecords.stream().collect(Collectors.groupingBy(RecordWorkOrderLineDayCountEntity::getLineId));

        // 2.1按产线分组的计划数统计
        // 工单计划数
        Map<String, Double> workOrderNumberPlanMap = allWorkOrderPlans.stream().collect(Collectors.toMap(
                WorkOrderPlanEntity::getWorkOrderNumber,
                e -> e.getPlanQuantity() != null ? e.getPlanQuantity() : 0d,
                (v1, v2) -> v1)
        );
        Set<String> planToWorkOrderNumbers = workOrderNumberPlanMap.keySet();

        // 2.2按产线分组的维修数
        // 查维修数量, 需要过滤没有产线的
        // 工单：维修记录list
        List<MaintainRecordEntity> allMaintainRecords = maintainRecordService.lambdaQuery()
                .lt(MaintainRecordEntity::getCreateTime, endTime)
                .ge(MaintainRecordEntity::getCreateTime, startTime)
                .list();
        Map<String, List<MaintainRecordEntity>> workOrderNumberMaintainRecordMap = allMaintainRecords.stream().collect(Collectors.groupingBy(MaintainRecordEntity::getWorkOrder));
        Set<String> maintainWorkOrderNumbers = workOrderNumberMaintainRecordMap.keySet();

        // 2.3按产线分组的打卡记录
        // 工单：人员打卡记录list
        List<AttendanceRecordVO> allAttendanceRecords = attendanceRecordService.recordList(
                AttendanceRecordDTO.builder()
                        .recordDate(recordDate)
                        .simple(true)
                        .smartCal(true)
                        .build()
        ).getRecords();
        Map<String, List<AttendanceRecordVO>> workOrderNumberAttendanceRecordMap = allAttendanceRecords.stream().collect(Collectors.groupingBy(AttendanceRecordVO::getWorkOrderNumber));
        Set<String> attendanceWorkOrderNumbers = workOrderNumberAttendanceRecordMap.keySet();

        // ---合并查询，减少调用次数--- 并过滤掉没有产线的
        Set<String> allWorkOrderNumbers = Stream.of(planToWorkOrderNumbers, maintainWorkOrderNumbers, attendanceWorkOrderNumbers).flatMap(Collection::stream).collect(Collectors.toSet());
        List<WorkOrderEntity> allWorkOrders = workOrderService.simpleList(allWorkOrderNumbers).stream().filter(e -> e.getLineId() != null).collect(Collectors.toList());

        // 2.1.*
        Map<Integer, Double> lineIdPlanMap =  allWorkOrders.stream()
                .filter(e -> planToWorkOrderNumbers.contains(e.getWorkOrderNumber()))
                .collect(Collectors.groupingBy(
                        WorkOrderEntity::getLineId,
                        Collectors.summingDouble(e -> workOrderNumberPlanMap.getOrDefault(e.getWorkOrderNumber(), 0d))
                )
        );
        // 2.2.*
        Map<Integer, List<WorkOrderEntity>> maintainLineIdWorkOrderMap = allWorkOrders.stream().filter(e -> maintainWorkOrderNumbers.contains(e.getWorkOrderNumber()))
                .collect(Collectors.groupingBy(WorkOrderEntity::getLineId));
        Map<Integer, List<MaintainRecordEntity>> lineIdMaintainsMap = maintainLineIdWorkOrderMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                e -> e.getValue().stream().map(innerOrder -> workOrderNumberMaintainRecordMap.get(innerOrder.getWorkOrderNumber())).filter(Objects::nonNull).flatMap(Collection::stream).collect(Collectors.toList())
        ));
        // 2.3.*
        Map<Integer, List<WorkOrderEntity>> attendanceLineIdWorkOrderMap = allWorkOrders.stream().filter(e -> attendanceWorkOrderNumbers.contains(e.getWorkOrderNumber()))
                .collect(Collectors.groupingBy(WorkOrderEntity::getLineId));
        Map<Integer, List<AttendanceRecordVO>> lineIdAttendancesMap = attendanceLineIdWorkOrderMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                e -> e.getValue().stream().map(innerOrder -> workOrderNumberAttendanceRecordMap.get(innerOrder.getWorkOrderNumber())).filter(Objects::nonNull).flatMap(Collection::stream).collect(Collectors.toList())
        ));

        // 2.4 产能
        Map<String, CapacityVO> workOrderCapacityMap = capacityService.getWorkOrderListCapacity(allWorkOrders);
        // 2.5 首次不良
        Map<String, List<RecordWorkOrderUnqualifiedEntity>> unqualifiedRecordsMap = recordWorkOrderUnqualifiedService.workOrderUnqualifiedRecordsMap(allWorkOrderNumbers, startTime, endTime);
        // 2.6 工单按产线分组
        Map<Integer, List<WorkOrderEntity>> lineIdOrderMap = allWorkOrders.stream().collect(Collectors.groupingBy(WorkOrderEntity::getLineId));

        for(MetricsLineDailyEntity r: results) {
            Integer lineId = r.getLineId();
            List<RecordWorkOrderLineDayCountEntity> dayCounts = lineIdDayCountMap.getOrDefault(lineId, Collections.emptyList());
            List<MaintainRecordEntity> maintainRecords = lineIdMaintainsMap.getOrDefault(lineId, Collections.emptyList());
            List<AttendanceRecordVO> attendanceRecords = lineIdAttendancesMap.getOrDefault(lineId, Collections.emptyList());

            double planQuantity = lineIdPlanMap.getOrDefault(lineId, 0d);
            double inputQuantity = dayCounts.stream().map(RecordWorkOrderLineDayCountEntity::getInput).reduce(Double::sum).orElse(0d);
            double produceQuantity = dayCounts.stream().map(RecordWorkOrderLineDayCountEntity::getCount).reduce(Double::sum).orElse(0d);
            double unqualifiedQuantity = dayCounts.stream().map(RecordWorkOrderLineDayCountEntity::getUnqualified).reduce(Double::sum).orElse(0d);
            double directAccessQuantity = produceQuantity - maintainRecords.stream().filter(
                    e -> MaintainTypeEnum.FINISHED.getCode().equals(e.getMaintainResultType())
            ).map(MaintainRecordEntity::getBarCode).distinct().count();
            // 在岗人数
            List<AttendanceEntity> attendanceEntities = attendanceRecords.stream().map(e -> AttendanceEntity.builder()
                    .userId(e.getUserId())
                    .tempUserName(e.getTempUserName())
                    .recordDate(e.getRecordDate())
                    .build()
            ).collect(Collectors.toList());
            long attendanceNum = attendanceService.getAttendanceNum(attendanceEntities, recordDate);
            // 工时
            double actualWorkingHour = attendanceRecords.stream().map(AttendanceRecordVO::getDurationH).filter(Objects::nonNull)
                    .reduce(BigDecimal::add).map(e -> Double.valueOf(e.toString())).orElse(0d);

            // 理论产出工时 = 工单产出数 / 标准产能 * 理论生产人数
            double theoryWorkingHour = dayCounts.stream().map(dayCount -> {
                CapacityVO capacityVO = workOrderCapacityMap.get(dayCount.getWorkOrderNumber());
                if (capacityVO == null) {
                    log.warn("工单号: {} 下未找到产能数据", dayCount.getWorkOrderNumber());
                    return null;
                } else {
                    // 理论产出工时 = 工单产出数 / 标准产能 * 理论生产人数
                    return NullableDouble.of(produceQuantity).div(capacityVO.getCapacity()).cal();
                }
            }).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);

            // 不良品记录数(去重) / 不良项记录数(不去重)
            List<RecordWorkOrderUnqualifiedEntity> codeReports = dayCounts.stream()
                    .map(o -> unqualifiedRecordsMap.getOrDefault(o.getWorkOrderNumber(), Collections.emptyList()))
                    .flatMap(Collection::stream).collect(Collectors.toList());
//            double unqualifiedRecordQuantity = codeReports.stream().map(RecordWorkOrderUnqualifiedEntity::getSequenceId).distinct().count();

            // 生产效率 = 理论产出工时 / 实际投入工时
            Double productEfficiencyRate = NullableDouble.of(theoryWorkingHour).div(actualWorkingHour).cal();

            // 生产时长
            List<WorkOrderEntity> workOrders = lineIdOrderMap.getOrDefault(lineId, Collections.emptyList());
            double productWorkingHour = workOrders.stream().filter(e -> e.getActualWorkingHours() != null).mapToDouble(WorkOrderEntity::getActualWorkingHours).sum();

            r.setPlanQuantity(planQuantity);
            r.setInputQuantity(inputQuantity);
            r.setProduceQuantity(produceQuantity);
            r.setUnqualifiedQuantity(unqualifiedQuantity);
            r.setDirectAccessQuantity(directAccessQuantity);
            r.setWorkingPeopleQuantity((double) attendanceNum);
            r.setActualWorkingHour(actualWorkingHour);
            r.setTheoryWorkingHour(theoryWorkingHour);
            r.setProductWorkingHour(productWorkingHour);
            r.setProductEfficiencyRate(productEfficiencyRate);
            r.setActualCapacity(NullableDouble.of(produceQuantity).div(actualWorkingHour).cal());
            r.setFinishRate(NullableDouble.of(produceQuantity).div(planQuantity).cal());
            r.setQualifiedRate(NullableDouble.of(produceQuantity).div(produceQuantity + unqualifiedQuantity).cal());
//            r.setUnqualifiedRecordQuantity(unqualifiedRecordQuantity);
            r.setUnqualifiedRecordItemQuantity((double) codeReports.size());
        }
        if(CollUtil.isNotEmpty(results)) {
            metricsLineDailyService.saveOrUpdateBatchByUnique(results);
        }
        return results;
    }

    private void dealListener(List<Date> recordDates, String logInfo) {
        if(noExists()) {
            return;
        }
        Date nowRecordDate = dictService.getRecordDate(new Date());
        // workOrderLineDayCount 与 workOrderDayCount 触发时机其实是一样的
        log.info("[产线每日统计]: 监听到{}", logInfo);
        for(Date recordDate: recordDates) {
            // 不是今天的才更新
            if(!nowRecordDate.equals(recordDate)) {
                dealData(dictService.getBeginTimeByReportDate(recordDate));
            }
        }
    }
    @Override
    public void dayCountUpdateListener(WorkOrderDayCountUpdateEvent event) {
        dealListener(event.getChangeProp(RecordWorkOrderDayCountEntity::getTime), "lineDayCount发生更新");
    }

    @Override
    public void dayCountDeleteListener(WorkOrderDayCountDeleteEvent event) {
        dealListener(event.getChangeProp(RecordWorkOrderDayCountEntity::getTime), "lineDayCount发生删除");
    }

    @Override
    public void workOrderDayCountRelateUpdateListener(WorkOrderDayCountRelateUpdateEvent event) {
        dealListener(event.getChangeProp(RecordWorkOrderDayCountEntity::getTime), "workOrder发生关联更新");
    }

    @Override
    public void WorkOrderDayCountRelateDeleteListener(WorkOrderDayCountRelateDeleteEvent event) {
        dealListener(event.getChangeProp(RecordWorkOrderDayCountEntity::getTime), "workOrder发生关联删除");
    }
}
