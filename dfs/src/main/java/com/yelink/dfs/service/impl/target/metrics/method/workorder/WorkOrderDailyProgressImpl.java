package com.yelink.dfs.service.impl.target.metrics.method.workorder;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.HashBasedTable;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.code.MaintainTypeEnum;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.entity.attendance.AttendanceEntity;
import com.yelink.dfs.entity.attendance.dto.AttendanceRecordDTO;
import com.yelink.dfs.entity.attendance.vo.AttendanceRecordVO;
import com.yelink.dfs.entity.capacity.vo.CapacityVO;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.model.AreaEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderDayCountEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitInputRecordEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitRelationEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderPlanEntity;
import com.yelink.dfs.entity.order.WorkOrderProcedureRelationEntity;
import com.yelink.dfs.entity.order.dto.ShowExtraNameDTO;
import com.yelink.dfs.entity.reporter.dto.CodeReportAccessDTO;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderDailyEntity;
import com.yelink.dfs.event.WorkOrderDayCountDeleteEvent;
import com.yelink.dfs.event.WorkOrderDayCountUpdateEvent;
import com.yelink.dfs.event.listener.WorkOrderDayCountListener;
import com.yelink.dfs.metrics.entity.dto.BasicUnitDTO;
import com.yelink.dfs.metrics.service.CommonMetricsService;
import com.yelink.dfs.service.alarm.AlarmService;
import com.yelink.dfs.service.attendance.AttendanceRecordService;
import com.yelink.dfs.service.attendance.AttendanceService;
import com.yelink.dfs.service.capacity.CapacityService;
import com.yelink.dfs.service.code.CodeReportService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.maintain.MaintainRecordService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.order.RecordWorkOrderDayCountService;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitInputRecordService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfs.service.order.WorkOrderPlanService;
import com.yelink.dfs.service.order.WorkOrderProcedureRelationService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrderDailyService;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.NullableDouble;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 生产日汇总-按工单(计划+投产+实际生产)
 *
 * @author idea
 */
@Service("systemCollectWorkOrderDailyProgress")
@Slf4j
public class WorkOrderDailyProgressImpl extends AbstractMethodServiceImpl implements WorkOrderDayCountListener {

    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private WorkOrderPlanService workOrderPlanService;
    @Resource
    private RecordWorkOrderDayCountService recordWorkOrderDayCountService;
    @Resource
    private MetricsWorkOrderDailyService metricsWorkOrderDailyService;
    @Resource
    private AttendanceRecordService attendanceRecordService;
    @Resource
    private CapacityService capacityService;
    @Resource
    private AttendanceService attendanceService;
    @Resource
    private DictService dictService;
    @Resource
    private MaintainRecordService maintainRecordService;
    @Resource
    private RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService;
    @Resource
    private CodeReportService codeReportService;
    @Resource
    private WorkOrderBasicUnitInputRecordService workOrderBasicUnitInputRecordService;
    @Resource
    private WorkOrderBasicUnitRelationService workOrderBasicUnitRelationService;
    @Resource
    private GridService gridService;
    @Resource
    private CommonMetricsService commonMetricsService;
    @Resource
    private AlarmService alarmService;
    @Resource
    private WorkCenterService workCenterService;
    @Resource
    private WorkOrderProcedureRelationService workOrderProcedureRelationService;


    @Override
    public void deal(TargetModelEntity entity) {
        Date now = new Date();
        // 记录日期
        Date recordDate = dictService.getRecordDate(now);
        // 先查工单
        List<MetricsWorkOrderDailyEntity> results = dealData(recordDate);
        targetAlarmService.triggerAlarmInner(entity, results);
    }

