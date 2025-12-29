package com.yelink.dfs.service.impl.target.metrics.method.maintain;

import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.code.MaintainTypeEnum;
import com.yelink.dfs.entity.code.CodeReportEntity;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsMaintainMonthlyEntity;
import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfs.service.code.CodeReportService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.maintain.MaintainRecordService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.target.metrics.MetricsMaintainMonthlyService;
import com.yelink.dfs.service.target.record.ReportLineService;
import com.yelink.dfscommon.utils.NullableDouble;
import com.yelink.metrics.api.time.MonthlyVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 维修-每月统计
 * @author idea
 */
@Slf4j
@Service("maintainMonthly")
public class MaintainMonthly extends AbstractMethodServiceImpl {
    @Resource
    private GridService gridService;
    @Resource
    private MaintainRecordService maintainRecordService;
    @Resource
    private MetricsMaintainMonthlyService metricsMaintainMonthlyService;
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private ReportLineService reportLineService;
    @Resource
    private CodeReportService codeReportService;


    @Override
    public void deal(TargetModelEntity entity) {
        MonthlyVO monthly = this.getMonthlyVO();
        // 查报工的
        List<ReportLineEntity> allReportLines = reportLineService.lambdaQuery()
                .ge(ReportLineEntity::getReportTime, monthly.getStartTime())
                .le(ReportLineEntity::getReportTime, monthly.getEndTime())
                .gt(ReportLineEntity::getUnqualified, 0)
                .list();
        // 查维修记录
        List<MaintainRecordEntity> allMaintainRecords = maintainRecordService.lambdaQuery()
                .ge(MaintainRecordEntity::getCreateTime, monthly.getStartTime())
                .le(MaintainRecordEntity::getCreateTime, monthly.getEndTime())
                .list();
        // 扫码不良
        List<CodeReportEntity> allCodeReports = codeReportService.lambdaQuery()
                .eq(CodeReportEntity::getIsUnqualified, true)
                .ge(CodeReportEntity::getReportTime, monthly.getStartTime())
                .lt(CodeReportEntity::getReportTime, monthly.getEndTime())
                .isNotNull(CodeReportEntity::getRelationNumber)
                .list();
        // 找出所有工单
        List<String> workOrderNumbers = Stream.of(
                allReportLines.stream().map(ReportLineEntity::getWorkOrder).collect(Collectors.toList()),
                allMaintainRecords.stream().map(MaintainRecordEntity::getWorkOrder).collect(Collectors.toList()),
                allCodeReports.stream().map(CodeReportEntity::getRelationNumber).collect(Collectors.toList())
        ).flatMap(Collection::stream).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if(workOrderNumbers.isEmpty()) {
            return;
        }
        List<WorkOrderEntity> allWorkOrders = workOrderService.simpleList(workOrderNumbers);
        // 找工单下的车间
        Map<String, GridEntity> workOrderNumberGridMap = gridService.getWorkOrderNumberGridMap(allWorkOrders);

        // 按工作中心分组
        Map<Integer, List<WorkOrderEntity>> workCenterIdWorkOrderGroup = allWorkOrders.stream().filter(e -> e.getWorkCenterId() != null).collect(Collectors.groupingBy(WorkOrderEntity::getWorkCenterId));
        List<MetricsMaintainMonthlyEntity> results = workCenterIdWorkOrderGroup.values().stream().map(workOrders -> {
            WorkOrderEntity baseOrder = workOrders.get(0);
            Integer workCenterId = baseOrder.getWorkCenterId();
            String workCenterName = baseOrder.getWorkCenterName();
            Set<String> workOrderNumberSet = workOrders.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toSet());
            // 车间名列表
            String gridNames = workOrders.stream().map(e -> workOrderNumberGridMap.get(e.getWorkOrderNumber())).filter(Objects::nonNull).map(GridEntity::getGname).distinct().collect(Collectors.joining(Constant.SEP));
            // 过滤出当前分组的工单集
            // 报工的
            double reportUnqualified = allReportLines.stream().filter(e -> workOrderNumberSet.contains(e.getWorkOrder())).mapToDouble(ReportLineEntity::getUnqualified).sum();
            // 维修的
            List<MaintainRecordEntity> maintainRecords = allMaintainRecords.stream().filter(e -> workOrderNumberSet.contains(e.getWorkOrder())).collect(Collectors.toList());
            //   维修流水码
            Set<String> maintainBarCodeSet = maintainRecords.stream().map(MaintainRecordEntity::getBarCode).collect(Collectors.toSet());
            // 不良的扫码记录： 需要扣除有维修过的 去重
            long codeReportUnqualified = allCodeReports.stream().filter(e -> workOrderNumberSet.contains(e.getRelationNumber()) && maintainBarCodeSet.contains(e.getProductFlowCode()))
                    .map(CodeReportEntity::getProductFlowCode).distinct().count();
            // 根据流水码去重
            double maintainCount = maintainRecords.stream().map(MaintainRecordEntity::getBarCode).distinct().count();
            // 报废数
            double scrapCount = maintainRecords.stream()
                    .filter(e -> MaintainTypeEnum.SCRAP.getCode().equals(e.getMaintainResultType()))
                    .map(MaintainRecordEntity::getBarCode)
                    .distinct()
                    .count();
            // 其他的均为成功的
            double finishCount = maintainCount - scrapCount;
            return MetricsMaintainMonthlyEntity.builder()
                    .workCenterId(workCenterId)
                    .workCenterName(workCenterName)
                    .gridNames(gridNames)
                    .unqualifiedToRepairedQuantity(reportUnqualified + codeReportUnqualified)
                    .scrapQuantity(scrapCount)
                    .finishQuantity(finishCount)
                    .successRate(NullableDouble.of(finishCount).div(maintainCount).cal())
                    .recordTime(monthly.getRecordTime())
                    .time(monthly.getNow())
                    .build();
        }).collect(Collectors.toList());

        if(!results.isEmpty()) {
            metricsMaintainMonthlyService.saveOrUpdateBatchByUnique(results);
            targetAlarmService.triggerAlarmInner(entity, results);
        }
    }
}
