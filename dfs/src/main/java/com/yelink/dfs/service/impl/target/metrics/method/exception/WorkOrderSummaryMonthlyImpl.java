package com.yelink.dfs.service.impl.target.metrics.method.exception;

import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderSummaryMonthlyEntity;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrderDailyService;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrderSummaryMonthlyService;
import com.yelink.metrics.api.time.MonthlyVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 工单-每月汇总
 * @author shiqidi
 */
@Slf4j
@Service("workOrderSummaryMonthly")
public class WorkOrderSummaryMonthlyImpl extends ExceptionClassifyDailyImpl {

    @Resource
    private MetricsWorkOrderSummaryMonthlyService metricsWorkOrderSummaryMonthlyService;
    @Resource
    private MetricsWorkOrderDailyService metricsWorkOrderDailyService;
    @Resource
    private WorkOrderService workOrderService;
    @Override
    public void deal(TargetModelEntity targetModel) {
        MonthlyVO monthly = this.getMonthlyVO();
        // 数据源1：本月完成的工单
        List<WorkOrderEntity> allFinishWorkOrders = workOrderService.lambdaQuery().between(WorkOrderEntity::getActualEndDate, monthly.getStartTime(), monthly.getEndTime()).list();
        if(allFinishWorkOrders.isEmpty()) {
            log.info("[工单-每月汇总]没有当月完成的工单");
        }
        // 按照工作中心分组
        Map<Integer, List<WorkOrderEntity>> finishOrderWorkCenterGroup = allFinishWorkOrders.stream().collect(Collectors.groupingBy(WorkOrderEntity::getWorkCenterId));

        // 数据源2：
        List<MetricsWorkOrderDailyEntity> allWorkOrderDailies = metricsWorkOrderDailyService.lambdaQuery().between(MetricsWorkOrderDailyEntity::getRecordDate, monthly.getStartTime(), monthly.getEndTime()).list();
        if(allWorkOrderDailies.isEmpty()) {
            log.info("[工单-每月汇总]当月没有每日统计的工单");
        }
        // 按照工作中心分组
        Map<Integer, List<MetricsWorkOrderDailyEntity>> dailyWorkCenterGroup = allWorkOrderDailies.stream().collect(Collectors.groupingBy(MetricsWorkOrderDailyEntity::getWorkCenterId));

        // 合并数据源
        List<Integer> workCenterIds = Stream.concat(finishOrderWorkCenterGroup.keySet().stream(), dailyWorkCenterGroup.keySet().stream()).distinct().collect(Collectors.toList());
        if(workCenterIds.isEmpty()) {
            log.info("[工单-每月汇总]最终没有需要统计的数据");
            return;
        }
        List<MetricsWorkOrderSummaryMonthlyEntity> results = workCenterIds.stream().map(workCenterId -> {
            List<WorkOrderEntity> finishWorkOrders = finishOrderWorkCenterGroup.getOrDefault(workCenterId, Collections.emptyList());
            List<MetricsWorkOrderDailyEntity> workOrderDailies = dailyWorkCenterGroup.getOrDefault(workCenterId, Collections.emptyList());
            // 工作中心名称
            String workCenterName = null;
            if(!finishWorkOrders.isEmpty()) {
                workCenterName = finishWorkOrders.get(0).getWorkCenterName();
            }else if(!workOrderDailies.isEmpty()) {
                workCenterName = workOrderDailies.get(0).getWorkCenterName();
            }
            // 统计数据
            int finishOrderCount = finishWorkOrders.size();
            int noDelayFinishOrderCount = (int) finishWorkOrders.stream().filter(e -> e.getEndDate() != null && e.getEndDate().before(e.getActualEndDate())).count();
            int materialItemCount = (int) finishWorkOrders.stream().map(WorkOrderEntity::getMaterialCode).distinct().count();
            // 每日统计求和
            double produceQuantity = workOrderDailies.stream().map(MetricsWorkOrderDailyEntity::getProduceQuantity).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
            double unqualifiedQuantity = workOrderDailies.stream().map(MetricsWorkOrderDailyEntity::getUnqualifiedQuantity).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
            double directAccessQuantity = workOrderDailies.stream().map(MetricsWorkOrderDailyEntity::getDirectAccessQuantity).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);

            return MetricsWorkOrderSummaryMonthlyEntity.builder()
                    .recordTime(monthly.getRecordTime())
                    .time(monthly.getNow())
                    .workCenterId(workCenterId)
                    .workCenterName(workCenterName)
                    .finishOrderCount(finishOrderCount)
                    .noDelayFinishOrderCount(noDelayFinishOrderCount)
                    .delayFinishOrderCount(finishOrderCount - noDelayFinishOrderCount)
                    .materialItemCount(materialItemCount)
                    .produceQuantity(produceQuantity)
                    .unqualifiedQuantity(unqualifiedQuantity)
                    .directAccessQuantity(directAccessQuantity)
                    .build();
        }).collect(Collectors.toList());

        metricsWorkOrderSummaryMonthlyService.saveOrUpdateBatchByUnique(results);
        targetAlarmService.triggerAlarmInner(targetModel, results);
    }
}