    private List<MetricsWorkOrderDailyEntity> dealData(Date recordDate) {
        Date startTime = dictService.getBeginTimeByReportDate(recordDate);
        Date endTime = DateUtil.addDate(startTime, 1);

        // v3.23 计划 + 投产 + 实际生产
        // 今日计划
        List<WorkOrderPlanEntity> workOrderPlans = workOrderPlanService.lambdaQuery()
                .eq(WorkOrderPlanEntity::getTime, recordDate)
                .list();
        // 资源投入工时
        List<WorkOrderBasicUnitInputRecordEntity> basicUnitInputRecords = workOrderBasicUnitInputRecordService.lambdaQuery()
                // 投产开始时间 < 最晚时刻
                .lt(WorkOrderBasicUnitInputRecordEntity::getStartTime, endTime)
                .and(o -> o
                        // 投产结束时间 > 最早时刻 || 投产结束时间为空
                        .gt(WorkOrderBasicUnitInputRecordEntity::getEndTime, startTime)
                        .or()
                        .isNull(WorkOrderBasicUnitInputRecordEntity::getEndTime)
                )
                .list();
        // 查工单的每日统计
        List<RecordWorkOrderDayCountEntity> dayCounts = recordWorkOrderDayCountService.list(Wrappers.lambdaQuery(RecordWorkOrderDayCountEntity.class)
                .eq(RecordWorkOrderDayCountEntity::getTime, recordDate)
        );

        // 根据 计划 + 投产 + 实际生产 --> 工单号集合
        List<String> workOrderNumbers = Stream.of(
                workOrderPlans.stream().map(WorkOrderPlanEntity::getWorkOrderNumber),
                basicUnitInputRecords.stream().map(WorkOrderBasicUnitInputRecordEntity::getWorkOrderNumber),
                dayCounts.stream().map(RecordWorkOrderDayCountEntity::getWorkOrderNumber)
        ).flatMap(Function.identity()).distinct().filter(Objects::nonNull).collect(Collectors.toList());
        if (CollUtil.isEmpty(workOrderNumbers)) {
            log.info("[生产日汇总-按工单]: 当前没有满足统计条件的工单");
            return Collections.emptyList();
        }
        List<WorkOrderEntity> workOrders = workOrderService.lambdaQuery()
                .in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers)
                .ne(WorkOrderEntity::getState, WorkOrderStateEnum.CREATED.getCode())
                .list();
        // 构建分组
        Map<String, WorkOrderPlanEntity> workOrderPlanMap = workOrderPlans.stream().collect(Collectors.toMap(WorkOrderPlanEntity::getWorkOrderNumber, Function.identity(), (v1, v2) -> v2));
        Map<String, Double> resourceInputMap = basicUnitInputRecords.stream().collect(
                Collectors.groupingBy(WorkOrderBasicUnitInputRecordEntity::getWorkOrderNumber, Collectors.summingDouble(e -> e.getDurationH(startTime, endTime)))
        );
        Map<String, RecordWorkOrderDayCountEntity> dayCountMap = dayCounts.stream().collect(Collectors.toMap(RecordWorkOrderDayCountEntity::getWorkOrderNumber, Function.identity(), (v1, v2) -> v2));

        // 当日维修的
        List<MaintainRecordEntity> maintainRecords = maintainRecordService.lambdaQuery()
                .in(MaintainRecordEntity::getWorkOrder, workOrderNumbers)
                .lt(MaintainRecordEntity::getCreateTime, endTime)
                .ge(MaintainRecordEntity::getCreateTime, startTime)
                .list();
        Map<String, List<MaintainRecordEntity>> maintainRecordsMap = maintainRecords.stream().collect(Collectors.groupingBy(MaintainRecordEntity::getWorkOrder));
        // 质检记录
//        Map<String, List<RecordWorkOrderUnqualifiedEntity>> defectsMap = getDefectsMap(recordDate, workOrderNumbers);
        // 当日考勤的
        List<AttendanceEntity> attendances = attendanceService.lambdaQuery()
                .in(AttendanceEntity::getWorkOrderNumber, workOrderNumbers)
                .eq(AttendanceEntity::getRecordDate, recordDate)
                .list();
        Map<String, List<AttendanceEntity>> attendancesMap = attendances.stream().collect(Collectors.groupingBy(AttendanceEntity::getWorkOrderNumber));
        // 首次不良
        Map<String, List<RecordWorkOrderUnqualifiedEntity>> unqualifiedRecordsMap = recordWorkOrderUnqualifiedService.workOrderUnqualifiedRecordsMap(workOrderNumbers, null, null);

