package com.yelink.dfs.service.impl.target.metrics.method.workcenter;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.model.WorkCenterDeviceEntity;
import com.yelink.dfs.entity.model.WorkCenterTeamEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.reporter.dto.CodeReportAccessDTO;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsWorkCenterMonthlyEntity;
import com.yelink.dfs.service.alarm.AlarmService;
import com.yelink.dfs.service.code.CodeReportService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.model.WorkCenterDeviceService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.model.WorkCenterTeamService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.target.metrics.MetricsWorkCenterMonthlyService;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import com.yelink.metrics.api.time.MonthlyVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 工作中心-每月统计
 * @author shiqidi
 */
@Slf4j
@Service("workCenterMonthlyDaily")
public class WorkCenterMonthlyImpl extends AbstractMethodServiceImpl {

    @Resource
    private WorkCenterService workCenterService;
    @Resource
    private MetricsWorkCenterMonthlyService metricsWorkCenterMonthlyService;
    @Resource
    private WorkCenterTeamService workCenterTeamService;
    @Resource
    private WorkCenterDeviceService workCenterDeviceService;
    @Resource
    private ProductionLineService productionLineService;
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private GridService gridService;
    @Resource
    private CodeReportService codeReportService;
    @Resource
    private AlarmService alarmService;

    @Override
    public void deal(TargetModelEntity targetModel) {
        List<WorkCenterEntity> workCenters = workCenterService.list();
        if(workCenters.isEmpty()) {
            log.info("本次[工作中心-每月统计]无需统计");
            return;
        }
        MonthlyVO monthly = getMonthlyVO();
        // 生产基本单元信息
        Map<Integer, Long> workCenterIdLineCountMap = productionLineService.list().stream().filter(e -> e.getWorkCenterId() != null).collect(Collectors.groupingBy(ProductionLineEntity::getWorkCenterId, Collectors.counting()));
        Map<Integer, Long> workCenterIdTeamCountMap = workCenterTeamService.list().stream().collect(Collectors.groupingBy(WorkCenterTeamEntity::getWorkCenterId, Collectors.counting()));
        Map<Integer, Long> workCenterIdDeviceCountMap = workCenterDeviceService.list().stream().collect(Collectors.groupingBy(WorkCenterDeviceEntity::getWorkCenterId, Collectors.counting()));
        // 工单信息
        List<WorkOrderEntity> allWorkOrders = workOrderService.lambdaQuery()
                .eq(WorkOrderEntity::getState, WorkOrderStateEnum.FINISHED.getCode())
                .isNotNull(WorkOrderEntity::getWorkCenterId)
                .list();
        if(CollUtil.isEmpty(allWorkOrders)) {
            log.info("本次[工作中心-每月统计]没有工单，无需统计");
            return;
        }
        Map<Integer, List<WorkOrderEntity>> workOrderGroup = allWorkOrders.stream().collect(Collectors.groupingBy(WorkOrderEntity::getWorkCenterId));
        List<String> allWorkOrderNumbers = allWorkOrders.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
        // 车间信息
        Map<String, GridEntity> workOrderNumberGridMap = gridService.getWorkOrderNumberGridMap(allWorkOrders);
        // 扫码相关
        Map<String, Integer> directAccessMap = codeReportService.accessQuantityMap(CodeReportAccessDTO.builder()
                .isFirstUnqualified(false)
                .relationNumbers(allWorkOrderNumbers)
                .reportTimeDown(monthly.getStartTime())
                .reportTimeUp(monthly.getEndTime())
                .build()
        );
        // 告警列表
        Map<String, List<AlarmEntity>> workOrderNumberAlarmsGroup = alarmService.lambdaQuery()
                .eq(AlarmEntity::getWorkOrderNumber, allWorkOrderNumbers)
                .between(AlarmEntity::getAlarmTime, monthly.getStartTime(), monthly.getEndTime())
                .list().stream().collect(Collectors.groupingBy(AlarmEntity::getWorkOrderNumber));
        List<MetricsWorkCenterMonthlyEntity> results = workCenters.stream().map(workCenter -> {
            Integer workCenterId = workCenter.getId();
            // 生产基本单元计数
            long lineUnitCount = workCenterIdLineCountMap.getOrDefault(workCenterId, 0L);
            long teamUnitCount = workCenterIdTeamCountMap.getOrDefault(workCenterId, 0L);
            long deviceUnitCount = workCenterIdDeviceCountMap.getOrDefault(workCenterId, 0L);
            // 工单
            List<WorkOrderEntity> workOrders = workOrderGroup.getOrDefault(workCenterId, Collections.emptyList());
            int finishMaterialCount = (int) workOrders.stream().map(WorkOrderEntity::getMaterialCode).distinct().count();
            double finishProduceQuantity = workOrders.stream().map(WorkOrderEntity::getFinishCount).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
            double finishUnqualifiedQuantity = workOrders.stream().map(WorkOrderEntity::getUnqualified).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
            // 直通数 = 流水码标记为产出的 - (维修记录在此批流水码中且去重)
            double finishDirectAccessQuantity = workOrders.stream().mapToDouble(workOrder -> directAccessMap.getOrDefault(workOrder.getWorkOrderNumber(), 0)).sum();
            // 异常
            List<AlarmEntity> alarms = workOrders.stream().map(e -> workOrderNumberAlarmsGroup.getOrDefault(e.getWorkOrderNumber(), Collections.emptyList())).flatMap(Collection::stream).collect(Collectors.toList());
            double finishExceptionHour = alarms.stream().map(AlarmEntity::getInfluenceWorkHour).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
            // 车间
            String gridNames = workOrders.stream().map(e -> workOrderNumberGridMap.get(e.getWorkOrderNumber())).filter(Objects::nonNull).map(GridEntity::getGname).distinct().collect(Collectors.joining(Constant.SEP));

            return MetricsWorkCenterMonthlyEntity.builder()
                    .workCenterId(workCenterId)
                    .workCenterName(workCenter.getName())
                    .recordTime(monthly.getRecordTime())
                    .basicUnitCount((int) (lineUnitCount + teamUnitCount + deviceUnitCount))
                    .finishWorkOrderCount(workOrders.size())
                    .finishMaterialCount(finishMaterialCount)
                    .finishProduceQuantity(finishProduceQuantity)
                    .finishUnqualifiedQuantity(finishUnqualifiedQuantity)
                    .finishDirectAccessQuantity(finishDirectAccessQuantity)
                    .finishExceptionCount(alarms.size())
                    .finishExceptionHour(finishExceptionHour)
                    .time(monthly.getNow())
                    .gnameList(gridNames)
                    .build();
        }).collect(Collectors.toList());

        metricsWorkCenterMonthlyService.saveOrUpdateBatchByUnique(results);
        targetAlarmService.triggerAlarmInner(targetModel, results);
    }
}
