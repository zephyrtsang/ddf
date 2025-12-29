package com.yelink.dfs.metrics.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.google.common.collect.HashBasedTable;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.capacity.vo.CapacityVO;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.entity.model.AreaEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitRelationEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.target.record.ReportLineProcedureEntity;
import com.yelink.dfs.metrics.entity.MetricsWorkOrderProcedure10minEntity;
import com.yelink.dfs.metrics.entity.dto.BasicUnitDTO;
import com.yelink.dfs.metrics.mapper.MetricsWorkOrderProcedure10minMapper;
import com.yelink.dfs.metrics.service.CommonMetricsService;
import com.yelink.dfs.service.capacity.CapacityService;
import com.yelink.dfs.service.code.ProductFlowCodeRecordService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.product.CraftService;
import com.yelink.dfs.service.target.record.ReportLineProcedureService;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.NullableDouble;
import com.yelink.metrics.core.domain.TargetModel;
import com.yelink.metrics.core.service.BaseMetricsService;
import com.yelink.metrics.core.service.BaseMetricsServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * @author idea
 */
@Slf4j
@Service
public class MetricsWorkOrderProcedure10minServiceImpl extends BaseMetricsServiceImpl<MetricsWorkOrderProcedure10minMapper, MetricsWorkOrderProcedure10minEntity> implements BaseMetricsService<MetricsWorkOrderProcedure10minEntity> {

    @Resource
    private ReportLineProcedureService reportLineProcedureService;
    @Resource
    private ProductFlowCodeRecordService productFlowCodeRecordService;
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private WorkOrderBasicUnitRelationService workOrderBasicUnitRelationService;
    @Resource
    private CommonMetricsService commonMetricsService;
    @Resource
    private GridService gridService;
    @Resource
    private WorkCenterService workCenterService;
    @Resource
    private CapacityService capacityService;
    @Resource
    private CraftProcedureService craftProcedureService;
    @Resource
    private CraftService craftService;


    @Override
    public List<MetricsWorkOrderProcedure10minEntity> deal(TargetModel entity) {
        // 时间
        Date now = new Date();
        Date recordTime = DateUtil.getTime10Min(now);
        Date recordEndTime = DateUtil.addMin(recordTime, 10);
        //处理本次十分钟范围内的数据
        List<MetricsWorkOrderProcedure10minEntity> result = dealDataByTime(entity, recordTime, recordEndTime, now);
        //处理上一次十分钟范围内的数据,避免漏掉数据
        Date lastRecordTime = DateUtil.addMin(recordTime,-10);
        Date lastRecordEndTime = DateUtil.addMin(recordEndTime, -10);
        List<MetricsWorkOrderProcedure10minEntity> lastPeriodResult = dealDataByTime(entity, lastRecordTime, lastRecordEndTime, now);
        result.addAll(lastPeriodResult);
        return result;
    }

