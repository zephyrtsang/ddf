package com.yelink.dfs.metrics.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.constant.defect.DefectTypeDictEnum;
import com.yelink.dfs.entity.defect.DefectDefineEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.ShowExtraNameDTO;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.metrics.entity.MetricsProcedureDefectDailyEntity;
import com.yelink.dfs.metrics.mapper.MetricsProcedureDefectDailyMapper;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.defect.DefectDefineService;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.metrics.api.MetricsApi;
import com.yelink.metrics.api.time.DailyVO;
import com.yelink.metrics.core.domain.TargetModel;
import com.yelink.metrics.core.service.BaseMetricsService;
import com.yelink.metrics.core.service.BaseMetricsServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * @author idea
 */
@Slf4j
@Service
public class MetricsProcedureDefectDailyServiceImpl extends BaseMetricsServiceImpl<MetricsProcedureDefectDailyMapper, MetricsProcedureDefectDailyEntity> implements BaseMetricsService<MetricsProcedureDefectDailyEntity> {

    @Resource
    private MetricsApi metricsApi;
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService;
    @Resource
    private DefectDefineService defectDefineService;
    @Resource
    private DictService dictService;



    @Override
    public List<MetricsProcedureDefectDailyEntity> deal(TargetModel targetModel) {
        DailyVO daily = metricsApi.getDaily();
        List<RecordWorkOrderUnqualifiedEntity> allDefectRecords = recordWorkOrderUnqualifiedService.lambdaQuery()
                .eq(RecordWorkOrderUnqualifiedEntity::getRecordDate, daily.getRecordTime())
                .isNotNull(RecordWorkOrderUnqualifiedEntity::getDefectId)
                .list();
        if(CollUtil.isEmpty(allDefectRecords)) {
            return Collections.emptyList();
        }
        List<String> allWorkOrderNumbers = allDefectRecords.stream().map(RecordWorkOrderUnqualifiedEntity::getWorkOrderNumber).distinct().collect(Collectors.toList());
        // 工单
        List<WorkOrderEntity> allWorkOrders = workOrderService.simpleList(allWorkOrderNumbers);
        workOrderService.showWorkOrdersExtraName(allWorkOrders, ShowExtraNameDTO.builder().procedure(true).build());
        // 构建工序 : 工单集合 map
        Map<String, Set<String>> procedureWorkOrderGroup = new HashMap<>(16);
        for (WorkOrderEntity workOrder : allWorkOrders) {
            List<CraftProcedureEntity> craftProcedures = workOrder.getCraftProcedureEntities();
            if(craftProcedures == null) {
                log.debug("【质量每日统计-按工序&不良】工单：{}不存在工序, 该记录不入统计", workOrder.getWorkOrderNumber());
                continue;
            }
            for (CraftProcedureEntity craftProcedure : craftProcedures) {
                Set<String> tempWorkOrders = procedureWorkOrderGroup.get(craftProcedure.getProcedureName());
                if(tempWorkOrders == null) {
                    tempWorkOrders = new HashSet<>();
                    tempWorkOrders.add(workOrder.getWorkOrderNumber());
                    procedureWorkOrderGroup.put(craftProcedure.getProcedureName(), tempWorkOrders);
                }else {
                    tempWorkOrders.add(workOrder.getWorkOrderNumber());
                }
            }
        }
        // 不良相关信息
        // 不良定义
        List<Integer> defectIds = allDefectRecords.stream().map(RecordWorkOrderUnqualifiedEntity::getDefectId).distinct().collect(Collectors.toList());
        List<DefectDefineEntity> defects = defectDefineService.listByIds(defectIds);
        Map<Integer, DefectDefineEntity> defectIdMap = defects.stream().collect(Collectors.toMap(DefectDefineEntity::getDefectId, Function.identity()));
        // 不良类型
        List<String> defectTypeCodes = allDefectRecords.stream().map(RecordWorkOrderUnqualifiedEntity::getDefectType).distinct().collect(Collectors.toList());
        List<DictEntity> defectTypes = dictService.lambdaQuery()
                .eq(DictEntity::getType, DefectTypeDictEnum.DEFECT_TYPE.getCode())
                .in(DictEntity::getCode, defectTypeCodes)
                .list();
        Map<String, DictEntity> defectTypeCodeMap = defectTypes.stream().collect(Collectors.toMap(DictEntity::getCode, Function.identity()));

        // 构建数据
        List<MetricsProcedureDefectDailyEntity> results = new ArrayList<>();
        // 工序
        for (Map.Entry<String, Set<String>> procedureEntry : procedureWorkOrderGroup.entrySet()) {
            String procedureName = procedureEntry.getKey();
            Set<String> workOrderNumbers = procedureEntry.getValue();
            // 找到该工序下所有工单对应的不良记录
            Map<Integer, Long> defectCountMap = allDefectRecords.stream()
                    .filter(e -> workOrderNumbers.contains(e.getWorkOrderNumber()))
                    .collect(Collectors.groupingBy(RecordWorkOrderUnqualifiedEntity::getDefectId, Collectors.counting()));
            for (Map.Entry<Integer, Long> defectEntry : defectCountMap.entrySet()) {
                Integer defectId = defectEntry.getKey();
                DefectDefineEntity defect = defectIdMap.get(defectId);
                if(defect == null) {
                    log.warn("【质量每日统计-按工序&不良】不良id:{}找不到实例，本次跳过", defectId);
                    continue;
                }
                String defectTypeCode = defect.getDefectType();
                DictEntity defectType = defectTypeCodeMap.get(defectTypeCode);
                if(defectType == null) {
                    log.warn("【质量每日统计-按工序&不良】不良名称:{}找不到类型字典，本次跳过", defect.getDefectName());
                    continue;
                }
                MetricsProcedureDefectDailyEntity result = MetricsProcedureDefectDailyEntity.builder()
                        .recordTime(daily.getRecordTime())
                        .procedureName(procedureName)
                        .defectCode(defect.getDefectCode())
                        .defectName(defect.getDefectName())
                        .defectTypeCode(defectType.getCode())
                        .defectTypeName(defectType.getName())
                        .defectCount(defectEntry.getValue().intValue())
                        .build();
                results.add(result);
            }
        }
        return results;
    }
}
