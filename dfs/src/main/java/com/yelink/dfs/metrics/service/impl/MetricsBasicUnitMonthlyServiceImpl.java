package com.yelink.dfs.metrics.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.google.common.collect.HashBasedTable;
import com.yelink.dfs.constant.code.MaintainTypeEnum;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.model.AreaEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderResumeEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitDayCountEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitRelationEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderPlanEntity;
import com.yelink.dfs.entity.order.dto.WorkOrderResumeLastDTO;
import com.yelink.dfs.entity.reporter.dto.CodeReportAccessDTO;
import com.yelink.dfs.mapper.order.RecordWorkOrderResumeMapper;
import com.yelink.dfs.metrics.entity.MetricsBasicUnitMonthlyEntity;
import com.yelink.dfs.metrics.entity.dto.BasicUnitDTO;
import com.yelink.dfs.metrics.mapper.MetricsBasicUnitMonthlyMapper;
import com.yelink.dfs.metrics.service.CommonMetricsService;
import com.yelink.dfs.service.alarm.AlarmService;
import com.yelink.dfs.service.code.CodeReportService;
import com.yelink.dfs.service.maintain.MaintainRecordService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitDayCountService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfs.service.order.WorkOrderPlanService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.utils.NullableDouble;
import com.yelink.metrics.api.MetricsApi;
import com.yelink.metrics.api.time.BaseTime;
import com.yelink.metrics.core.domain.TargetModel;
import com.yelink.metrics.core.service.BaseMetricsService;
import com.yelink.metrics.core.service.BaseMetricsServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
 * @author idea
 */
@Slf4j
@Service
public class MetricsBasicUnitMonthlyServiceImpl extends BaseMetricsServiceImpl<MetricsBasicUnitMonthlyMapper, MetricsBasicUnitMonthlyEntity> implements BaseMetricsService<MetricsBasicUnitMonthlyEntity> {

    @Resource
    private MetricsApi metricsApi;
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private MaintainRecordService maintainRecordService;
    @Resource
    private CodeReportService codeReportService;
    @Resource
    private WorkOrderPlanService workOrderPlanService;
    @Resource
    private AlarmService alarmService;
    @Resource
    private WorkOrderBasicUnitRelationService workOrderBasicUnitRelationService;
    @Resource
    private WorkOrderBasicUnitDayCountService workOrderBasicUnitDayCountService;
    @Resource
    private GridService gridService;
    @Resource
    private CommonMetricsService commonMetricsService;
    @Resource
    private RecordWorkOrderResumeMapper recordWorkOrderResumeMapper;
    @Resource
    private RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService;
    @Resource
    private WorkCenterService workCenterService;


    @Override
    public List<MetricsBasicUnitMonthlyEntity> deal(TargetModel targetModel) {
        BaseTime monthly = metricsApi.getMonthly();
        // 新增/完成 的工单
        List<RecordWorkOrderResumeEntity> addWorkOrderRecords = recordWorkOrderResumeMapper.groupLastByCondition(WorkOrderResumeLastDTO.builder()
                .orderState(WorkOrderStateEnum.RELEASED.getCode())
                .startTimeUp(monthly.getEndTime())
                .startTimeDown(monthly.getStartTime())
                .build()
        );
        List<RecordWorkOrderResumeEntity> finishWorkOrderRecords = recordWorkOrderResumeMapper.groupLastByCondition(WorkOrderResumeLastDTO.builder()
                .orderState(WorkOrderStateEnum.FINISHED.getCode())
                .startTimeUp(monthly.getEndTime())
                .startTimeDown(monthly.getStartTime())
                .build()
        );
        Set<String> addWorkOrderNumbers = addWorkOrderRecords.stream().map(RecordWorkOrderResumeEntity::getWorkOrderNumber).collect(Collectors.toSet());
        Set<String> finishWorkOrderNumbers = finishWorkOrderRecords.stream().map(RecordWorkOrderResumeEntity::getWorkOrderNumber).collect(Collectors.toSet());
        List<String> additionWorkOrderNumbers = Stream.concat(addWorkOrderNumbers.stream(), finishWorkOrderNumbers.stream()).distinct().collect(Collectors.toList());

        List<WorkOrderEntity> allWorkOrders = workOrderService.lambdaQuery()
                .and(w -> w.in(WorkOrderEntity::getState,
                                WorkOrderStateEnum.INVESTMENT.getCode(),
                                WorkOrderStateEnum.HANG_UP.getCode()
                        ).or()
                        .in(CollUtil.isNotEmpty(additionWorkOrderNumbers), WorkOrderEntity::getWorkOrderNumber, additionWorkOrderNumbers)
                )
                // 防脏
                .isNotNull(WorkOrderEntity::getBusinessUnitCode)
                .isNotNull(WorkOrderEntity::getWorkCenterType)
                .list();
        List<String> allWorkOrderNumbers = allWorkOrders.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
        if(CollUtil.isEmpty(allWorkOrderNumbers)) {
            log.info("[生产每月汇总-按生产基本单元]本次没有工单");
            return Collections.emptyList();
        }
        // 查工单对应的生产基本单元
        List<WorkOrderBasicUnitRelationEntity> allBasicUnitRelations = workOrderBasicUnitRelationService.lambdaQuery()
                .in(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber, allWorkOrderNumbers)
                .list();
        if(CollUtil.isEmpty(allBasicUnitRelations)) {
            log.info("[生产每月汇总-按生产基本单元]工单集合没有对应的生产基本单元");
            return Collections.emptyList();
        }
        // 本月完成的工单
        List<WorkOrderEntity> finishWorkOrders = allWorkOrders.stream().filter(e -> finishWorkOrderNumbers.contains(e.getWorkOrderNumber())).collect(Collectors.toList());
        // 延误的
        Set<String> delayWorkOrderNumbers = finishWorkOrders.stream().filter(e -> e.getEndDate() != null && e.getEndDate().before(e.getActualEndDate())).map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toSet());

