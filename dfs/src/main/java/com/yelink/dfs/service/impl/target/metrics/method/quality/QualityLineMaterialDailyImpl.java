package com.yelink.dfs.service.impl.target.metrics.method.quality;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderDayCountEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsQualityLineMaterialDailyEntity;
import com.yelink.dfs.event.WorkOrderDayCountDeleteEvent;
import com.yelink.dfs.event.WorkOrderDayCountRelateDeleteEvent;
import com.yelink.dfs.event.WorkOrderDayCountRelateUpdateEvent;
import com.yelink.dfs.event.WorkOrderDayCountUpdateEvent;
import com.yelink.dfs.event.listener.WorkOrderDayCountListener;
import com.yelink.dfs.event.listener.WorkOrderDayCountRelateListener;
import com.yelink.dfs.metrics.service.CommonMetricsService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.order.RecordWorkOrderDayCountService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.target.metrics.MetricsQualityLineMaterialDailyService;
import com.yelink.dfscommon.constant.Constant;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 每日质量： 产线产品
 * @author shiqidi
 */
@Slf4j
@Service("qualityLineMaterialDaily")
public class QualityLineMaterialDailyImpl extends AbstractMethodServiceImpl implements WorkOrderDayCountListener, WorkOrderDayCountRelateListener {

    @Resource
    private RecordWorkOrderDayCountService recordWorkOrderDayCountService;

    @Resource
    private MetricsQualityLineMaterialDailyService metricsQualityLineMaterialDailyService;

    @Resource
    private WorkOrderService workOrderService;

    @Resource
    private DictService dictService;

    @Resource
    private MaterialService materialService;
    @Resource
    private GridService gridService;
    @Resource
    private CommonMetricsService commonMetricsService;

    @Override
    public void deal(TargetModelEntity entity) {
        // 记录日期
        Date recordDate = dictService.getRecordDate(new Date());
        List<MetricsQualityLineMaterialDailyEntity> results = dealData(recordDate);
        targetAlarmService.triggerAlarmInner(entity, results);
    }

