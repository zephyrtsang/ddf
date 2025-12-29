package com.yelink.dfs.metrics.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.google.common.collect.HashBasedTable;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.code.MaintainTypeEnum;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.entity.code.CodeReportEntity;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.model.AreaEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitRelationEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderInputEntity;
import com.yelink.dfs.entity.order.dto.ShowExtraNameDTO;
import com.yelink.dfs.entity.product.ProcedureEntity;
import com.yelink.dfs.entity.reporter.dto.CodeReportAccessDTO;
import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfs.metrics.entity.MetricsWorkOrderHourlyNewEntity;
import com.yelink.dfs.metrics.entity.dto.BasicUnitDTO;
import com.yelink.dfs.metrics.mapper.MetricsWorkOrderHourlyNewMapper;
import com.yelink.dfs.metrics.service.CommonMetricsService;
import com.yelink.dfs.service.alarm.AlarmService;
import com.yelink.dfs.service.code.CodeReportService;
import com.yelink.dfs.service.code.ProductFlowCodeRecordService;
import com.yelink.dfs.service.maintain.MaintainRecordService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfs.service.order.WorkOrderInputService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.ProcedureService;
import com.yelink.dfs.service.target.record.ReportLineService;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.NullableDouble;
import com.yelink.metrics.core.domain.TargetModel;
import com.yelink.metrics.core.service.BaseMetricsService;
import com.yelink.metrics.core.service.BaseMetricsServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author lzc
 */
@Slf4j
@Service
public class MetricsWorkOrderHourlyNewServiceImpl extends BaseMetricsServiceImpl<MetricsWorkOrderHourlyNewMapper, MetricsWorkOrderHourlyNewEntity> implements BaseMetricsService<MetricsWorkOrderHourlyNewEntity> {

    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService;
    @Resource
    private CodeReportService codeReportService;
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
    private MaintainRecordService maintainRecordService;
    @Resource
    private ReportLineService reportLineService;
    @Resource
    private ProductFlowCodeRecordService productFlowCodeRecordService;
    @Resource
    private WorkOrderInputService workOrderInputService;
    @Resource
    private ProcedureService procedureService;

    @Override
    public List<MetricsWorkOrderHourlyNewEntity> deal(TargetModel targetModel) {
        // 时间
        Date now = new Date();
        Date recordTime = DateUtil.getTimeIgnoreMs(now);
        Date recordEndTime = DateUtil.addHour(recordTime, 1);
        //处理本次十分钟范围内的数据
        List<MetricsWorkOrderHourlyNewEntity> result = new ArrayList<>(dealDataByTime(recordTime, recordEndTime, now));
        //处理上一次十分钟范围内的数据,避免漏掉数据
        Date lastRecordTime = DateUtil.addHour(recordTime, -1);
        Date lastRecordEndTime = DateUtil.addHour(recordEndTime, -1);
        result.addAll(dealDataByTime(lastRecordTime, lastRecordEndTime, now));
        return result;
    }

