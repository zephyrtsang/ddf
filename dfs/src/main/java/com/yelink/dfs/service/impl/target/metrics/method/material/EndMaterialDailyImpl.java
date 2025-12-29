package com.yelink.dfs.service.impl.target.metrics.method.material;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.order.RecordWorkOrderDayCountEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.reporter.dto.CodeReportAccessDTO;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsEndMaterialDailyEntity;
import com.yelink.dfs.event.WorkOrderDayCountDeleteEvent;
import com.yelink.dfs.event.WorkOrderDayCountRelateDeleteEvent;
import com.yelink.dfs.event.WorkOrderDayCountRelateUpdateEvent;
import com.yelink.dfs.event.WorkOrderDayCountUpdateEvent;
import com.yelink.dfs.event.listener.WorkOrderDayCountListener;
import com.yelink.dfs.event.listener.WorkOrderDayCountRelateListener;
import com.yelink.dfs.service.code.CodeReportService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.order.RecordWorkOrderDayCountService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.target.metrics.MetricsEndMaterialDailyService;
import com.yelink.dfs.service.target.record.RecordWorkOrderStateService;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.NullableDouble;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 产成品： 日统计
 * @author shiqidi
 */
@Slf4j
@Service("endMaterialDaily")
public class EndMaterialDailyImpl extends AbstractMethodServiceImpl implements WorkOrderDayCountListener, WorkOrderDayCountRelateListener {
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private RecordWorkOrderStateService recordWorkOrderStateService;
    @Resource
    private RecordWorkOrderDayCountService recordWorkOrderDayCountService;
    @Resource
    private DictService dictService;
    @Resource
    private MetricsEndMaterialDailyService metricsEndMaterialDailyService;
    @Resource
    private MaterialService materialService;
    @Resource
    private CodeReportService codeReportService;

    @Override
    public void deal(TargetModelEntity entity) {
        Date recordDate = dictService.getRecordDate(new Date());
        List<WorkOrderEntity> originWorkOrders = workOrderService.lambdaQuery().in(WorkOrderEntity::getState,
                WorkOrderStateEnum.INVESTMENT.getCode(),
                WorkOrderStateEnum.HANG_UP.getCode(),
                WorkOrderStateEnum.FINISHED.getCode(),
                WorkOrderStateEnum.CLOSED.getCode()
        ).list();
        List<MetricsEndMaterialDailyEntity> results = dealDate(recordDate, originWorkOrders);
        targetAlarmService.triggerAlarmInner(entity, results);
    }