    public List<MetricsWorkOrderProcedure10minEntity> dealDataByTime(TargetModel targetModel, Date startTime, Date endTime, Date now) {
        // 找数据
        // 工序报工
        List<ReportLineProcedureEntity> allReports = reportLineProcedureService.lambdaQuery()
                .between(ReportLineProcedureEntity::getStartTime, startTime, endTime)
                .isNotNull(ReportLineProcedureEntity::getCraftProcedureId)
                .list();
        Set<String> allWorkOrderNumbers1 = allReports.stream().map(ReportLineProcedureEntity::getWorkOrderNumber).collect(Collectors.toSet());
        // 扫码(时间间隔短)
        List<ProductFlowCodeRecordEntity> allFlows = productFlowCodeRecordService.lambdaQuery()
                .between(ProductFlowCodeRecordEntity::getReportTime, startTime, endTime)
                .select(
                        ProductFlowCodeRecordEntity::getProductFlowCode,
                        ProductFlowCodeRecordEntity::getRelationNumber,
                        ProductFlowCodeRecordEntity::getIsInput,
                        ProductFlowCodeRecordEntity::getIsUnqualified,
                        ProductFlowCodeRecordEntity::getProdureId
                )
                .isNotNull(ProductFlowCodeRecordEntity::getProdureId)
                .list();
        Set<String> allWorkOrderNumbers2 = allFlows.stream().map(ProductFlowCodeRecordEntity::getRelationNumber).collect(Collectors.toSet());
        // 总的工单号
        Set<String> allWorkOrderNumbers = new HashSet<>(allWorkOrderNumbers1);
        allWorkOrderNumbers.addAll(allWorkOrderNumbers2);
        //
        if(CollUtil.isEmpty(allWorkOrderNumbers)) {
            return Collections.emptyList();
        }
        // 查工单信息
        List<WorkOrderEntity> allWorkOrders = workOrderService.simpleList(allWorkOrderNumbers);
        if(CollUtil.isEmpty(allWorkOrders)) {
            return Collections.emptyList();
        }
        // 生产基本单元
        Map<String, List<WorkOrderBasicUnitRelationEntity>> basicUnitGroup = workOrderBasicUnitRelationService.groupByWorkOrderNumbers(new ArrayList<>(allWorkOrderNumbers));
        // 生产基本单元：模型名称 Map
        HashBasedTable<String, Integer, String> modelType = commonMetricsService.getModelType(
                basicUnitGroup.values().stream().flatMap(Collection::stream).map(e -> BasicUnitDTO.builder().workCenterType(e.getWorkCenterType()).productionBasicUnitId(e.getProductionBasicUnitId()).build()).collect(Collectors.toList())
        );
        // 车间
        List<Integer> lineIds = allWorkOrders.stream().map(WorkOrderEntity::getLineId).distinct().filter(Objects::nonNull).collect(Collectors.toList());
        Map<Integer, GridEntity> lindIdGridMap = gridService.getLindIdGridMap(lineIds);
        // 厂区
        List<Integer> workCenterIds = allWorkOrders.stream().map(WorkOrderEntity::getWorkCenterId).distinct().filter(Objects::nonNull).collect(Collectors.toList());
        Map<Integer, AreaEntity> areaWorkCenterIdMap = workCenterService.areaWorkCenterIdMap(workCenterIds);
        // 产能
        Map<String, CapacityVO> workOrderCapacityMap = capacityService.getWorkOrderListCapacity(allWorkOrders);

        // 工序相关的分组
        Map<String, List<ReportLineProcedureEntity>> orderReportGroup = allReports.stream().collect(Collectors.groupingBy(ReportLineProcedureEntity::getWorkOrderNumber));
        Map<String, List<ProductFlowCodeRecordEntity>> orderFlowGroup = allFlows.stream().collect(Collectors.groupingBy(ProductFlowCodeRecordEntity::getRelationNumber));
        List<MetricsWorkOrderProcedure10minEntity> results = new ArrayList<>();
        for (WorkOrderEntity workOrder : allWorkOrders) {
            String workOrderNumber = workOrder.getWorkOrderNumber();
            String workCenterType = workOrder.getWorkCenterType();
            // 生产基本单元
            List<WorkOrderBasicUnitRelationEntity> basicUnitRelations = basicUnitGroup.getOrDefault(workOrderNumber, Collections.emptyList()).stream()
                    .filter(e -> Objects.equals(workCenterType, e.getWorkCenterType()))
                    .collect(Collectors.toList());
            // 车间
            GridEntity grid = lindIdGridMap.get(workOrder.getLineId());
            AreaEntity area = areaWorkCenterIdMap.get(workOrder.getWorkCenterId());
            // 产能 -> 理论工时
            CapacityVO capacityVO = workOrderCapacityMap.get(workOrder.getWorkOrderNumber());
            Double capacity = null, theoryHour = null;
            Double capacityPer = null, theoryHourPer = null;
            if(capacityVO == null) {
                log.warn("工单号: {} 下未找到产能数据", workOrderNumber);
            }else {
                // 理论工时 = 1 / 标准产能
                capacity = capacityVO.getCapacity();
                capacityPer = NullableDouble.of(capacity).div(capacityVO.getTheoryStaffNum()).cal();
                theoryHour = NullableDouble.of(1).div(capacity).cal();
                theoryHourPer = NullableDouble.of(1).div(capacityPer).cal();
            }
            // 构建基础数据
            MetricsWorkOrderProcedure10minEntity resultTemp = MetricsWorkOrderProcedure10minEntity.builder()
                    .recordTime(startTime)
                    .workOrderNumber(workOrderNumber)
                    .saleOrderNumber(workOrder.getSaleOrderNumber())
                    .productOrderNumber(workOrder.getProductOrderNumber())
                    .workOrderNumber(workOrderNumber)
                    .materialCode(workOrder.getMaterialCode())
                    .aName(Optional.ofNullable(area).map(AreaEntity::getAname).orElse(null))
                    .businessUnitName(workOrder.getBusinessUnitName())
                    .workCenterType(workCenterType)
                    .workCenterId(workOrder.getWorkCenterId())
                    .workCenterName(workOrder.getWorkCenterName())
                    .productionBasicUnitName(basicUnitRelations.stream().map(WorkOrderBasicUnitRelationEntity::getProductionBasicUnitName).collect(Collectors.joining(Constant.SEP)))
                    .productionBasicUnitModelType(basicUnitRelations.stream().map(e -> modelType.get(e.getWorkCenterType(), e.getProductionBasicUnitId())).filter(Objects::nonNull).collect(Collectors.joining(Constant.SEP)))
                    .gid(Optional.ofNullable(grid).map(GridEntity::getGid).orElse(null))
                    .gname(Optional.ofNullable(grid).map(GridEntity::getGname).orElse(null))
                    .craftName(workOrder.getCraftName())
                    .startDate(workOrder.getStartDate())
                    .endDate(workOrder.getEndDate())
                    .actualStartDate(workOrder.getActualStartDate())
                    .actualEndDate(workOrder.getActualEndDate())
                    .capacity(capacity)
                    .capacityPer(capacityPer)
                    .theoryHour(theoryHour)
                    .theoryHourPer(theoryHourPer)
                    .build();
            // 报工的
            if(allWorkOrderNumbers1.contains(workOrderNumber)) {
                List<ReportLineProcedureEntity> orderReports = orderReportGroup.getOrDefault(workOrderNumber, Collections.emptyList());
                // 按工序分组
                Map<Integer, List<ReportLineProcedureEntity>> procedureReportGroup = orderReports.stream().collect(Collectors.groupingBy(ReportLineProcedureEntity::getCraftProcedureId));
                for (Map.Entry<Integer, List<ReportLineProcedureEntity>> procedureEntry : procedureReportGroup.entrySet()) {
                    MetricsWorkOrderProcedure10minEntity result = BeanUtil.copyProperties(resultTemp, MetricsWorkOrderProcedure10minEntity.class);
                    result.setCraftProcedureId(procedureEntry.getKey());
                    List<ReportLineProcedureEntity> reports = procedureEntry.getValue();
                    // 计算
                    double produceQuantity = reports.stream().map(ReportLineProcedureEntity::getFinishCount).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
                    double unqualifiedQuantity = reports.stream().map(ReportLineProcedureEntity::getUnqualified).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
                    setPU(result, produceQuantity, unqualifiedQuantity);
                    result.setProductHour(NullableDouble.of(produceQuantity).div(capacity).cal());
                    result.setProductHourPer(NullableDouble.of(produceQuantity).div(capacityPer).cal());
                    results.add(result);

                }
            // 扫码的
            }else {
                List<ProductFlowCodeRecordEntity> orderFlows = orderFlowGroup.getOrDefault(workOrderNumber, Collections.emptyList());
                // 按工序分组
                Map<Integer, List<ProductFlowCodeRecordEntity>> procedureFlowGroup = orderFlows.stream().collect(Collectors.groupingBy(ProductFlowCodeRecordEntity::getProdureId));
                for (Map.Entry<Integer, List<ProductFlowCodeRecordEntity>> procedureEntry : procedureFlowGroup.entrySet()) {
                    MetricsWorkOrderProcedure10minEntity result = BeanUtil.copyProperties(resultTemp, MetricsWorkOrderProcedure10minEntity.class);
                    result.setCraftProcedureId(procedureEntry.getKey());
                    List<ProductFlowCodeRecordEntity> flows = procedureEntry.getValue();
                    // 计算
                    double produceQuantity = flows.stream().filter(e -> Boolean.FALSE.equals(e.getIsUnqualified())).map(ProductFlowCodeRecordEntity::getProductFlowCode).distinct().count();
                    double unqualifiedQuantity = flows.stream().filter(e -> Boolean.TRUE.equals(e.getIsUnqualified())).map(ProductFlowCodeRecordEntity::getProductFlowCode).distinct().count();
                    setPU(result, produceQuantity, unqualifiedQuantity);
                    result.setProductHour(NullableDouble.of(produceQuantity).div(capacity).cal());
                    result.setProductHourPer(NullableDouble.of(produceQuantity).div(capacityPer).cal());
                    results.add(result);
                }
            }
        }
        // 工艺工序的具体信息
        List<Integer> craftProcedureIds = results.stream().map(MetricsWorkOrderProcedure10minEntity::getCraftProcedureId).distinct().collect(Collectors.toList());
        List<CraftProcedureEntity> craftProcedures = craftProcedureService.listByIds(craftProcedureIds);
        Map<Integer, CraftProcedureEntity> craftProcedureIdMap = craftProcedures.stream().collect(Collectors.toMap(CraftProcedureEntity::getId, Function.identity()));
        List<Integer> craftIds = craftProcedures.stream().map(CraftProcedureEntity::getCraftId).distinct().collect(Collectors.toList());
        List<CraftEntity> crafts = craftService.listByIds(craftIds);
        Map<Integer, CraftEntity> craftIdMap = crafts.stream().collect(Collectors.toMap(CraftEntity::getCraftId, Function.identity()));
        for (MetricsWorkOrderProcedure10minEntity r : results) {
            CraftProcedureEntity craftProcedure = craftProcedureIdMap.get(r.getCraftProcedureId());
            if(craftProcedure == null) {
                continue;
            }
            r.setCraftProcedureName(craftProcedure.getProcedureName());
            CraftEntity craft = craftIdMap.get(craftProcedure.getCraftId());
            if(craft == null) {
                continue;
            }
            r.setCraftName(craft.getName());
        }
        // 物料的
        commonMetricsService.setMaterialAttr(results);
        return results;
    }

    private void setPU(MetricsWorkOrderProcedure10minEntity result, double produceQuantity, double unqualifiedQuantity) {
        result.setProduceQuantity(produceQuantity);
        result.setUnqualifiedQuantity(unqualifiedQuantity);
        result.setQualifiedRate(NullableDouble.of(produceQuantity).div(produceQuantity + unqualifiedQuantity).cal());
        result.setUnqualifiedRate(NullableDouble.of(unqualifiedQuantity).div(produceQuantity + unqualifiedQuantity).cal());
    }
}