    public List<MetricsWorkOrderHourlyNewEntity> dealDataByTime(Date recordTime, Date recordEndTime, Date now) {
        // 工序报工
        List<ReportLineEntity> allReports = reportLineService.lambdaQuery()
                .between(ReportLineEntity::getReportTime, recordTime, recordEndTime)
                .list();
        Set<String> allWorkOrderNumbers1 = allReports.stream().map(ReportLineEntity::getWorkOrder).collect(Collectors.toSet());
        // 扫码(时间间隔短)
        List<CodeReportEntity> allCodeReports = codeReportService.lambdaQuery()
                .between(CodeReportEntity::getReportTime, recordTime, recordEndTime)
                .select(
                        CodeReportEntity::getProductFlowCode,
                        CodeReportEntity::getRelationNumber,
                        CodeReportEntity::getIsInput,
                        CodeReportEntity::getIsUnqualified
                )
                .list();
        Set<String> allWorkOrderNumbers2 = allCodeReports.stream().map(CodeReportEntity::getRelationNumber).collect(Collectors.toSet());
        // 投入
        List<WorkOrderInputEntity> allInputs = workOrderInputService.lambdaQuery().between(WorkOrderInputEntity::getCreateDate, recordTime, recordEndTime).list();
        List<String> allWorkOrderNumbers3 = allInputs.stream().map(WorkOrderInputEntity::getWorkOrderNumber).toList();

        // 总的工单号
        Set<String> allWorkOrderNumbers = new HashSet<>(allWorkOrderNumbers1);
        allWorkOrderNumbers.addAll(allWorkOrderNumbers2);
        allWorkOrderNumbers.addAll(allWorkOrderNumbers3);
        //
        Map<String, List<ReportLineEntity>> orderReportGroup = allReports.stream().collect(Collectors.groupingBy(ReportLineEntity::getWorkOrder));
        Map<String, List<CodeReportEntity>> orderCodeReportGroup = allCodeReports.stream().collect(Collectors.groupingBy(CodeReportEntity::getRelationNumber));
        Map<String, List<WorkOrderInputEntity>> orderInputGroup = allInputs.stream().collect(Collectors.groupingBy(WorkOrderInputEntity::getWorkOrderNumber));
        if (CollUtil.isEmpty(allWorkOrderNumbers)) {
            log.info("[工单每小时监控]: 当前没有需要统计的工单");
            return Collections.emptyList();
        }
        // 先查工单
        List<WorkOrderEntity> allWorkOrders = workOrderService.lambdaQuery()
                .in(WorkOrderEntity::getWorkOrderNumber, allWorkOrderNumbers)
                .list();
        workOrderService.showWorkOrdersExtraName(allWorkOrders, ShowExtraNameDTO.builder().material(true).procedure(true).craft(true).build());
        if (CollUtil.isEmpty(allWorkOrders)) {
            log.info("[工单每小时监控]: 当前没有需要统计的工单");
            return Collections.emptyList();
        }
        List<String> workOrderNumbers = allWorkOrders.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());

        // 扫码相关
        Map<String, Integer> directAccessMap = codeReportService.accessQuantityMap(CodeReportAccessDTO.builder()
                .isFirstUnqualified(false)
                .relationNumbers(workOrderNumbers)
                .reportTimeDown(recordTime)
                .reportTimeUp(recordEndTime)
                .build()
        );
        Map<String, Integer> accessMap = codeReportService.accessQuantityMap(CodeReportAccessDTO.builder()
                .relationNumbers(workOrderNumbers)
                .reportTimeDown(recordTime)
                .reportTimeUp(recordEndTime)
                .build()
        );
        // 首次不良
        Map<String, List<RecordWorkOrderUnqualifiedEntity>> unqualifiedRecordsMap = recordWorkOrderUnqualifiedService.workOrderUnqualifiedRecordsMap(workOrderNumbers, recordTime, recordEndTime);
        // 生产基本单元
        Map<String, List<WorkOrderBasicUnitRelationEntity>> basicUnitMap = workOrderBasicUnitRelationService.groupByWorkOrderNumbers(workOrderNumbers);

        // 车间
        List<Integer> lineIds = allWorkOrders.stream().map(WorkOrderEntity::getLineId).distinct().filter(Objects::nonNull).collect(Collectors.toList());
        Map<Integer, GridEntity> lindIdGridMap = gridService.getLindIdGridMap(lineIds);
        // 厂区
        List<Integer> workCenterIds = allWorkOrders.stream().map(WorkOrderEntity::getWorkCenterId).distinct().filter(Objects::nonNull).collect(Collectors.toList());
        Map<Integer, AreaEntity> areaWorkCenterIdMap = workCenterService.areaWorkCenterIdMap(workCenterIds);
        // 生产基本单元：模型名称 Map
        HashBasedTable<String, Integer, String> modelType = commonMetricsService.getModelType(
                basicUnitMap.values().stream().flatMap(Collection::stream).map(e -> BasicUnitDTO.builder().workCenterType(e.getWorkCenterType()).productionBasicUnitId(e.getProductionBasicUnitId()).build()).collect(Collectors.toList())
        );
        // 告警
        List<AlarmEntity> alarms = alarmService.lambdaQuery()
                .in(AlarmEntity::getWorkOrderNumber, workOrderNumbers)
                .between(AlarmEntity::getAlarmTime, recordTime, recordEndTime)
                .list();
        Map<String, List<AlarmEntity>> workOrderAlarmGroup = alarms.stream().collect(Collectors.groupingBy(AlarmEntity::getWorkOrderNumber));
        // 维修相关
        List<MaintainRecordEntity> allMaintainRecords = maintainRecordService.lambdaQuery()
                .in(MaintainRecordEntity::getWorkOrder, workOrderNumbers)
                .between(MaintainRecordEntity::getCreateTime, recordTime, recordEndTime)
                .list();
        Map<String, List<MaintainRecordEntity>> maintainRecordsMap = allMaintainRecords.stream().collect(Collectors.groupingBy(MaintainRecordEntity::getWorkOrder));
        // 工序
        Map<Integer, String> procedureMap = procedureService.listByIds(
                        allWorkOrders.stream()
                                .map(WorkOrderEntity::getProcedureIds)
                                .filter(Objects::nonNull)
                                .flatMap(ids -> Arrays.stream(ids.split(Constant.SEP)))
                                .map(String::trim)
                                .filter(id -> !id.isEmpty())
                                .toList()
                )
                .stream()
                .collect(Collectors.toMap(ProcedureEntity::getProcedureId, ProcedureEntity::getProcedureCode));