        // 工作中心id-名称
        Map<Integer, String> workCenterIdNameMap = allWorkOrders.stream().filter(e -> e.getWorkCenterId() != null && e.getWorkOrderName() != null)
                .collect(Collectors.toMap(WorkOrderEntity::getWorkCenterId, WorkOrderEntity::getWorkCenterName, (v1, v2) -> v1));
        // 生产基本单元：模型名称 Map
        HashBasedTable<String, Integer, String> modelType = commonMetricsService.getModelType(
                allBasicUnitRelations.stream().map(e -> BasicUnitDTO.builder().workCenterType(e.getWorkCenterType()).productionBasicUnitId(e.getProductionBasicUnitId()).build()).collect(Collectors.toList())
        );
        List<Integer> lineIds = allBasicUnitRelations.stream().filter(e -> WorkCenterTypeEnum.LINE.getCode().equals(e.getWorkCenterType()))
                .map(WorkOrderBasicUnitRelationEntity::getProductionBasicUnitId).distinct().collect(Collectors.toList());
        Map<Integer, GridEntity> lindIdGridMap = gridService.getLindIdGridMap(lineIds);
        Map<Integer, AreaEntity> areaWorkCenterIdMap = workCenterService.areaWorkCenterIdMap(workCenterIdNameMap.keySet());


        // 查报工每日统计
        List<WorkOrderBasicUnitDayCountEntity> allDayCounts = workOrderBasicUnitDayCountService.lambdaQuery()
                .ge(WorkOrderBasicUnitDayCountEntity::getRecordDate, monthly.getRecordTime())
                .lt(WorkOrderBasicUnitDayCountEntity::getRecordDate,  monthly.getEndRecordTime())
                .in(WorkOrderBasicUnitDayCountEntity::getWorkOrderNumber, allWorkOrderNumbers)
                .list();

        // 维修相关
        List<MaintainRecordEntity> allMaintainRecords = maintainRecordService.lambdaQuery()
                .in(MaintainRecordEntity::getWorkOrder, allWorkOrderNumbers)
                .between(MaintainRecordEntity::getCreateTime,  monthly.getStartTime(),  monthly.getEndTime())
                .list();
        Map<String, List<MaintainRecordEntity>> maintainRecordsMap = allMaintainRecords.stream().collect(Collectors.groupingBy(MaintainRecordEntity::getWorkOrder));

        // 扫码相关
        Map<String, Integer> directAccessMap = codeReportService.accessQuantityMap(CodeReportAccessDTO.builder()
                .isFirstUnqualified(false)
                .relationNumbers(allWorkOrderNumbers)
                .reportTimeDown(monthly.getStartTime())
                .reportTimeUp(monthly.getEndTime())
                .build()
        );
        Map<String, Integer> accessMap = codeReportService.accessQuantityMap(CodeReportAccessDTO.builder()
                .relationNumbers(allWorkOrderNumbers)
                .reportTimeDown(monthly.getStartTime())
                .reportTimeUp(monthly.getEndTime())
                .build()
        );
        // 今日计划
        List<WorkOrderPlanEntity> allWorkOrderPlans = workOrderPlanService.lambdaQuery()
                .ge(WorkOrderPlanEntity::getTime, monthly.getRecordTime())
                .lt(WorkOrderPlanEntity::getTime, monthly.getEndRecordTime())
                .in(WorkOrderPlanEntity::getWorkOrderNumber, allWorkOrderNumbers)
                .list();
        // 告警
        List<AlarmEntity> allAlarms = alarmService.lambdaQuery()
                .in(AlarmEntity::getWorkOrderNumber, allWorkOrderNumbers)
                .between(AlarmEntity::getAlarmTime, monthly.getStartTime(), monthly.getEndTime())
                .list();
        Map<String, List<AlarmEntity>> workOrderAlarmGroup = allAlarms.stream().collect(Collectors.groupingBy(AlarmEntity::getWorkOrderNumber));
        // 不良记录
        Map<String, List<RecordWorkOrderUnqualifiedEntity>> unqualifiedRecordsGroup = recordWorkOrderUnqualifiedService.workOrderUnqualifiedRecordsMap(allWorkOrderNumbers, monthly.getStartTime(), monthly.getEndTime());