    private List<MetricsQualityLineMaterialDailyEntity> dealData(Date recordDate) {
        // 查所有工单的每日统计
        List<RecordWorkOrderDayCountEntity> dayCounts = recordWorkOrderDayCountService.list(Wrappers.lambdaQuery(RecordWorkOrderDayCountEntity.class)
                .eq(RecordWorkOrderDayCountEntity::getTime, recordDate)
        );
        if(CollUtil.isEmpty(dayCounts)) {
            return Collections.emptyList();
        }
        // 工单每日统计Map
        Map<String, RecordWorkOrderDayCountEntity> dayCountMap = dayCounts.stream().collect(Collectors.toMap(RecordWorkOrderDayCountEntity::getWorkOrderNumber, Function.identity(), (v1, v2) -> v1));
        // 工单号集合
        List<String> allWorkOrderNumbers = dayCounts.stream().map(RecordWorkOrderDayCountEntity::getWorkOrderNumber).collect(Collectors.toList());

        // 查工单
        List<WorkOrderEntity> workOrderEntities = workOrderService.lambdaQuery()
                .in(WorkOrderEntity::getWorkOrderNumber, allWorkOrderNumbers)
                .list();
        if(CollUtil.isEmpty(workOrderEntities)) {
            return Collections.emptyList();
        }
        // 产线-工单 Map
        Map<Integer, WorkOrderEntity> lineIdWorkOrderMap = workOrderEntities.stream().collect(Collectors.toMap(WorkOrderEntity::getLineId, Function.identity(), (v1, v2) -> v1));
        // 物料编码-物料 Map
        List<String> materialCodes = workOrderEntities.stream().map(WorkOrderEntity::getMaterialCode).collect(Collectors.toList());
        List<MaterialEntity> materialEntities = materialService.lambdaQuery()
                .in(MaterialEntity::getCode, materialCodes)
                .list();
        Map<String, MaterialEntity> materialCodeMap = materialEntities.stream().collect(Collectors.toMap(MaterialEntity::getCode, Function.identity(), (v1, v2) -> v1));

        // 按 [产线 ; 物料]: 工单号集合 分组
        Map<String, List<String>> materialWorkOrderNumbersMap = workOrderEntities.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getLineId() + Constant.SEMICOLON + e.getMaterialCode(),
                        Collectors.mapping(WorkOrderEntity::getWorkOrderNumber, Collectors.toList())
                ));
        // 车间
        Map<Integer, GridEntity> lindIdGridMap = gridService.getLindIdGridMap(lineIdWorkOrderMap.keySet());

        // 并归数据
        List<MetricsQualityLineMaterialDailyEntity> results = new ArrayList<>();
        for(Map.Entry<String, List<String>> entry: materialWorkOrderNumbersMap.entrySet()) {
            String uniKey = entry.getKey();
            List<String> workOrderNumbers = entry.getValue();
            // 求分组内 各个工单的不良数总和
            double sum = workOrderNumbers.stream().mapToDouble(workOrderNumber -> {
                RecordWorkOrderDayCountEntity dayCount = dayCountMap.get(workOrderNumber);
                return Optional.ofNullable(dayCount).map(RecordWorkOrderDayCountEntity::getUnqualified).orElse(0d);
            }).sum();
            // 统计数据
            try {
                String[] split = uniKey.split(Constant.SEMICOLON);
                String lindIdStr = split[0];
                Integer lindId = StringUtils.isNumeric(lindIdStr)? Integer.valueOf(lindIdStr) : null;
                String materialCodeStr = split[1];
                String materialCode = !"null".equals(materialCodeStr)? materialCodeStr: null;
                GridEntity grid = lindIdGridMap.get(lindId);
                MetricsQualityLineMaterialDailyEntity result = MetricsQualityLineMaterialDailyEntity.builder()
                        .lineId(lindId)
                        .lineName(Optional.ofNullable(lineIdWorkOrderMap.get(lindId)).map(WorkOrderEntity::getLineName).orElse(null))
                        .gid(Optional.ofNullable(grid).map(GridEntity::getGid).orElse(null))
                        .gname(Optional.ofNullable(grid).map(GridEntity::getGname).orElse(null))
                        .materialCode(materialCode)
                        .materialName(Optional.ofNullable(materialCodeMap.get(materialCode)).map(MaterialEntity::getName).orElse(null))
                        .unqualifiedQuantity(sum)
                        .time(new Date())
                        .recordDate(recordDate)
                        .build();
                results.add(result);
            }catch (Exception e) {
                log.error("[产线产品]质量每日统计:遇到错误！{}", e.getMessage());

            }
        }
        if(CollUtil.isNotEmpty(results)) {
            commonMetricsService.setMaterialAttrForce(results);
            metricsQualityLineMaterialDailyService.saveOrUpdateBatchByUnique(results);
        }
        return results;

    }

    private void dealListener(List<Date> recordDates, String logInfo) {
        if(noExists()) {
            return;
        }
        Date nowRecordDate = dictService.getRecordDate(new Date());
        log.info("[每日质量：产线产品]: 监听到{}", logInfo);
        for(Date recordDate: recordDates) {
            // 不是今天的才更新
            if(!nowRecordDate.equals(recordDate)) {
                dealData(dictService.getBeginTimeByReportDate(recordDate));
            }
        }
    }
    @Override
    public void dayCountUpdateListener(WorkOrderDayCountUpdateEvent event) {
        dealListener(event.getChangeProp(RecordWorkOrderDayCountEntity::getTime), "dayCount发生更新");
    }

    @Override
    public void dayCountDeleteListener(WorkOrderDayCountDeleteEvent event) {
        dealListener(event.getChangeProp(RecordWorkOrderDayCountEntity::getTime), "dayCount发生删除");
    }

    @Override
    public void workOrderDayCountRelateUpdateListener(WorkOrderDayCountRelateUpdateEvent event) {
        dealListener(event.getChangeProp(RecordWorkOrderDayCountEntity::getTime), "workOrder发生关联更新");
    }

    @Override
    public void WorkOrderDayCountRelateDeleteListener(WorkOrderDayCountRelateDeleteEvent event) {
        dealListener(event.getChangeProp(RecordWorkOrderDayCountEntity::getTime), "workOrder发生关联删除");

        // 删除对应产线+维度+日期 的数据
        List<RecordWorkOrderDayCountEntity> delRecords = event.getRecords();
        List<String> uniCodes = delRecords.stream().map(e -> MetricsQualityLineMaterialDailyEntity.builder()
                .lineId(e.getLineId())
                .materialCode(e.getMaterialCode())
                .recordDate(e.getTime())
                .build()
                .getUniCode()
        ).distinct().collect(Collectors.toList());
        int deleteCount = metricsQualityLineMaterialDailyService.removeByUniCodes(uniCodes);
        log.info("[每日质量：产线产品]: 关联删除了{}条", deleteCount);
    }

}