        ArrayList<MetricsWorkOrderHourlyNewEntity> results = new ArrayList<>();
        for (WorkOrderEntity workOrder : allWorkOrders) {
            // 构建基础数据
            String workOrderNumber = workOrder.getWorkOrderNumber();
            String materialCode = workOrder.getMaterialCode();
            String materialName = workOrder.getMaterialName();
            String workCenterType = workOrder.getWorkCenterType();
            // 生产基本单元
            List<WorkOrderBasicUnitRelationEntity> basicUnitRelations = basicUnitMap.getOrDefault(workOrderNumber, Collections.emptyList()).stream()
                    .filter(e -> Objects.equals(workCenterType, e.getWorkCenterType()))
                    .toList();
            // 车间
            GridEntity grid = lindIdGridMap.get(workOrder.getLineId());
            AreaEntity area = areaWorkCenterIdMap.get(workOrder.getWorkCenterId());
            // 告警相关
            int alarmCount = workOrderAlarmGroup.getOrDefault(workOrderNumber, Collections.emptyList()).size();
            MetricsWorkOrderHourlyNewEntity result = new MetricsWorkOrderHourlyNewEntity();
            result.setTime(now);
            result.setWorkOrderNumber(workOrderNumber);
            result.setRecordTime(recordTime);
            result.setMaterialCode(materialCode);
            result.setMaterialName(materialName);
            // v3.21
            result.setWorkCenterType(workCenterType);
            result.setProductionBasicUnitId(basicUnitRelations.stream().map(e -> e.getProductionBasicUnitId().toString()).collect(Collectors.joining(Constant.SEP)));
            result.setProductionBasicUnitName(basicUnitRelations.stream().map(WorkOrderBasicUnitRelationEntity::getProductionBasicUnitName).collect(Collectors.joining(Constant.SEP)));
            // 直通数 = 流水码标记为产出的 - (维修记录在此批流水码中且去重)
            double directAccessQuantity = directAccessMap.getOrDefault(workOrderNumber, 0);
            double accessQuantity = accessMap.getOrDefault(workOrderNumber, 0);
            result.setDirectAccessQuantity(directAccessQuantity);
            // 不良品记录数(去重) / 不良项记录数(不去重)
            List<RecordWorkOrderUnqualifiedEntity> unqualifiedReports = unqualifiedRecordsMap.getOrDefault(workOrderNumber, Collections.emptyList());
            result.setUnqualifiedRecordItemQuantity((double) unqualifiedReports.size());
            result.setWorkCenterId(workOrder.getWorkCenterId());
            result.setWorkCenterName(workOrder.getWorkCenterName());
            result.setSaleOrderNumber(workOrder.getSaleOrderNumber());
            result.setProductOrderNumber(workOrder.getProductOrderNumber());
            result.setAName(Optional.ofNullable(area).map(AreaEntity::getAname).orElse(null));
            result.setBusinessUnitName(workOrder.getBusinessUnitName());
            result.setProductionBasicUnitModelType(basicUnitRelations.stream().map(e -> modelType.get(e.getWorkCenterType(), e.getProductionBasicUnitId())).filter(Objects::nonNull).collect(Collectors.joining(Constant.SEP)));
            result.setGid(Optional.ofNullable(grid).map(GridEntity::getGid).orElse(null));
            result.setGname(Optional.ofNullable(grid).map(GridEntity::getGname).orElse(null));
            result.setCraftCode(workOrder.getCraftCode());
            result.setCraftName(workOrder.getCraftName());
            String procedureCodes = Arrays.stream(workOrder.getProcedureIds().split(Constant.SEP)).map(Integer::parseInt)
                    .map(procedureMap::get).collect(Collectors.joining(Constant.SEP));
            result.setProcedureCode(procedureCodes);
            result.setCraftProcedureName(workOrder.getProcedureName());

            result.setDirectAccessRate(NullableDouble.of(directAccessQuantity).div(accessQuantity).cal());
            result.setAlarmCount(alarmCount);
            // v3.25
            List<MaintainRecordEntity> maintainRecords = maintainRecordsMap.getOrDefault(workOrderNumber, Collections.emptyList());
            // -- 维修合格数
            double repairQualifiedQuantity = maintainRecords.stream()
                    .filter(e -> MaintainTypeEnum.FINISHED.getCode().equals(e.getMaintainResultType()))
                    .map(MaintainRecordEntity::getBarCode)
                    .distinct()
                    .count();
            // -- 维修报废数
            double repairScrapQuantity = maintainRecords.stream()
                    .filter(e -> MaintainTypeEnum.SCRAP.getCode().equals(e.getMaintainResultType()))
                    .map(MaintainRecordEntity::getBarCode)
                    .distinct()
                    .count();
            result.setRepairQuantity((double) maintainRecords.size());
            result.setRepairQualifiedQuantity(repairQualifiedQuantity);
            result.setRepairScrapQuantity(repairScrapQuantity);

            // 产出、不良、投入
            List<WorkOrderInputEntity> orderInputs = orderInputGroup.getOrDefault(workOrderNumber, Collections.emptyList());
            if (CollUtil.isEmpty(orderInputs)) {
                //通过扫码投入数计算
                List<CodeReportEntity> orderCodeReports = orderCodeReportGroup.getOrDefault(workOrderNumber, Collections.emptyList());
                double inputQuantity = orderCodeReports.stream().filter(e -> Boolean.TRUE.equals(e.getIsInput())).map(CodeReportEntity::getProductFlowCode).distinct().count();
                result.setInputQuantity(inputQuantity);
            } else {
                result.setInputQuantity(orderInputs.stream().map(WorkOrderInputEntity::getInput).filter(Objects::nonNull).reduce(Double::sum).orElse(0d));
            }
            // 报工的
            double produceQuantity;
            double unqualifiedQuantity;
            if (allWorkOrderNumbers1.contains(workOrderNumber)) {
                List<ReportLineEntity> orderReports = orderReportGroup.getOrDefault(workOrderNumber, Collections.emptyList());
                produceQuantity = orderReports.stream().map(ReportLineEntity::getFinishCount).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
                unqualifiedQuantity = orderReports.stream().map(ReportLineEntity::getUnqualified).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
                // 扫码的
            } else {
                List<CodeReportEntity> orderFlows = orderCodeReportGroup.getOrDefault(workOrderNumber, Collections.emptyList());
                produceQuantity = orderFlows.stream().filter(e -> Boolean.FALSE.equals(e.getIsUnqualified())).map(CodeReportEntity::getProductFlowCode).distinct().count();
                unqualifiedQuantity = orderFlows.stream().filter(e -> Boolean.TRUE.equals(e.getIsUnqualified())).map(CodeReportEntity::getProductFlowCode).distinct().count();
            }
            result.setProduceQuantity(produceQuantity);
            result.setUnqualifiedQuantity(unqualifiedQuantity);
            result.setQualifiedRate(NullableDouble.of(produceQuantity).div(produceQuantity + unqualifiedQuantity).cal());
            result.setUnqualifiedRate(NullableDouble.of(unqualifiedQuantity).div(produceQuantity + unqualifiedQuantity).cal());

            results.add(result);
        }
        commonMetricsService.setMaterialAttr(results);
        return results;
    }
}
