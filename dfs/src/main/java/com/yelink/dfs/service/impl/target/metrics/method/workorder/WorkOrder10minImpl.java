package com.yelink.dfs.service.impl.target.metrics.method.workorder;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.HashBasedTable;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.code.MaintainTypeEnum;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.entity.attendance.dto.AttendanceRecordDTO;
import com.yelink.dfs.entity.attendance.vo.AttendanceRecordVO;
import com.yelink.dfs.entity.capacity.vo.CapacityVO;
import com.yelink.dfs.entity.code.CodeReportEntity;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.model.AreaEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitInputRecordEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitRelationEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderInputEntity;
import com.yelink.dfs.entity.order.dto.ShowExtraNameDTO;
import com.yelink.dfs.entity.reporter.dto.CodeReportAccessDTO;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrder10minEntity;
import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfs.metrics.entity.dto.BasicUnitDTO;
import com.yelink.dfs.metrics.service.CommonMetricsService;
import com.yelink.dfs.service.alarm.AlarmService;
import com.yelink.dfs.service.attendance.AttendanceRecordService;
import com.yelink.dfs.service.capacity.CapacityService;
import com.yelink.dfs.service.code.CodeReportService;
import com.yelink.dfs.service.code.ProductFlowCodeRecordService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.maintain.MaintainRecordService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitInputRecordService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfs.service.order.WorkOrderInputService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrder10minService;
import com.yelink.dfs.service.target.record.ReportLineService;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.NullableDouble;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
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
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 生产工单 每10分钟
 *
 * @author idea
 */
@Service("workOrder10min")
@Slf4j
public class WorkOrder10minImpl extends AbstractMethodServiceImpl {

    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private MetricsWorkOrder10minService metricsWorkOrder10minService;
    @Resource
    private RedissonClient redissonClient;
    @Resource
    private AttendanceRecordService attendanceRecordService;
    @Resource
    private RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService;
    @Resource
    private DictService dictService;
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
    private CapacityService capacityService;
    @Resource
    private WorkOrderBasicUnitInputRecordService workOrderBasicUnitInputRecordService;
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

