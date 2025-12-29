package com.yelink.dfs.service.impl.target.metrics.method.line;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.constant.code.MaintainTypeEnum;
import com.yelink.dfs.entity.attendance.dto.AttendanceRecordDTO;
import com.yelink.dfs.entity.attendance.vo.AttendanceRecordVO;
import com.yelink.dfs.entity.capacity.vo.CapacityVO;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderLineDayCountEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderPlanEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsLineMonthlyEntity;
import com.yelink.dfs.entity.target.record.RecordWorkOrderStateEntity;
import com.yelink.dfs.service.attendance.AttendanceRecordService;
import com.yelink.dfs.service.capacity.CapacityService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.maintain.MaintainRecordService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.order.RecordWorkOrderLineDayCountService;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfs.service.order.WorkOrderPlanService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.target.metrics.MetricsLineMonthlyService;
import com.yelink.dfs.service.target.record.RecordWorkOrderStateService;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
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
 * 产线每月统计
 * @author idea
 */
@Slf4j
@Service("lineMonthly")
public class LineMonthlyImpl extends AbstractMethodServiceImpl {
    @Resource
    private MetricsLineMonthlyService metricsLineMonthlyService;
    @Resource
    private ProductionLineService productionLineService;
    @Resource
    private DictService dictService;
    @Resource
    private WorkOrderPlanService workOrderPlanService;
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private RecordWorkOrderLineDayCountService recordWorkOrderLineDayCountService;
    @Resource
    private MaintainRecordService maintainRecordService;
    @Resource
    private AttendanceRecordService attendanceRecordService;
    @Resource
    private CapacityService capacityService;
    @Resource
    private RecordWorkOrderStateService recordWorkOrderStateService;
    @Resource
    private RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService;
    @Override
    public void deal(TargetModelEntity entity) {
        Date now = new Date();
        // 月份的开始时间, 也是月份的记录时间
        Date startRecordDate = DateUtil.formatToDate(dictService.getRecordDate(now), DateUtil.MONTH_FORMAT);
        Date endRecordDate = DateUtil.addMonths(startRecordDate, 1);

        // 先构造结果集
        List<MetricsLineMonthlyEntity> results = productionLineService.list().stream().map(e -> MetricsLineMonthlyEntity.builder()
                .lineId(e.getProductionLineId())
                .lineName(e.getName())
                .time(new Date())
                .recordMonth(startRecordDate)
                .build()
        ).collect(Collectors.toList());

        List<RecordWorkOrderLineDayCountEntity> allOrderCountRecords = recordWorkOrderLineDayCountService.lambdaQuery()
                .isNotNull(RecordWorkOrderLineDayCountEntity::getLineId)
                .ge(RecordWorkOrderLineDayCountEntity::getTime, startRecordDate)
                .lt(RecordWorkOrderLineDayCountEntity::getTime, endRecordDate)
                .list();
        // --------- 工单数----------
        // 1. 当日需要生产工单数
        // 1.1 今日完成的工单
        List<RecordWorkOrderStateEntity> orderStateRecords = recordWorkOrderStateService.lambdaQuery()
                .select(RecordWorkOrderStateEntity::getWorkOrder)
                .between(RecordWorkOrderStateEntity::getTime, startRecordDate, endRecordDate)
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
                            .le(WorkOrderEntity::getEndDate, startRecordDate)
                    );
                }).list();
        // 当日已完成工单数 = 需完成工单数中已完成(完成 | 关闭)的工单计数
        List<WorkOrderEntity> allFinishedWorkOrders = allNeedWorkOrders.stream()
                .filter(e -> WorkOrderStateEnum.FINISHED.getCode().equals(e.getState()) || WorkOrderStateEnum.CLOSED.getCode().equals(e.getState()))
                .collect(Collectors.toList());
        Map<Integer, List<WorkOrderEntity>> finishedMap = allFinishedWorkOrders.stream().collect(Collectors.groupingBy(WorkOrderEntity::getLineId));
        for(MetricsLineMonthlyEntity r: results) {
            List<WorkOrderEntity> finishedWorkOrders = finishedMap.getOrDefault(r.getLineId(), Collections.emptyList());
            double finishedOrderQuantity = finishedWorkOrders.size();
            r.setFinishedOrderQuantity(finishedOrderQuantity);
        }



        // --------- 产品数----------
        // 按产线分组的每日（当月）统计
        Map<Integer, List<RecordWorkOrderLineDayCountEntity>> lineIdDayCountMap = allOrderCountRecords.stream().collect(Collectors.groupingBy(RecordWorkOrderLineDayCountEntity::getLineId));
        // 工单列表
        List<String> allWorkOrderNumbers = allOrderCountRecords.stream().map(RecordWorkOrderLineDayCountEntity::getWorkOrderNumber).distinct().collect(Collectors.toList());
        List<WorkOrderEntity> allWorkOrders = workOrderService.simpleList(allWorkOrderNumbers).stream().filter(e -> e.getLineId() != null).collect(Collectors.toList());

        // 工单计划
        List<WorkOrderPlanEntity> allWorkOrderPlans = workOrderPlanService.lambdaQuery()
                .ge(WorkOrderPlanEntity::getTime, startRecordDate)
                .lt(WorkOrderPlanEntity::getTime, endRecordDate)
                .eq(WorkOrderPlanEntity::getWorkOrderNumber, allWorkOrderNumbers)
                .list();
        // 工单号：计划数 Map
        Map<String, Double> workOrderNumberPlanMap = allWorkOrderPlans.stream().collect(Collectors.toMap(
                WorkOrderPlanEntity::getWorkOrderNumber,
                e -> e.getPlanQuantity() != null ? e.getPlanQuantity() : 0d,
                (v1, v2) -> v1)
        );
        // 维修
        List<MaintainRecordEntity> allMaintainRecords = maintainRecordService.lambdaQuery()
                .lt(MaintainRecordEntity::getCreateTime, startRecordDate)
                .ge(MaintainRecordEntity::getCreateTime, endRecordDate)
                .list();
        Map<String, List<MaintainRecordEntity>> workOrderNumberMaintainRecordMap = allMaintainRecords.stream().collect(Collectors.groupingBy(MaintainRecordEntity::getWorkOrder));
        // 工单：人员打卡记录list
        List<AttendanceRecordVO> allAttendanceRecords = attendanceRecordService.recordList(
                AttendanceRecordDTO.builder()
                        .startRecordDate(startRecordDate)
                        .endRecordDate(endRecordDate)
                        .simple(true)
                        .smartCal(true)
                        .build()
        ).getRecords();
        Map<String, List<AttendanceRecordVO>> workOrderNumberAttendanceRecordMap = allAttendanceRecords.stream().collect(Collectors.groupingBy(AttendanceRecordVO::getWorkOrderNumber));
        // 产能
        Map<String, CapacityVO> workOrderCapacityMap = capacityService.getWorkOrderListCapacity(allWorkOrders);

        // 产线 ： 计划数 Map
        Map<Integer, Double> lineIdPlanMap =  allWorkOrders.stream()
                .collect(Collectors.groupingBy(
                                WorkOrderEntity::getLineId,
                                Collectors.summingDouble(e -> workOrderNumberPlanMap.getOrDefault(e.getWorkOrderNumber(), 0d))
                        )
                );
        // 2.5 首次不良
        Map<String, List<RecordWorkOrderUnqualifiedEntity>> unqualifiedRecordsMap = recordWorkOrderUnqualifiedService.workOrderUnqualifiedRecordsMap(allWorkOrderNumbers, startRecordDate, endRecordDate);

        for(MetricsLineMonthlyEntity r: results) {
            Integer lineId = r.getLineId();
            List<RecordWorkOrderLineDayCountEntity> dayCounts = lineIdDayCountMap.getOrDefault(lineId, Collections.emptyList());
            // 维修
            List<MaintainRecordEntity> maintainRecords = dayCounts.stream()
                    .map(o -> workOrderNumberMaintainRecordMap.getOrDefault(o.getWorkOrderNumber(), Collections.emptyList()))
                    .flatMap(Collection::stream).collect(Collectors.toList());
            // 打卡
            List<AttendanceRecordVO> attendanceRecords = dayCounts.stream()
                    .map(o -> workOrderNumberAttendanceRecordMap.getOrDefault(o.getWorkOrderNumber(), Collections.emptyList()))
                    .flatMap(Collection::stream).collect(Collectors.toList());
            // 数量
            double planQuantity = lineIdPlanMap.getOrDefault(lineId, 0d);
            double inputQuantity = dayCounts.stream().map(RecordWorkOrderLineDayCountEntity::getInput).reduce(Double::sum).orElse(0d);
            double produceQuantity = dayCounts.stream().map(RecordWorkOrderLineDayCountEntity::getCount).reduce(Double::sum).orElse(0d);
            double unqualifiedQuantity = dayCounts.stream().map(RecordWorkOrderLineDayCountEntity::getUnqualified).reduce(Double::sum).orElse(0d);
            double directAccessQuantity = produceQuantity - maintainRecords.stream().filter(
                    e -> MaintainTypeEnum.FINISHED.getCode().equals(e.getMaintainResultType())
            ).map(MaintainRecordEntity::getBarCode).distinct().count();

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
            // 生产效率 = 理论产出工时 / 实际投入工时
            Double productEfficiencyRate = NullableDouble.of(theoryWorkingHour).div(actualWorkingHour).cal();

            // 不良品记录数(去重) / 不良项记录数(不去重)
            List<RecordWorkOrderUnqualifiedEntity> codeReports = dayCounts.stream()
                    .map(o -> unqualifiedRecordsMap.getOrDefault(o.getWorkOrderNumber(), Collections.emptyList()))
                    .flatMap(Collection::stream).collect(Collectors.toList());
//            double unqualifiedRecordQuantity = codeReports.stream().map(RecordWorkOrderUnqualifiedEntity::getSequenceId).distinct().count();

            r.setPlanQuantity(planQuantity);
            r.setInputQuantity(inputQuantity);
            r.setProduceQuantity(produceQuantity);
            r.setUnqualifiedQuantity(unqualifiedQuantity);
            r.setDirectAccessQuantity(directAccessQuantity);
            r.setActualWorkingHour(actualWorkingHour);
            r.setTheoryWorkingHour(theoryWorkingHour);
            r.setProductEfficiencyRate(productEfficiencyRate);
            r.setActualCapacity(NullableDouble.of(produceQuantity).div(actualWorkingHour).cal());
            r.setQualifiedRate(NullableDouble.of(produceQuantity).div(produceQuantity + unqualifiedQuantity).cal());
            r.setOrderQuantity((double) dayCounts.size());
//            r.setUnqualifiedRecordQuantity(unqualifiedRecordQuantity);
            r.setUnqualifiedRecordItemQuantity((double) codeReports.size());
        }
        if(CollUtil.isNotEmpty(results)) {
            metricsLineMonthlyService.saveOrUpdateBatchByUnique(results);
            targetAlarmService.triggerAlarmInner(entity, results);
        }
    }
}