        // 人员工时统计
        Page<AttendanceRecordVO> page = attendanceRecordService.recordList(
                AttendanceRecordDTO.builder()
                        .workOrderNumbers(workOrderNumbers)
                        .recordDate(recordDate)
                        .simple(true)
                        .smartCal(true)
                        .build()
        );
        Map<String, List<AttendanceRecordVO>> attendanceRecordsMap = page.getRecords().stream().collect(Collectors.groupingBy(AttendanceRecordVO::getWorkOrderNumber));


        // 产能
        Map<String, CapacityVO> workOrderCapacityMap = capacityService.getWorkOrderListCapacity(workOrders);
        // 扫码相关
        Map<String, Integer> totalDirectAccessMap = codeReportService.accessQuantityMap(CodeReportAccessDTO.builder()
                .isFirstUnqualified(false)
                .relationNumbers(workOrderNumbers)
                .build()
        );
        Map<String, Integer> directAccessMap = codeReportService.accessQuantityMap(CodeReportAccessDTO.builder()
                .isFirstUnqualified(false)
                .relationNumbers(workOrderNumbers)
                .reportTimeDown(startTime)
                .reportTimeUp(endTime)
                .build()
        );
        Map<String, Integer> accessMap = codeReportService.accessQuantityMap(CodeReportAccessDTO.builder()
                .relationNumbers(workOrderNumbers)
                .reportTimeDown(startTime)
                .reportTimeUp(endTime)
                .build()
        );
        // 生产基本单元
        Map<String, List<WorkOrderBasicUnitRelationEntity>> basicUnitMap = workOrderBasicUnitRelationService.groupByWorkOrderNumbers(workOrderNumbers);
        // 车间
        List<Integer> lineIds = workOrders.stream().map(WorkOrderEntity::getLineId).distinct().filter(Objects::nonNull).collect(Collectors.toList());
        Map<Integer, GridEntity> lindIdGridMap = gridService.getLindIdGridMap(lineIds);
        // 厂区
        List<Integer> workCenterIds = workOrders.stream().map(WorkOrderEntity::getWorkCenterId).distinct().filter(Objects::nonNull).collect(Collectors.toList());
        Map<Integer, AreaEntity> areaWorkCenterIdMap = workCenterService.areaWorkCenterIdMap(workCenterIds);
        // 告警
        List<AlarmEntity> alarms = alarmService.lambdaQuery()
                .in(AlarmEntity::getWorkOrderNumber, workOrderNumbers)
                .between(AlarmEntity::getAlarmTime, startTime, endTime)
                .list();
        Map<String, List<AlarmEntity>> workOrderAlarmGroup = alarms.stream().collect(Collectors.groupingBy(AlarmEntity::getWorkOrderNumber));
        // 工艺
        workOrderService.showWorkOrdersExtraName(workOrders, ShowExtraNameDTO.builder().craft(true).build());
        // 生产基本单元：模型名称 Map
        HashBasedTable<String, Integer, String> modelType = commonMetricsService.getModelType(
                basicUnitMap.values().stream().flatMap(Collection::stream).map(e -> BasicUnitDTO.builder().workCenterType(e.getWorkCenterType()).productionBasicUnitId(e.getProductionBasicUnitId()).build()).collect(Collectors.toList())
        );
        //组装<工单,工序>map
        Set<String> workOrderNumberSet = workOrders.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toSet());
        Map<String, String> workOrderProcedureMap = workOrderProcedureRelationService.lambdaQuery()
                .select(WorkOrderProcedureRelationEntity::getWorkOrderNumber, WorkOrderProcedureRelationEntity::getProcedureName)
                .in(WorkOrderProcedureRelationEntity::getWorkOrderNumber, workOrderNumberSet).list().stream()
                // 按workOrderNumber分组
                .collect(Collectors.groupingBy(
                        WorkOrderProcedureRelationEntity::getWorkOrderNumber,
                        // 对每个分组，提取procedureName并使用逗号拼接
                        Collectors.mapping(
                                WorkOrderProcedureRelationEntity::getProcedureName,
                                Collectors.joining(",")
                        )
                ));

        // ### 统计数据
        List<MetricsWorkOrderDailyEntity> results = workOrders.stream().map(workOrder -> {
            try {
                String workOrderNumber = workOrder.getWorkOrderNumber();
                String materialCode = workOrder.getMaterialCode();
                RecordWorkOrderDayCountEntity dayCount = dayCountMap.get(workOrderNumber);
                String workCenterType = workOrder.getWorkCenterType();
                // 产出数
                double produceQuantity = Optional.ofNullable(dayCount).map(RecordWorkOrderDayCountEntity::getCount).orElse(0d);
                // 不合格数
                double unqualifiedQuantity = Optional.ofNullable(dayCount).map(RecordWorkOrderDayCountEntity::getUnqualified).orElse(0d);
                WorkOrderPlanEntity plan = workOrderPlanMap.get(workOrderNumber);
                double planQuantity = Optional.ofNullable(plan).map(WorkOrderPlanEntity::getPlanQuantity).orElse(0d);
                // 在岗人数
                double attendanceNum = attendanceService.getAttendanceNum(attendancesMap.get(workOrderNumber), recordDate);


                // 直通数 = 流水码标记为产出的 - (维修记录在此批流水码中且去重)
                double directAccessQuantity = directAccessMap.getOrDefault(workOrderNumber, 0);
                double accessQuantity = accessMap.getOrDefault(workOrderNumber, 0);
                // 维修数： 单品计数
                List<MaintainRecordEntity> oneMaintainRecords = maintainRecordsMap.getOrDefault(workOrderNumber, Collections.emptyList());
                double repairQuantity = oneMaintainRecords.size();
                // 维修合格数
                double repairQualifiedQuantity = oneMaintainRecords.stream()
                        .filter(e -> MaintainTypeEnum.FINISHED.getCode().equals(e.getMaintainResultType()))
                        .map(MaintainRecordEntity::getBarCode)
                        .distinct()
                        .count();
                // 维修报废数
                double repairScrapQuantity = oneMaintainRecords.stream()
                        .filter(e -> MaintainTypeEnum.SCRAP.getCode().equals(e.getMaintainResultType()))
                        .map(MaintainRecordEntity::getBarCode)
                        .distinct()
                        .count();
                // 产能 -> 理论工时
                CapacityVO capacityVO = workOrderCapacityMap.get(workOrder.getWorkOrderNumber());
                Double capacity = null, theoryHour = null, planTheoryHour = null, theoryWorkingHour = null;
                Double capacityPer = null, theoryHourPer = null, planTheoryHourPer = null, theoryWorkingHourPer = null;
                if (capacityVO == null) {
                    log.warn("工单号: {} 下未找到产能数据", workOrderNumber);
                } else {
                    // 理论工时 = 1 / 标准产能
                    capacity = capacityVO.getCapacity();
                    capacityPer = NullableDouble.of(capacity).div(capacityVO.getTheoryStaffNum()).cal();
                    theoryHour = NullableDouble.of(1).div(capacity).cal();
                    theoryHourPer = NullableDouble.of(1).div(capacityPer).cal();
                    planTheoryHour = NullableDouble.of(planQuantity).div(capacity).cal();
                    planTheoryHourPer = NullableDouble.of(planQuantity).div(capacityPer).cal();
                    theoryWorkingHour = NullableDouble.of(produceQuantity).div(capacity).cal();
                    theoryWorkingHourPer = NullableDouble.of(produceQuantity).div(capacityPer).cal();
                }
                // 工时
                List<AttendanceRecordVO> attendanceRecords = attendanceRecordsMap.getOrDefault(workOrderNumber, Collections.emptyList());
                double humanWorkingHour = attendanceRecords.stream().map(AttendanceRecordVO::getDurationH).filter(Objects::nonNull)
                        .reduce(BigDecimal::add).map(e -> Double.valueOf(e.toString())).orElse(0d);
                double resourceWorkingHour = resourceInputMap.getOrDefault(workOrderNumber, 0d);
//                double actualWorkingHour = humanWorkingHour + resourceWorkingHour;
                // 按生产基本单元分
                Double deviceWorkingHour = null, lineWorkingHour = null, teamWorkingHour = null;
                if (WorkCenterTypeEnum.DEVICE.getCode().equals(workCenterType)) {
                    deviceWorkingHour = resourceWorkingHour;
                } else if (WorkCenterTypeEnum.LINE.getCode().equals(workCenterType)) {
                    lineWorkingHour = resourceWorkingHour;
                } else if (WorkCenterTypeEnum.TEAM.getCode().equals(workCenterType)) {
                    teamWorkingHour = resourceWorkingHour;
                }

                // 生产效率 = 理论产出工时 / 实际投入工时    (产出/投入 = 效率)
//                Double productEfficiencyRate = NullableDouble.of(theoryWorkingHour).div(actualWorkingHour).cal();
                // 不良品记录数(去重) / 不良项记录数(不去重)
                List<RecordWorkOrderUnqualifiedEntity> totalUnqualifiedReports = unqualifiedRecordsMap.getOrDefault(workOrderNumber, Collections.emptyList());
                List<RecordWorkOrderUnqualifiedEntity> unqualifiedReports = totalUnqualifiedReports.stream()
                        .filter(e -> e.getCreateDate().before(endTime) && e.getCreateDate().after(startTime)).collect(Collectors.toList());
//                double unqualifiedRecordQuantity = unqualifiedReports.stream().map(RecordWorkOrderUnqualifiedEntity::getSequenceId).distinct().count();
                // 生产基本单元
                List<WorkOrderBasicUnitRelationEntity> basicUnitRelations = basicUnitMap.getOrDefault(workOrderNumber, Collections.emptyList()).stream()
                        .filter(e -> Objects.equals(workCenterType, e.getWorkCenterType()))
                        .collect(Collectors.toList());
                // 车间
                GridEntity grid = lindIdGridMap.get(workOrder.getLineId());
                AreaEntity area = areaWorkCenterIdMap.get(workOrder.getWorkCenterId());
                // 告警相关
                int alarmCount = workOrderAlarmGroup.getOrDefault(workOrderNumber, Collections.emptyList()).size();
                double alarmDealDurationH = workOrderAlarmGroup.getOrDefault(workOrderNumber, Collections.emptyList()).stream().map(AlarmEntity::getDealDurationH).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
                double alarmRecoverDurationH = workOrderAlarmGroup.getOrDefault(workOrderNumber, Collections.emptyList()).stream().map(AlarmEntity::getResponseDurationH).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);

                MetricsWorkOrderDailyEntity result = MetricsWorkOrderDailyEntity.builder()
                        .recordDate(recordDate)
                        .workOrderNumber(workOrderNumber)
                        .materialCode(materialCode)
                        .planQuantity(planQuantity)
                        .produceQuantity(produceQuantity)
                        .unqualifiedQuantity(unqualifiedQuantity)
                        .directAccessQuantity(directAccessQuantity)
                        .flowCodeReportQuantity(accessQuantity)
//                    .inspectionQuantity()
//                    .inboundQuantity()
                        .workingPeopleQuantity(attendanceNum)
                        .humanWorkingHour(humanWorkingHour)
//                        .actualWorkingHour(actualWorkingHour)
//                        .productEfficiencyRate(productEfficiencyRate)
                        // 绩效 = 生产效率 - 1
//                        .achievements(NullableDouble.of(productEfficiencyRate).sub(1d).cal())
                        .repairQuantity(repairQuantity)
                        .repairQualifiedQuantity(repairQualifiedQuantity)
                        // 当日合格率 = 工单产出数 / (工单产出数 + 工单不良数)
                        .qualifiedRate(NullableDouble.of(produceQuantity).div(produceQuantity + unqualifiedQuantity).cal())
                        // 返修率 = 返修数 / (工单产出数 + 返修数 - 返修良品数)
//                        .repairQuantityRate(NullableDouble.of(repairQuantity).div(produceQuantity + repairQuantity - repairQualifiedQuantity).cal())
//                        .unqualifiedRecordQuantity(unqualifiedRecordQuantity)
                        .unqualifiedRecordItemQuantity((double) unqualifiedReports.size())
                        // v3.21
                        .workCenterType(workCenterType)
                        .workCenterId(workOrder.getWorkCenterId())
                        .workCenterName(workOrder.getWorkCenterName())
                        .productionBasicUnitId(basicUnitRelations.stream().map(e -> e.getProductionBasicUnitId().toString()).collect(Collectors.joining(Constant.SEP)))
                        .productionBasicUnitName(basicUnitRelations.stream().map(WorkOrderBasicUnitRelationEntity::getProductionBasicUnitName).collect(Collectors.joining(Constant.SEP)))
                        // v3.22
                        .saleOrderNumber(workOrder.getSaleOrderNumber())
                        .productOrderNumber(workOrder.getProductOrderNumber())
                        .workOrderName(workOrder.getWorkOrderName())
                        .state(workOrder.getState())
                        .stateName(WorkOrderStateEnum.getNameByCode(workOrder.getState()))
                        .remark(workOrder.getRemark())
                        .aName(Optional.ofNullable(area).map(AreaEntity::getAname).orElse(null))
                        .businessUnitName(workOrder.getBusinessUnitName())
                        .productionBasicUnitModelType(basicUnitRelations.stream().map(e -> modelType.get(e.getWorkCenterType(), e.getProductionBasicUnitId())).filter(Objects::nonNull).collect(Collectors.joining(Constant.SEP)))
                        .gid(Optional.ofNullable(grid).map(GridEntity::getGid).orElse(null))
                        .gname(Optional.ofNullable(grid).map(GridEntity::getGname).orElse(null))
                        .craftCode(workOrder.getCraftCode())
                        .craftName(workOrder.getCraftName())
                        .craftProcedureName(workOrderProcedureMap.get(workOrderNumber))
                        .startDate(workOrder.getStartDate())
                        .endDate(workOrder.getEndDate())
                        .actualStartDate(workOrder.getActualStartDate())
                        .actualEndDate(workOrder.getActualEndDate())
                        .directAccessRate(NullableDouble.of(directAccessQuantity).div(accessQuantity).cal())
                        .planAchievementRate(NullableDouble.of(produceQuantity).div(planQuantity).cal())
                        .alarmCount(alarmCount)
                        .alarmDealDurationH(alarmDealDurationH)
                        .alarmRecoverDurationH(alarmRecoverDurationH)
                        // v3.25 - 基础
                        .totalPlanQuantity(workOrder.getPlanQuantity())
                        .totalFinishQuantity(workOrder.getFinishCount())
                        .totalAchievementRate(NullableDouble.of(workOrder.getFinishCount()).div(workOrder.getPlanQuantity()).cal())
                        .totalUnqualifiedQuantity(workOrder.getUnqualified())
                        .totalUnqualifiedRecordQuantity((double) totalUnqualifiedReports.size())
                        .totalDirectAccessQuantity((double) totalDirectAccessMap.getOrDefault(workOrderNumber, 0))
                        .totalQualifiedRate(NullableDouble.of(workOrder.getFinishCount()).div(
                                NullableDouble.of(workOrder.getFinishCount()).add(workOrder.getUnqualified()).cal()
                        ).cal())
                        .unqualifiedRate(NullableDouble.of(unqualifiedQuantity).div(produceQuantity + unqualifiedQuantity).cal())
                        .repairScrapQuantity(repairScrapQuantity)
                        // v3.25 - 工时产能相关
                        .capacity(capacity)
                        .capacityPer(capacityPer)
                        .theoryHour(theoryHour)
                        .theoryHourPer(theoryHourPer)
                        .planTheoryHour(planTheoryHour)
                        .planTheoryHourPer(planTheoryHourPer)
                        .theoryWorkingHour(theoryWorkingHour)
                        .theoryWorkingHourPer(theoryWorkingHourPer)
                        .deviceWorkingHour(deviceWorkingHour)
                        .lineWorkingHour(lineWorkingHour)
                        .teamWorkingHour(teamWorkingHour)
                        .humanEfficiencyRate(NullableDouble.of(theoryWorkingHour).div(humanWorkingHour).cal())
                        .deviceEfficiencyRate(NullableDouble.of(theoryWorkingHour).div(deviceWorkingHour).cal())
                        .lineEfficiencyRate(NullableDouble.of(theoryWorkingHour).div(lineWorkingHour).cal())
                        .teamEfficiencyRate(NullableDouble.of(theoryWorkingHour).div(teamWorkingHour).cal())
                        .build();
                result.setTime(new Date());
                return result;
            } catch (Exception e) {
                log.error("出现问题了！工单：{}, msg: {}", workOrder.getWorkOrderId(), e.toString());
                return null;
            }
        }).filter(Objects::nonNull).collect(Collectors.toList());

        if (CollUtil.isNotEmpty(results)) {
            commonMetricsService.setMaterialAttr(results);
            metricsWorkOrderDailyService.saveOrUpdateBatchByUnique(results, recordDate);
        }
        return results;
    }


    @Override
    public void dayCountUpdateListener(WorkOrderDayCountUpdateEvent event) {
//        listenerHandler(event.getChangeProp(Function.identity()), "更新");
    }

    @Override
    public void dayCountDeleteListener(WorkOrderDayCountDeleteEvent event) {
//        listenerHandler(event.getChangeProp(Function.identity()), "删除");
    }