    @Override
    public void deal(TargetModelEntity entity) {
        RLock lock = redissonClient.getLock("WORK_ORDER_10MIN");
        try {
            int waitTime = 0;
            int leaseTime = 60;
            if (lock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS)) {
                dealData(entity);
            }
        } catch (InterruptedException e) {
            log.error("处理工单每10分钟加锁遇到问题: {}", e.getMessage());
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    private void dealData(TargetModelEntity entity) {
        // 时间
        Date now = new Date();
        Date recordDate = dictService.getRecordDate(now);
        Date recordTime = DateUtil.getTime10Min(now);
        Date recordEndTime = DateUtil.addMin(recordTime, 10);
        //处理本次十分钟范围内的数据
        dealDataByTime(entity, recordDate, recordTime, recordEndTime, now);
        //处理上一次十分钟范围内的数据,避免漏掉数据
        Date lastRecordTime = DateUtil.addMin(recordTime,-10);
        Date lastRecordEndTime = DateUtil.addMin(recordEndTime, -10);
        Date lastRecordDate = dictService.getRecordDate(lastRecordTime);

        dealDataByTime(entity, lastRecordDate, lastRecordTime, lastRecordEndTime, now);
    }


    private void dealDataByTime(TargetModelEntity entity, Date recordDate, Date recordTime, Date recordEndTime, Date now) {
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
            log.info("[工单每10分钟监控]: 当前没有需要统计的工单");
            return;
        }
        // 先查工单
        List<WorkOrderEntity> allWorkOrders = workOrderService.lambdaQuery()
                .in(WorkOrderEntity::getWorkOrderNumber, allWorkOrderNumbers)
                .list();
        workOrderService.showWorkOrdersExtraName(allWorkOrders, ShowExtraNameDTO.builder().material(true).procedure(true).craft(true).build());
        if (CollUtil.isEmpty(allWorkOrders)) {
            log.info("[工单每10分钟监控]: 当前没有需要统计的工单");
            return;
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

        // 打卡记录
        Page<AttendanceRecordVO> attendanceRecordPage = attendanceRecordService.recordList(
                AttendanceRecordDTO.builder()
                        .workOrderNumbers(workOrderNumbers)
                        .recordDate(recordDate)
                        .startRecordStartTime(recordTime)
                        .startRecordEndTime(recordEndTime)
                        .simple(true)
                        .build()
        );
        Map<String, List<AttendanceRecordVO>> attendanceRecordsMap = attendanceRecordPage.getRecords().stream().collect(Collectors.groupingBy(AttendanceRecordVO::getWorkOrderNumber));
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
        // 产能
        Map<String, CapacityVO> workOrderCapacityMap = capacityService.getWorkOrderListCapacity(allWorkOrders);
        // 资源投入工时
        List<WorkOrderBasicUnitInputRecordEntity> basicUnitInputRecords = workOrderBasicUnitInputRecordService.lambdaQuery()
                .in(WorkOrderBasicUnitInputRecordEntity::getWorkOrderNumber, workOrderNumbers)
                // 投产开始时间 < 今天最晚时刻
                .lt(WorkOrderBasicUnitInputRecordEntity::getStartTime, recordEndTime)
                .and(o -> o
                        // 投产结束时间 > 今天最早时刻 || 投产结束时间为空
                        .gt(WorkOrderBasicUnitInputRecordEntity::getEndTime, recordTime)
                        .or()
                        .isNull(WorkOrderBasicUnitInputRecordEntity::getEndTime)
                )
                .list();
        Map<String, Double> resourceInputMap = basicUnitInputRecords.stream().collect(
                Collectors.groupingBy(WorkOrderBasicUnitInputRecordEntity::getWorkOrderNumber, Collectors.summingDouble(e -> e.getDurationH(recordTime, recordEndTime)))
        );
        // 维修相关
        List<MaintainRecordEntity> allMaintainRecords = maintainRecordService.lambdaQuery()
                .in(MaintainRecordEntity::getWorkOrder, workOrderNumbers)
                .between(MaintainRecordEntity::getCreateTime, recordTime, recordEndTime)
                .list();
        Map<String, List<MaintainRecordEntity>> maintainRecordsMap = allMaintainRecords.stream().collect(Collectors.groupingBy(MaintainRecordEntity::getWorkOrder));

        ArrayList<MetricsWorkOrder10minEntity> results = new ArrayList<>();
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
            // 工时
            List<AttendanceRecordVO> attendanceRecords = attendanceRecordsMap.getOrDefault(workOrderNumber, Collections.emptyList());
            double humanWorkingHour = attendanceRecords.stream().map(e -> e.buildDurationH(recordTime, recordEndTime)).reduce(Double::sum).orElse(0d);
            double resourceWorkingHour = resourceInputMap.getOrDefault(workOrderNumber, 0d);
            // 按生产基本单元分
            Double deviceWorkingHour = null, lineWorkingHour = null, teamWorkingHour = null;
            if (WorkCenterTypeEnum.DEVICE.getCode().equals(workCenterType)) {
                deviceWorkingHour = resourceWorkingHour;
            } else if (WorkCenterTypeEnum.LINE.getCode().equals(workCenterType)) {
                lineWorkingHour = resourceWorkingHour;
            } else if (WorkCenterTypeEnum.TEAM.getCode().equals(workCenterType)) {
                teamWorkingHour = resourceWorkingHour;
            }

            MetricsWorkOrder10minEntity result = new MetricsWorkOrder10minEntity();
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
            // v3.22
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
            result.setCraftProcedureName(workOrder.getProcedureName());
            result.setStartDate(workOrder.getStartDate());
            result.setEndDate(workOrder.getEndDate());
            result.setActualStartDate(workOrder.getActualStartDate());
            result.setActualEndDate(workOrder.getActualEndDate());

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
            // -- 产能工时相关
            //    产能 -> 理论工时
            CapacityVO capacityVO = workOrderCapacityMap.get(workOrder.getWorkOrderNumber());
            Double capacity = null, theoryHour = null, theoryWorkingHour = null;
            Double capacityPer = null, theoryHourPer = null, theoryWorkingHourPer = null;
            if (capacityVO == null) {
                log.warn("工单号: {} 下未找到产能数据", workOrderNumber);
            } else {
                double produceQuantity = Optional.ofNullable(workOrder.getFinishCount()).orElse(0d);
                // 理论工时 = 1 / 标准产能
                capacity = capacityVO.getCapacity();
                capacityPer = NullableDouble.of(capacity).div(capacityVO.getTheoryStaffNum()).cal();
                theoryHour = NullableDouble.of(1).div(capacity).cal();
                theoryHourPer = NullableDouble.of(1).div(capacityPer).cal();
                theoryWorkingHour = NullableDouble.of(produceQuantity).div(capacity).cal();
                theoryWorkingHourPer = NullableDouble.of(produceQuantity).div(capacityPer).cal();
            }
            result.setCapacity(capacity);
            result.setCapacityPer(capacityPer);
            result.setTheoryHour(theoryHour);
            result.setTheoryHourPer(theoryHourPer);
            result.setProductHour(theoryWorkingHour);
            result.setProductHourPer(theoryWorkingHourPer);
            //
            result.setDeviceWorkingHour(deviceWorkingHour);
            result.setLineWorkingHour(lineWorkingHour);
            result.setTeamWorkingHour(teamWorkingHour);
            result.setDeviceEfficiencyRate(NullableDouble.of(theoryWorkingHour).div(deviceWorkingHour).cal());
            result.setLineEfficiencyRate(NullableDouble.of(theoryWorkingHour).div(lineWorkingHour).cal());
            result.setTeamEfficiencyRate(NullableDouble.of(theoryWorkingHour).div(teamWorkingHour).cal());
            //
            result.setHumanWorkingHour(humanWorkingHour);
            result.setHumanEfficiencyRate(NullableDouble.of(theoryWorkingHour).div(humanWorkingHour).cal());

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
        metricsWorkOrder10minService.saveOrUpdateBatchByUnique(results, recordTime);
        targetAlarmService.triggerAlarmInner(entity, results);
    }

}
