package com.yelink.dfs.service.impl.target.metrics.method.workorder;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.attendance.dto.AttendanceRecordDTO;
import com.yelink.dfs.entity.attendance.vo.AttendanceRecordVO;
import com.yelink.dfs.entity.capacity.vo.CapacityVO;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitDayCountEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitInputRecordEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitRelationEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderPlanEntity;
import com.yelink.dfs.entity.order.dto.ShowExtraNameDTO;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderBasicUnitDailyEntity;
import com.yelink.dfs.service.attendance.AttendanceRecordService;
import com.yelink.dfs.service.capacity.CapacityService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.order.WorkOrderBasicUnitDayCountService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitInputRecordService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfs.service.order.WorkOrderPlanService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrderBasicUnitDailyService;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.NullableDouble;
import com.yelink.metrics.api.time.DailyVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 生产工单-生产基本单元 每日
 * <p>since V3.19</p>
 * @author idea
 */
@Service("workOrderBasicUnitDaily")
@Slf4j
@Deprecated
public class WorkOrderBasicUnitDailyImpl extends AbstractMethodServiceImpl {

    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private WorkOrderBasicUnitRelationService workOrderBasicUnitRelationService;
    @Resource
    private WorkOrderBasicUnitDayCountService workOrderBasicUnitDayCountService;
    @Resource
    private MetricsWorkOrderBasicUnitDailyService metricsWorkOrderBasicUnitDailyService;
    @Resource
    private WorkOrderPlanService workOrderPlanService;
    @Resource
    private AttendanceRecordService attendanceRecordService;
    @Resource
    private WorkOrderBasicUnitInputRecordService workOrderBasicUnitInputRecordService;
    @Resource
    private CapacityService capacityService;