//    private void listenerHandler(List<RecordWorkOrderDayCountEntity> dayCounts, String logInfo) {
//        if(noExists()) {
//            return;
//        }
//        log.info("[工单每日进度]: 监听到dayCount发生{}", logInfo);
//        Date nowRecordDate = dictService.getRecordDate(new Date());
//        // 过滤无用数据 + 不是今天的数据
//        dayCounts = dayCounts.stream().filter(e -> e.getTime() != null && e.getWorkOrderNumber() != null && !nowRecordDate.equals(e.getTime())).collect(Collectors.toList());
//        if(CollUtil.isEmpty(dayCounts)) {
//            return;
//        }
//        // 查工单号
//        List<WorkOrderEntity> allWorkOrders = workOrderService.lambdaQuery().in(WorkOrderEntity::getWorkOrderNumber,
//                dayCounts.stream().map(RecordWorkOrderDayCountEntity::getWorkOrderNumber).collect(Collectors.toSet())).list();
//        Map<String, WorkOrderEntity> workOrderNumberMap = allWorkOrders.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, Function.identity()));
//        // 按照记录日期分组
//        Map<Date, List<RecordWorkOrderDayCountEntity>> recordDateDayCountMap = dayCounts.stream().collect(Collectors.groupingBy(RecordWorkOrderDayCountEntity::getTime));
//        for(Map.Entry<Date, List<RecordWorkOrderDayCountEntity>> entry: recordDateDayCountMap.entrySet()) {
//            Date recordDate = entry.getKey();
//            // 当前记录时间下的所有工单
//            List<WorkOrderEntity> workOrders = entry.getValue().stream().map(e -> workOrderNumberMap.get(e.getWorkOrderNumber())).filter(Objects::nonNull).collect(Collectors.toList());
//            dealData(recordDate, workOrders);
//        }
//    }
}
