package com.yelink.dfs.service.impl.target.metrics.method.workorder;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.HashBasedTable;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.code.MaintainTypeEnum;
import com.yelink.dfs.constant.target.TargetLimitTypeEnum;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.entity.attendance.dto.AttendanceRecordDTO;
import com.yelink.dfs.entity.attendance.vo.AttendanceRecordVO;
import com.yelink.dfs.entity.capacity.vo.CapacityVO;
import com.yelink.dfs.entity.event.EventRecordEntity;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitInputRecordEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitRelationEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.ShowExtraNameDTO;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderEntity;
import com.yelink.dfs.metrics.entity.dto.BasicUnitDTO;
import com.yelink.dfs.metrics.service.CommonMetricsService;
import com.yelink.dfs.service.alarm.AlarmService;
import com.yelink.dfs.service.attendance.AttendanceRecordService;
import com.yelink.dfs.service.capacity.CapacityService;
import com.yelink.dfs.service.code.CodeReportService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.config.OrderTypeConfigService;
import com.yelink.dfs.service.event.EventRecordService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.impl.target.limit.WorkOrderTargetLimitHandler;
import com.yelink.dfs.service.maintain.MaintainRecordService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitInputRecordService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrderService;
import com.yelink.dfscommon.constant.CategoryTypeEnum;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.dto.common.config.BusinessTypeListVO;
import com.yelink.dfscommon.dto.common.config.OrderTypeSelectDTO;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.NullableDouble;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 生产工单统计
 * @author idea
 */
@Deprecated
@Service("systemCollectWorkOrderStatistics")
@Slf4j
public class WorkOrderStatisticsImpl extends AbstractMethodServiceImpl {

    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private MetricsWorkOrderService metricsWorkOrderService;
    @Resource
    private AttendanceRecordService attendanceRecordService;
    @Resource
    private DictService dictService;
    @Resource
    private CapacityService capacityService;
    @Resource
    private AlarmService alarmService;
    @Resource
    private EventRecordService eventRecordService;
    @Resource
    private MaintainRecordService maintainRecordService;
    @Resource
    private RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService;
    @Resource
    private WorkOrderBasicUnitInputRecordService workOrderBasicUnitInputRecordService;
    @Resource
    private CodeReportService codeReportService;
    @Resource
    private WorkOrderBasicUnitRelationService workOrderBasicUnitRelationService;
    @Resource
    private OrderTypeConfigService orderTypeConfigService;
    @Resource
    private CommonMetricsService commonMetricsService;
    @Resource
    private GridService gridService;

    @Override
    public void deal(TargetModelEntity entity) {
        // 时间
        Date now = new Date();
        Date startTime = dictService.getDayOutputBeginTime(now);
        Date endTime = DateUtil.addDate(startTime, 1);

        List<WorkOrderEntity> workOrders = workOrderService.lambdaQuery()
                .notIn(WorkOrderEntity::getState, WorkOrderStateEnum.CLOSED.getCode())
                .list();
        // 需要直接计算的
        List<WorkOrderEntity> priorityWorkOrders = new ArrayList<>();
        // 需要用限制器过滤的
        List<WorkOrderEntity> filterOrders = new ArrayList<>();
        for (WorkOrderEntity workOrder : workOrders) {
            WorkOrderStateEnum state = WorkOrderStateEnum.getByCode(workOrder.getState());
            Date changeTime = workOrder.getStateChangeTime();
            if(state == null) {
                continue;
            }
            if(WorkOrderStateEnum.INVESTMENT == state
                    || WorkOrderStateEnum.HANG_UP == state
                    || (WorkOrderStateEnum.FINISHED  == state && changeTime!= null && changeTime.after(startTime) && changeTime.before(endTime))
            ) {
                priorityWorkOrders.add(workOrder);
                continue;
            }
            filterOrders.add(workOrder);
        }
        // 合并
        priorityWorkOrders.addAll(
                access(entity, filterOrders, WorkOrderEntity::getWorkOrderNumber, WorkOrderTargetLimitHandler.class, TargetLimitTypeEnum.WORK_ORDER)
        );
        dealData(priorityWorkOrders, entity);
    }