    private List<MetricsEndMaterialDailyEntity> dealDate(Date recordDate, List<WorkOrderEntity> originWorkOrders) {
        // 产成品 工单有关联订单的 -> 需要是最后一道工序的
        List<WorkOrderEntity> allWorkOrders = workOrderService.filterLastProcedureWorkOrders(originWorkOrders);
        if(CollUtil.isEmpty(allWorkOrders)) {
            log.info("[产成品： 日统计]当前没有产成品工单");
            return Collections.emptyList();
        }
        Date startTime = dictService.getDayOutputBeginTime(recordDate);
        Date endTime = DateUtil.addDate(startTime, 1);
        // 求每日的数据
        List<String> allWorkOrderNumbers = allWorkOrders.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
        List<RecordWorkOrderDayCountEntity> allDayCounts = CollUtil.isNotEmpty(allWorkOrderNumbers)?
                recordWorkOrderDayCountService.lambdaQuery()
                    .in(RecordWorkOrderDayCountEntity::getWorkOrderNumber, allWorkOrderNumbers)
                    .eq(RecordWorkOrderDayCountEntity::getTime, recordDate)
                    .list() :
                Collections.emptyList();
        // 工单号：物料行 Map
        Map<String, String> workOrderNumberMaterialCodeMap = allWorkOrders.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, WorkOrderEntity::getMaterialCode, (v1, v2) -> v1));
        // 扫码相关
        Map<String, Integer> directAccessMap = codeReportService.accessQuantityMap(CodeReportAccessDTO.builder()
                .isFirstUnqualified(false)
                .relationNumbers(allWorkOrderNumbers)
                .reportTimeDown(startTime)
                .reportTimeUp(endTime)
                .build()
        );
        Map<String, Integer> accessMap = codeReportService.accessQuantityMap(CodeReportAccessDTO.builder()
                .relationNumbers(allWorkOrderNumbers)
                .reportTimeDown(startTime)
                .reportTimeUp(endTime)
                .build()
        );
        Map<String, Double> materialDirectAccessMap = directAccessMap.entrySet().stream().collect(Collectors.groupingBy(entry -> {
                    String materialCode = workOrderNumberMaterialCodeMap.get(entry.getKey());
                    return StringUtils.isNotEmpty(materialCode) ? materialCode : Constant.NULL;
                },
                Collectors.summingDouble(Map.Entry::getValue)
        ));
        Map<String, Double> materialAccessMap = accessMap.entrySet().stream().collect(Collectors.groupingBy(entry -> {
                    String materialCode = workOrderNumberMaterialCodeMap.get(entry.getKey());
                    return StringUtils.isNotEmpty(materialCode) ? materialCode : Constant.NULL;
                },
                Collectors.summingDouble(Map.Entry::getValue)
        ));
        // 每日工单的工时
        Map<String, Double> workOrderNumberWorkingHourMap = recordWorkOrderStateService.calWorkingHourDaily(allWorkOrders, recordDate);

        // 工单按照物料分组
        Map<String, List<WorkOrderEntity>> materialWorkOrdersMap = allWorkOrders.stream().collect(Collectors.groupingBy(WorkOrderEntity::getMaterialCode));
        Map<String, String> materialCodeNameMap = materialService.getMaterialCodeNameMap(materialWorkOrdersMap.keySet());
        List<MetricsEndMaterialDailyEntity> results = materialWorkOrdersMap.entrySet().stream().map(entry -> {
            String materialCode = entry.getKey();
            List<WorkOrderEntity> workOrders = entry.getValue();
            // 工单集合
            Set<String> workOrderSet = workOrders.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toSet());
            List<RecordWorkOrderDayCountEntity> dayCounts = allDayCounts.stream().filter(e -> workOrderSet.contains(e.getWorkOrderNumber())).collect(Collectors.toList());
            double produceQuantity = dayCounts.stream().map(RecordWorkOrderDayCountEntity::getCount).reduce(Double::sum).orElse(0d);
            double unqualifiedQuantity = dayCounts.stream().map(RecordWorkOrderDayCountEntity::getUnqualified).reduce(Double::sum).orElse(0d);
            // 直通数 = 流水码标记为产出的 - (维修记录在此批流水码中且去重)
            double directAccessQuantity = materialDirectAccessMap.getOrDefault(materialCode, 0d);
            double accessQuantity = materialAccessMap.getOrDefault(materialCode, 0d);

            double workingHours = workOrderSet.stream().map(workOrderNumberWorkingHourMap::get).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
            return MetricsEndMaterialDailyEntity.builder()
                    .materialCode(materialCode)
                    .materialName(materialCodeNameMap.get(materialCode))
                    .recordDate(recordDate)
                    .produceQuantity(produceQuantity)
                    .unqualifiedQuantity(unqualifiedQuantity)
                    .directAccessQuantity(directAccessQuantity)
                    .qualifiedRate(NullableDouble.of(produceQuantity).div(produceQuantity + unqualifiedQuantity).cal())
                    .directAccessRate(NullableDouble.of(directAccessQuantity).div(accessQuantity).cal())
                    .perWorkingHours(NullableDouble.of(workingHours).div(produceQuantity).cal())
                    .workingHours(workingHours)
                    .time(new Date())
                    .build();
        }).collect(Collectors.toList());
        if(CollUtil.isNotEmpty(results)) {
            metricsEndMaterialDailyService.saveOrUpdateBatchByUnique(results, recordDate);
        }
        return results;
    }

    @Override
    public void dayCountUpdateListener(WorkOrderDayCountUpdateEvent event) {
        listenerHandler(event.getChangeProp(Function.identity()));
    }

    private void listenerHandler(List<RecordWorkOrderDayCountEntity> dayCounts) {
        Date recordDate = dictService.getRecordDate(new Date());
        // 不是在同一个区间的，避免频繁触发
        dayCounts = dayCounts.stream().filter(e -> !recordDate.equals(e.getTime())).collect(Collectors.toList());
        if(noExists() || CollUtil.isEmpty(dayCounts)) {
            return;
        }
        List<WorkOrderEntity> allWorkOrders = workOrderService.lambdaQuery()
                .in(WorkOrderEntity::getWorkOrderNumber, dayCounts.stream().map(RecordWorkOrderDayCountEntity::getWorkOrderNumber).collect(Collectors.toList()))
                .list();
        Map<Date, List<RecordWorkOrderDayCountEntity>> recordDateMaps = dayCounts.stream().collect(Collectors.groupingBy(RecordWorkOrderDayCountEntity::getTime));
        for(Map.Entry<Date, List<RecordWorkOrderDayCountEntity>> entry: recordDateMaps.entrySet()) {
            Set<String> workOrderNumberSet = entry.getValue().stream().map(RecordWorkOrderDayCountEntity::getWorkOrderNumber).collect(Collectors.toSet());
            List<WorkOrderEntity> workOrders = allWorkOrders.stream().filter(e -> workOrderNumberSet.contains(e.getWorkOrderNumber())).collect(Collectors.toList());
            dealDate(entry.getKey(), workOrders);
        }

    }

    @Override
    public void dayCountDeleteListener(WorkOrderDayCountDeleteEvent event) {
        listenerHandler(event.getChangeProp(Function.identity()));
    }

    @Override
    public void workOrderDayCountRelateUpdateListener(WorkOrderDayCountRelateUpdateEvent event) {
        listenerHandler(event.getChangeProp(Function.identity()));
    }

    @Override
    public void WorkOrderDayCountRelateDeleteListener(WorkOrderDayCountRelateDeleteEvent event) {
        listenerHandler(event.getChangeProp(Function.identity()));
    }
}