        List<MetricsBasicUnitMonthlyEntity> results = new ArrayList<>();
        //  分组 --> 按业务单元
        Map<String, List<WorkOrderEntity>> businessUnitGroup = allWorkOrders.stream().collect(Collectors.groupingBy(WorkOrderEntity::getBusinessUnitName));
        for (Map.Entry<String, List<WorkOrderEntity>> businessEntry : businessUnitGroup.entrySet()) {
            String businessUnitName = businessEntry.getKey();
            List<WorkOrderEntity> businessUnitWorkOrders = businessEntry.getValue();
            // 分组 --> 按工作中心
            Map<String, List<WorkOrderEntity>> workCenterTypeGroup = businessUnitWorkOrders.stream().collect(Collectors.groupingBy(WorkOrderEntity::getWorkCenterType));
            for (Map.Entry<String, List<WorkOrderEntity>> workCenterTypeEntry : workCenterTypeGroup.entrySet()) {
                String workCenterType = workCenterTypeEntry.getKey();
                List<WorkOrderEntity> workCenterTypeWorkOrders = workCenterTypeEntry.getValue();
                // 工单集合
                Set<String> workCenterTypeWorkOrderNumbers = workCenterTypeWorkOrders.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toSet());
                // 分组 --> 按生产基本单元id
                Map<Integer, List<WorkOrderBasicUnitRelationEntity>> basicUnitGroup = allBasicUnitRelations.stream()
                        .filter(e -> workCenterTypeWorkOrderNumbers.contains(e.getWorkOrderNumber()) && workCenterType.equals(e.getWorkCenterType()))
                        .collect(Collectors.groupingBy(WorkOrderBasicUnitRelationEntity::getProductionBasicUnitId));
                for (Map.Entry<Integer, List<WorkOrderBasicUnitRelationEntity>> basicUnitEntry : basicUnitGroup.entrySet()) {
                    Integer productionBasicUnitId = basicUnitEntry.getKey();
                    List<WorkOrderBasicUnitRelationEntity> basicUnitRelations = basicUnitEntry.getValue();
                    Set<String> workOrderNumbers = basicUnitRelations.stream().map(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber).collect(Collectors.toSet());
                    // 基础信息
                    WorkOrderBasicUnitRelationEntity baseRelation = basicUnitRelations.get(0);
                    String productionBasicUnitCode = baseRelation.getProductionBasicUnitCode();
                    String productionBasicUnitName = baseRelation.getProductionBasicUnitName();
                    Integer workCenterId = baseRelation.getWorkCenterId();
                    String workCenterName = workCenterIdNameMap.get(workCenterId);
                    // 计划
                    double planQuantity = allWorkOrderPlans.stream().filter(e -> workOrderNumbers.contains(e.getWorkOrderNumber())
                            && workCenterType.equals(e.getProductionBasicUnitType())
                            && productionBasicUnitId.equals(e.getProductionBasicUnitId())
                            && e.getPlanQuantity() != null
                    ).mapToDouble(WorkOrderPlanEntity::getPlanQuantity).sum();
                    // 生产资源的每日统计
                    List<WorkOrderBasicUnitDayCountEntity> dayCounts = allDayCounts.stream().filter(e -> workOrderNumbers.contains(e.getWorkOrderNumber())
                            && workCenterType.equals(e.getProductionBasicUnitType())
                            && productionBasicUnitId.equals(e.getProductionBasicUnitId())
                    ).collect(Collectors.toList());

                    double produceQuantity = dayCounts.stream().map(WorkOrderBasicUnitDayCountEntity::getCount).filter(Objects::nonNull).mapToDouble(e -> e).sum();
                    double unqualifiedQuantity = dayCounts.stream().map(WorkOrderBasicUnitDayCountEntity::getUnqualified).filter(Objects::nonNull).mapToDouble(e -> e).sum();
                    List<MaintainRecordEntity> maintainRecords = workOrderNumbers.stream()
                            .map(e -> maintainRecordsMap.getOrDefault(e, Collections.emptyList()))
                            .flatMap(Collection::stream).collect(Collectors.toList());
                    double repairScrapQuantity = maintainRecords.stream()
                            .filter(e -> MaintainTypeEnum.SCRAP.getCode().equals(e.getMaintainResultType()))
                            .map(MaintainRecordEntity::getBarCode)
                            .distinct()
                            .count();
                    double repairQualifiedQuantity = maintainRecords.stream()
                            .filter(e -> MaintainTypeEnum.FINISHED.getCode().equals(e.getMaintainResultType()))
                            .map(MaintainRecordEntity::getBarCode)
                            .distinct()
                            .count();
                    double directAccessQuantity = workOrderNumbers.stream().map(directAccessMap::get).filter(Objects::nonNull).mapToDouble(e -> e).sum();
                    double accessQuantity = workOrderNumbers.stream().map(accessMap::get).filter(Objects::nonNull).mapToDouble(e -> e).sum();
                    // 不良记录
                    List<RecordWorkOrderUnqualifiedEntity> unqualifiedRecordItems = workOrderNumbers.stream().map(e -> unqualifiedRecordsGroup.getOrDefault(e, Collections.emptyList())).flatMap(Collection::stream).collect(Collectors.toList());

                    // 人的工时：产品说是产线，直接取工单即可（每个只有一产品）
                    GridEntity grid = null;
                    if(WorkCenterTypeEnum.LINE.getCode().equals(workCenterType)) {
                        grid = lindIdGridMap.get(productionBasicUnitId);
                    }
                    AreaEntity area = areaWorkCenterIdMap.get(workCenterId);

                    // 告警相关
                    List<AlarmEntity> alarms = workOrderNumbers.stream().map(e -> workOrderAlarmGroup.getOrDefault(e, Collections.emptyList())).flatMap(Collection::stream).collect(Collectors.toList());
                    double alarmDealDurationH = alarms.stream().map(AlarmEntity::getDealDurationH).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
                    double alarmRecoverDurationH =alarms.stream().map(AlarmEntity::getResponseDurationH).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
                    // 工单计数
                    int addWorkOrderCount = (int) workOrderNumbers.stream().filter(addWorkOrderNumbers::contains).count();
                    int finishWorkOrderCount = (int) workOrderNumbers.stream().filter(finishWorkOrderNumbers::contains).count();
                    int delayWorkOrderCount = (int) workOrderNumbers.stream().filter(delayWorkOrderNumbers::contains).count();

                    MetricsBasicUnitMonthlyEntity result = MetricsBasicUnitMonthlyEntity.builder()
                            .recordTime(monthly.getRecordTime())
                            .businessUnitName(businessUnitName)
                            .workCenterType(workCenterType)
                            .workCenterId(workCenterId)
                            .workCenterName(workCenterName)
                            .productionBasicUnitId(productionBasicUnitId)
                            .productionBasicUnitCode(productionBasicUnitCode)
                            .productionBasicUnitName(productionBasicUnitName)
                            .productionBasicUnitModelType(modelType.get(workCenterType, productionBasicUnitId))
                            .gid(Optional.ofNullable(grid).map(GridEntity::getGid).orElse(null))
                            .gname(Optional.ofNullable(grid).map(GridEntity::getGname).orElse(null))
                            .aName(Optional.ofNullable(area).map(AreaEntity::getAname).orElse(null))
                            //
                            .addWorkOrderCount(addWorkOrderCount)
                            .finishWorkOrderCount(finishWorkOrderCount)
                            .delayWorkOrderCount(delayWorkOrderCount)
                            .timelyWorkOrderCount(finishWorkOrderCount - delayWorkOrderCount)
                            .planQuantity(planQuantity)
                            .produceQuantity(produceQuantity)
                            .unqualifiedQuantity(unqualifiedQuantity)
                            .unqualifiedRecordItemQuantity(unqualifiedRecordItems.size())
                            .repairQuantity((double) maintainRecords.size())
                            .repairScrapQuantity(repairScrapQuantity)
                            .repairQualifiedQuantity(repairQualifiedQuantity)
                            .directAccessQuantity(directAccessQuantity)
                            .qualifiedRate(NullableDouble.of(produceQuantity).div(produceQuantity + unqualifiedQuantity).cal())
                            .unqualifiedRate(NullableDouble.of(unqualifiedQuantity).div(produceQuantity + unqualifiedQuantity).cal())
                            .directAccessRate(NullableDouble.of(directAccessQuantity).div(accessQuantity).cal())
                            .planAchievementRate(NullableDouble.of(produceQuantity).div(planQuantity).cal())
                            .alarmCount(alarms.size())
                            .alarmDealDurationH(alarmDealDurationH)
                            .alarmRecoverDurationH(alarmRecoverDurationH)
                            .build();
                    results.add(result);
                }
            }
        }
        return results;
    }
}