    private void dealData(List<WorkOrderEntity> workOrders, TargetModelEntity entity) {
        Date now = new Date();
        if(CollectionUtils.isEmpty(workOrders)) {
            log.info("[工单累计统计]: 当前没有正在投产的工单");
            return;
        }
        workOrderService.showWorkOrdersExtraName(workOrders, ShowExtraNameDTO.builder().material(true).build());
        // 工单号列表
        List<String> workOrderNumbers = workOrders.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
        // 产能
        Map<String, CapacityVO> workOrderCapacityMap = capacityService.getWorkOrderListCapacity(workOrders);
        // 返修记录
        List<MaintainRecordEntity> maintainRecords = maintainRecordService.lambdaQuery()
                .in(MaintainRecordEntity::getWorkOrder, workOrderNumbers)
                .list();
        Map<String, List<MaintainRecordEntity>> maintainRecordsMap = maintainRecords.stream().collect(Collectors.groupingBy(MaintainRecordEntity::getWorkOrder));
        // 人员工时统计
        Page<AttendanceRecordVO> page = attendanceRecordService.recordList(
                AttendanceRecordDTO.builder()
                        .workOrderNumbers(workOrderNumbers)
                        .simple(true)
                        .smartCal(true)
                        .build()
        );
        Map<String, List<AttendanceRecordVO>> attendanceRecordsMap = page.getRecords().stream().collect(Collectors.groupingBy(AttendanceRecordVO::getWorkOrderNumber));
        // 资源投入工时
        List<WorkOrderBasicUnitInputRecordEntity> basicUnitInputRecords = workOrderBasicUnitInputRecordService.lambdaQuery().in(WorkOrderBasicUnitInputRecordEntity::getWorkOrderNumber, workOrderNumbers).list();
        Map<String, Double> resourceInputMap = basicUnitInputRecords.stream().collect(Collectors.groupingBy(WorkOrderBasicUnitInputRecordEntity::getWorkOrderNumber, Collectors.summingDouble(WorkOrderBasicUnitInputRecordEntity::getDurationH)));

        // 异常工时 + 停线时长计算
        List<AlarmEntity> alarms = alarmService.lambdaQuery().in(AlarmEntity::getWorkOrderNumber, workOrderNumbers).isNotNull(AlarmEntity::getInfluenceWorkHour).list();
        List<EventRecordEntity> events = eventRecordService.lambdaQuery().in(EventRecordEntity::getWorkOrderNumber, workOrderNumbers).isNotNull(EventRecordEntity::getInfluenceWorkHour).list();
        Map<String, List<AlarmEntity>> alarmWorkOrderMap = alarms.stream().collect(Collectors.groupingBy(AlarmEntity::getWorkOrderNumber));
        Map<String, List<EventRecordEntity>> eventWorkOrderMap = events.stream().collect(Collectors.groupingBy(EventRecordEntity::getWorkOrderNumber));
        // 首次不良
        Map<String, List<RecordWorkOrderUnqualifiedEntity>> unqualifiedRecordsMap = recordWorkOrderUnqualifiedService.workOrderUnqualifiedRecordsMap(workOrderNumbers, null, null);
        // 单件理论工时: 这里会把工序的信息也查出来
        workOrderService.setSimpleWorkOrderTheoryHour(workOrders);
        // 今日产出的流水码
        Map<String, Integer> accessQuantityMap = codeReportService.accessQuantityMap(workOrderNumbers);
        // 生产基本单元
        Map<String, List<WorkOrderBasicUnitRelationEntity>> basicUnitGroup = workOrderBasicUnitRelationService.groupByWorkOrderNumbers(workOrderNumbers);
        List<BusinessTypeListVO> vos = orderTypeConfigService.getOrderTypeListByOrderCategory(OrderTypeSelectDTO.builder().categoryCode(CategoryTypeEnum.WORK_ORDER.getTypeCode()).build());
        Map<String, String> orderTypeMap = vos.stream().flatMap(v -> v.getOrderTypeListVOList().stream()).collect(Collectors.toMap(BusinessTypeListVO.OrderTypeListVO::getOrderType, BusinessTypeListVO.OrderTypeListVO::getOrderTypeName));
        HashBasedTable<String, Integer, String> modelType = commonMetricsService.getModelType(
                basicUnitGroup.values().stream().flatMap(Collection::stream).map(e -> BasicUnitDTO.builder().workCenterType(e.getWorkCenterType()).productionBasicUnitId(e.getProductionBasicUnitId()).build()).collect(Collectors.toList())
        );
        // 车间
        List<Integer> lineIds = workOrders.stream().map(WorkOrderEntity::getLineId).distinct().filter(Objects::nonNull).collect(Collectors.toList());
        Map<Integer, GridEntity> lindIdGridMap = gridService.getLindIdGridMap(lineIds);

        // 统计入库
        List<MetricsWorkOrderEntity> results = workOrders.stream().map(workOrder -> {
            try {
                String workOrderNumber = workOrder.getWorkOrderNumber();
                String materialCode = workOrder.getMaterialCode();
                String materialName = workOrder.getMaterialName();
                Double planQuantity = workOrder.getPlanQuantity();
                double produceQuantity = Optional.ofNullable(workOrder.getFinishCount()).orElse(0d);
                double unqualifiedQuantity = Optional.ofNullable(workOrder.getUnqualified()).orElse(0d);

                CapacityVO capacityVO = workOrderCapacityMap.get(workOrder.getWorkOrderNumber());
                Double theoryWorkingHour;
                if(capacityVO == null) {
                    log.warn("工单号: {} 下未找到产能数据", workOrderNumber);
                    theoryWorkingHour = null;
                }else {
                    // 理论产出工时 = 工单产出数 / 标准产能
                    theoryWorkingHour = NullableDouble.of(produceQuantity).div(capacityVO.getCapacity()).cal();
                }
                // 投入工时统计
                List<AttendanceRecordVO> attendanceRecords = attendanceRecordsMap.getOrDefault(workOrderNumber, new ArrayList<>());
                double humanWorkingHour = attendanceRecords.stream().map(AttendanceRecordVO::getDurationH).filter(Objects::nonNull)
                        .reduce(BigDecimal::add).map(e -> Double.valueOf(e.toString())).orElse(0d);
                double resourceWorkingHour = resourceInputMap.getOrDefault(workOrderNumber, 0d);
                double actualWorkingHour = humanWorkingHour + resourceWorkingHour;
                        // 生产效率 = 理论产出工时 / 实际投入工时    (产出/投入 = 效率)
                Double productEfficiencyRate = NullableDouble.of(theoryWorkingHour).div(actualWorkingHour).cal();

                // 返修数据统计
                List<MaintainRecordEntity> oneWorkOrderMaintainRecords = maintainRecordsMap.getOrDefault(workOrderNumber, new ArrayList<>());
                // 返修数: 单品去重计数
                double repairQuantity = oneWorkOrderMaintainRecords.stream().map(MaintainRecordEntity::getBarCode).distinct().count();
                // 维修合格数
                double repairQualifiedQuantity = oneWorkOrderMaintainRecords.stream()
                        .filter(e -> MaintainTypeEnum.FINISHED.getCode().equals(e.getMaintainResultType()))
                        .map(MaintainRecordEntity::getBarCode)
                        .distinct()
                        .count();
                // 异常工时 + 停线时长
                double exceptionAlarm = Optional.ofNullable(alarmWorkOrderMap.get(workOrderNumber)).orElse(Collections.emptyList()).stream()
                        .map(AlarmEntity::getInfluenceWorkHour).reduce(Double::sum).orElse(0d);
                double stopAlarm = Optional.ofNullable(alarmWorkOrderMap.get(workOrderNumber)).orElse(Collections.emptyList()).stream()
                        .filter(e -> Boolean.TRUE.equals(e.getIsStopLine()))
                        .map(AlarmEntity::getInfluenceWorkHour).reduce(Double::sum).orElse(0d);
                double exceptionEvent = Optional.ofNullable(eventWorkOrderMap.get(workOrderNumber)).orElse(Collections.emptyList()).stream()
                        .map(EventRecordEntity::getInfluenceWorkHour).reduce(Double::sum).orElse(0d);
                double stopEvent = Optional.ofNullable(eventWorkOrderMap.get(workOrderNumber)).orElse(Collections.emptyList()).stream()
                        .filter(e -> Boolean.TRUE.equals(e.getIsStopLine()))
                        .map(EventRecordEntity::getInfluenceWorkHour).reduce(Double::sum).orElse(0d);
                // 不良品记录数(去重) / 不良项记录数(不去重)
                List<RecordWorkOrderUnqualifiedEntity> unqualifiedRecords = unqualifiedRecordsMap.getOrDefault(workOrderNumber, Collections.emptyList());
                double unqualifiedRecordQuantity = unqualifiedRecords.stream().map(RecordWorkOrderUnqualifiedEntity::getSequenceId).distinct().count();
                //
                // 直通数 = 流水码标记为产出的 - (维修记录在此批流水码中且去重)
                double directAccessQuantity = (double) accessQuantityMap.getOrDefault(workOrderNumber, 0);
                // 生产基本单元
                List<WorkOrderBasicUnitRelationEntity> basicUnitRelations = basicUnitGroup.getOrDefault(workOrderNumber, Collections.emptyList()).stream()
                        .filter(e -> Objects.equals(workOrder.getWorkCenterType(), e.getWorkCenterType()))
                        .collect(Collectors.toList());
                // 车间
                GridEntity grid = lindIdGridMap.get(workOrder.getLineId());

                return MetricsWorkOrderEntity.builder()
                        .workOrderNumber(workOrderNumber)
                        .materialCode(materialCode)
                        .materialName(materialName)
                        .time(now)
                        .planQuantity(planQuantity)
                        .produceQuantity(produceQuantity)
                        .unqualifiedQuantity(unqualifiedQuantity)
                        .resourceWorkingHour(resourceWorkingHour)
                        .humanWorkingHour(humanWorkingHour)
                        // 实际产能 = 工单产出数 / 实际投入工时
                        .actualCapacity(NullableDouble.of(produceQuantity).div(actualWorkingHour).cal())
                        .actualWorkingHour(actualWorkingHour)
                        .theoryWorkingHour(theoryWorkingHour)
                        .singleTheoryHour(workOrder.getTheoryHour())
//                    .inspectionQuantity()
//                    .inboundQuantity()
                        .stopLineHour(stopAlarm + stopEvent)
                        // 达成率 = 工单产出数 / 工单计划数 * 100%
                        .finishRate(NullableDouble.of(produceQuantity).div(planQuantity).cal())
                        // 合格率 = 工单产出数 / (工单产出数 + 工单不良数)
                        .qualifiedRate(NullableDouble.of(produceQuantity).div(produceQuantity + unqualifiedQuantity).cal())
                        .productEfficiencyRate(productEfficiencyRate)
                        // 绩效 = 生产效率 - 1
                        .achievements(NullableDouble.of(productEfficiencyRate).sub(1d).cal())
                        .repairQuantity(repairQuantity)
                        .repairQualifiedQuantity(repairQualifiedQuantity)
                        // 返修率 = 返修数 / (工单产出数 + 返修数 - 返修良品数)
                        .repairQuantityRate(NullableDouble.of(repairQuantity).div(produceQuantity + repairQuantity - repairQualifiedQuantity).cal())
                        .unqualifiedRecordQuantity(unqualifiedRecordQuantity)
                        .unqualifiedRecordItemQuantity((double) unqualifiedRecords.size())
                        // v3.20
                        .capacity(Optional.ofNullable(capacityVO).map(CapacityVO::getCapacity).orElse(null))
                        .exceptionHour(exceptionAlarm + exceptionEvent)
                        .directAccessQuantity(directAccessQuantity)
                        // v3.21
                        .workCenterType(workOrder.getWorkCenterType())
                        .productionBasicUnitId(basicUnitRelations.stream().map(e -> e.getProductionBasicUnitId().toString()).collect(Collectors.joining(Constant.SEP)))
                        .productionBasicUnitName(basicUnitRelations.stream().map(WorkOrderBasicUnitRelationEntity::getProductionBasicUnitName).collect(Collectors.joining(Constant.SEP)))
                        // v3.22
                        .saleOrderNumber(workOrder.getSaleOrderNumber())
                        .productOrderNumber(workOrder.getProductOrderNumber())
                        .productionBasicUnitCode(basicUnitRelations.stream().map(WorkOrderBasicUnitRelationEntity::getProductionBasicUnitCode).collect(Collectors.joining(Constant.SEP)))
                        .workCenterId(workOrder.getWorkCenterId())
                        .workCenterName(workOrder.getWorkCenterName())
                        .businessUnitCode(workOrder.getBusinessUnitCode())
                        .businessUnitName(workOrder.getBusinessUnitName())
                        .orderType(workOrder.getOrderType())
                        .orderTypeName(orderTypeMap.get(workOrder.getOrderType()))
                        .productionBasicUnitModelType(basicUnitRelations.stream().map(e -> modelType.get(e.getWorkCenterType(), e.getProductionBasicUnitId())).filter(Objects::nonNull).collect(Collectors.joining(Constant.SEP)))
                        .gid(Optional.ofNullable(grid).map(GridEntity::getGid).orElse(null))
                        .gname(Optional.ofNullable(grid).map(GridEntity::getGname).orElse(null))
                        .state(workOrder.getState())
                        .stateName(WorkOrderStateEnum.getNameByCode(workOrder.getState()))
                        .startDate(workOrder.getStartDate())
                        .endDate(workOrder.getEndDate())
                        .actualStartDate(workOrder.getActualStartDate())
                        .actualEndDate(workOrder.getActualEndDate())
                        .build();
            }catch (Exception e) {
                log.error("出现问题了！工单：{}, msg: {}" ,workOrder.getWorkOrderId(), e.toString());
            }
            return null;
        }).filter(Objects::nonNull).collect(Collectors.toList());
        if(CollUtil.isNotEmpty(results)) {
            commonMetricsService.setMaterialAttr(results);
            metricsWorkOrderService.saveOrUpdateBatchByUnique(results);
            targetAlarmService.triggerAlarmInner(entity, results);
        }
    }

}