    @Override
    public void deal(TargetModelEntity entity) {
        DailyVO daily = getDailyVO();
        List<WorkOrderEntity> workOrders = workOrderService.lambdaQuery()
                .in(WorkOrderEntity::getState, WorkOrderStateEnum.INVESTMENT.getCode(), WorkOrderStateEnum.RELEASED.getCode(), WorkOrderStateEnum.HANG_UP.getCode())
                .or(wrapper -> wrapper
                        .eq(WorkOrderEntity::getState, WorkOrderStateEnum.FINISHED.getCode())
                        .ge(WorkOrderEntity::getStateChangeTime, daily.getStartTime())
                        .lt(WorkOrderEntity::getStateChangeTime, daily.getEndTime())
                )
                .list();
        if(CollUtil.isEmpty(workOrders)) {
            return;
        }
        workOrderService.showWorkOrdersExtraName(workOrders, ShowExtraNameDTO.builder().material(true).build());
        List<String> workOrderNumbers = workOrders.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
        // 基本单元关系图
        Map<String, List<WorkOrderBasicUnitRelationEntity>> relationGroup = workOrderBasicUnitRelationService.groupByWorkOrderNumbers(workOrderNumbers);
        // 每日数据
        List<WorkOrderBasicUnitDayCountEntity> dayCounts = workOrderBasicUnitDayCountService.lambdaQuery()
                .in(WorkOrderBasicUnitDayCountEntity::getWorkOrderNumber, workOrderNumbers)
                .eq(WorkOrderBasicUnitDayCountEntity::getRecordDate, daily.getRecordTime())
                .list();
        Map<String, WorkOrderBasicUnitDayCountEntity> uniCodeDayCountMap = dayCounts.stream().collect(Collectors.toMap(WorkOrderBasicUnitDayCountEntity::getUniCode, Function.identity()));
        // 计划
        List<WorkOrderPlanEntity> plans = workOrderPlanService.lambdaQuery()
                .in(WorkOrderPlanEntity::getWorkOrderNumber, workOrderNumbers)
                .eq(WorkOrderPlanEntity::getTime, daily.getRecordTime())
                .list();
        Map<String, WorkOrderPlanEntity> uniCodePlanMap = plans.stream().collect(Collectors.toMap(WorkOrderPlanEntity::buildUniCode, Function.identity()));
        // 人员工时统计
        Page<AttendanceRecordVO> page = attendanceRecordService.recordList(
                AttendanceRecordDTO.builder()
                        .workOrderNumbers(workOrderNumbers)
                        .recordDate(daily.getRecordTime())
                        .simple(true)
                        .smartCal(true)
                        .build()
        );
        Map<String, List<AttendanceRecordVO>> attendanceRecordsMap = page.getRecords().stream().collect(Collectors.groupingBy(AttendanceRecordVO::getWorkOrderNumber));
        // 资源投入工时
        List<WorkOrderBasicUnitInputRecordEntity> basicUnitInputRecords = workOrderBasicUnitInputRecordService.lambdaQuery()
                .in(WorkOrderBasicUnitInputRecordEntity::getWorkOrderNumber, workOrderNumbers)
                // 投产开始时间 < 今天最晚时刻
                .lt(WorkOrderBasicUnitInputRecordEntity::getStartTime, daily.getEndTime())
                .and(o -> o
                        // 投产结束时间 > 今天最早时刻 || 投产结束时间为空
                        .gt(WorkOrderBasicUnitInputRecordEntity::getEndTime, daily.getStartTime())
                        .or()
                        .isNull(WorkOrderBasicUnitInputRecordEntity::getEndTime)
                )
                .list();
        Map<String, Double> resourceInputMap = basicUnitInputRecords.stream().collect(
                Collectors.groupingBy(WorkOrderBasicUnitInputRecordEntity::buildBasicCode, Collectors.summingDouble(e -> e.getDurationH(daily.getStartTime(), daily.getEndTime()))));
        // 产能
        Map<String, CapacityVO> workOrderCapacityMap = capacityService.getWorkOrderListCapacity(workOrders);

        List<MetricsWorkOrderBasicUnitDailyEntity> results = new ArrayList<>();
        // 构建数据
        for (WorkOrderEntity workOrder : workOrders) {
            String workOrderNumber = workOrder.getWorkOrderNumber();
            List<WorkOrderBasicUnitRelationEntity> relations = relationGroup.get(workOrderNumber);
            if(relations == null) {
                continue;
            }
            for (WorkOrderBasicUnitRelationEntity relation : relations) {
                String basicCode = relation.getUniCode();
                String uniCode = basicCode + Constant.UNDERLINE + DateUtil.dateStr(daily.getRecordTime());
                // 获取每日
                WorkOrderBasicUnitDayCountEntity dayCount = uniCodeDayCountMap.get(uniCode);
                WorkOrderPlanEntity plan = uniCodePlanMap.get(uniCode);
                // 指标 数量
                double planQuantity = Optional.ofNullable(plan).map(WorkOrderPlanEntity::getPlanQuantity).orElse(0d);
                double produceQuantity = Optional.ofNullable(dayCount).map(WorkOrderBasicUnitDayCountEntity::getCount).orElse(0d);
                double unqualifiedQuantity = Optional.ofNullable(dayCount).map(WorkOrderBasicUnitDayCountEntity::getUnqualified).orElse(0d);
                // 指标 工时
                // 人员工时： 德彰说只有产线的才会有打卡，产线只有一个基本单元，故产品要求这样统计
                List<AttendanceRecordVO> attendanceRecords = attendanceRecordsMap.getOrDefault(workOrderNumber, Collections.emptyList());
                double humanWorkingHour = attendanceRecords.stream().map(AttendanceRecordVO::getDurationH).filter(Objects::nonNull)
                        .reduce(BigDecimal::add).map(e -> Double.valueOf(e.toString())).orElse(0d);
                double resourceWorkingHour = resourceInputMap.getOrDefault(basicCode, 0d);
                double actualWorkingHour = humanWorkingHour + resourceWorkingHour;
                // 产能 -> 理论工时
                CapacityVO capacityVO = workOrderCapacityMap.get(workOrder.getWorkOrderNumber());
                Double theoryWorkingHour;
                if(capacityVO == null) {
                    theoryWorkingHour = null;
                    log.warn("工单号: {} 下未找到产能数据", workOrderNumber);
                }else {
                    // 理论产出工时 = 工单产出数 / 标准产能
                    theoryWorkingHour = NullableDouble.of(produceQuantity).div(capacityVO.getCapacity()).cal();
                }
                // 生产效率 = 理论产出工时 / 实际投入工时    (产出/投入 = 效率)
                Double productEfficiencyRate = NullableDouble.of(theoryWorkingHour).div(actualWorkingHour).cal();

                MetricsWorkOrderBasicUnitDailyEntity result = MetricsWorkOrderBasicUnitDailyEntity.builder()
                        .workOrderNumber(workOrderNumber)
                        .recordTime(daily.getRecordTime())
                        .time(daily.getNow())
                        .productionBasicUnitType(relation.getWorkCenterType())
                        .productionBasicUnitId(relation.getProductionBasicUnitId())
                        .productionBasicUnitName(relation.getProductionBasicUnitName())
                        .materialCode(workOrder.getMaterialCode())
                        .materialName(workOrder.getMaterialName())
                        .planQuantity(planQuantity)
                        .produceQuantity(produceQuantity)
                        .unqualifiedQuantity(unqualifiedQuantity)
                        .humanWorkingHour(humanWorkingHour)
                        .resourceWorkingHour(resourceWorkingHour)
                        .actualWorkingHour(actualWorkingHour)
                        .theoryWorkingHour(theoryWorkingHour)
                        .qualifiedRate(NullableDouble.of(produceQuantity).div(produceQuantity + unqualifiedQuantity).scale(2).cal())
                        .productEfficiencyRate(productEfficiencyRate)
                        .build();
                results.add(result);
            }
        }
        // 最终处理数据
        if(CollUtil.isNotEmpty(results)) {
            metricsWorkOrderBasicUnitDailyService.saveOrUpdateBatchByUnique(results);
            targetAlarmService.triggerAlarmInner(entity, results);
        }
    }
}
