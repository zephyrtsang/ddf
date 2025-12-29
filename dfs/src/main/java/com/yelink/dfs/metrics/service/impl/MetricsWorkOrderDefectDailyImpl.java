package com.yelink.dfs.metrics.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.constant.defect.DefectTypeDictEnum;
import com.yelink.dfs.entity.defect.DefectDefineEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.ShowExtraNameDTO;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.metrics.entity.MetricsWorkOrderDefectDailyEntity;
import com.yelink.dfs.metrics.mapper.MetricsWorkOrderDefectDailyMapper;
import com.yelink.dfs.metrics.service.CommonMetricsService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.defect.DefectDefineService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.metrics.api.MetricsApi;
import com.yelink.metrics.api.time.DailyVO;
import com.yelink.metrics.core.domain.TargetModel;
import com.yelink.metrics.core.service.BaseMetricsService;
import com.yelink.metrics.core.service.BaseMetricsServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * @author idea
 */
@Slf4j
@Service
public class MetricsWorkOrderDefectDailyImpl extends BaseMetricsServiceImpl<MetricsWorkOrderDefectDailyMapper, MetricsWorkOrderDefectDailyEntity> implements BaseMetricsService<MetricsWorkOrderDefectDailyEntity> {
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
    @Resource
    private CommonMetricsService commonMetricsService;
    @Resource
    private GridService gridService;

    @Override
    public List<MetricsWorkOrderDefectDailyEntity> deal(TargetModel targetModel) {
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
        Map<String, WorkOrderEntity> workOrderNumberMap = allWorkOrders.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, Function.identity()));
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
        // 车间
        List<Integer> lineIds = allWorkOrders.stream().map(WorkOrderEntity::getLineId).distinct().filter(Objects::nonNull).collect(Collectors.toList());
        Map<Integer, GridEntity> lindIdGridMap = gridService.getLindIdGridMap(lineIds);

        // 构建数据
        List<MetricsWorkOrderDefectDailyEntity> results = new ArrayList<>();
        Map<String, List<RecordWorkOrderUnqualifiedEntity>> orderDefectRecordGroup = allDefectRecords.stream().collect(Collectors.groupingBy(RecordWorkOrderUnqualifiedEntity::getWorkOrderNumber));
        for (Map.Entry<String, List<RecordWorkOrderUnqualifiedEntity>> orderEntry : orderDefectRecordGroup.entrySet()) {
            String workOrderNumber = orderEntry.getKey();
            WorkOrderEntity workOrder = workOrderNumberMap.get(workOrderNumber);
            if (workOrder == null) {
                continue;
            }
            List<RecordWorkOrderUnqualifiedEntity> orderGroupRecords = orderEntry.getValue();
            // 找到该工序下所有工单对应的不良记录
            Map<Integer, List<RecordWorkOrderUnqualifiedEntity>> defectGroupMap =  orderGroupRecords.stream()
                    .collect(Collectors.groupingBy(RecordWorkOrderUnqualifiedEntity::getDefectId));
            for (Map.Entry<Integer, List<RecordWorkOrderUnqualifiedEntity>> defectEntry : defectGroupMap.entrySet()) {
                Integer defectId = defectEntry.getKey();
                DefectDefineEntity defect = defectIdMap.get(defectId);
                if(defect == null) {
                    log.warn("【不良项每日统计（按工单）】不良id:{}找不到实例，本次跳过", defectId);
                    continue;
                }
                String defectTypeCode = defect.getDefectType();
                DictEntity defectType = defectTypeCodeMap.get(defectTypeCode);
                if(defectType == null) {
                    log.warn("【不良项每日统计（按工单）】不良名称:{}找不到类型字典，本次跳过", defect.getDefectName());
                    continue;
                }
                // 车间
                GridEntity grid = lindIdGridMap.get(workOrder.getLineId());
                // 工序名称
                String craftProcedureName = null;
                List<CraftProcedureEntity> craftProcedures = workOrder.getCraftProcedureEntities();
                if(CollUtil.isNotEmpty(craftProcedures)) {
                    craftProcedureName = craftProcedures.size() > 1? "ALL" : workOrder.getProcedureName();
                }

                MetricsWorkOrderDefectDailyEntity result = MetricsWorkOrderDefectDailyEntity.builder()
                        // 粒度
                        .recordTime(daily.getRecordTime())
                        .workOrderNumber(workOrderNumber)
                        .defectCode(defect.getDefectCode())
                        // --- 一些属性
                        .defectName(defect.getDefectName())
                        .defectTypeCode(defectType.getCode())
                        .defectTypeName(defectType.getName())
                        .materialCode(workOrder.getMaterialCode())
                        .productOrderNumber(workOrder.getProductOrderNumber())
                        .workCenterId(workOrder.getWorkCenterId())
                        .workCenterName(workOrder.getWorkCenterName())
                        .lineId(workOrder.getLineId())
                        .lineName(workOrder.getLineName())
                        .gid(Optional.ofNullable(grid).map(GridEntity::getGid).orElse(null))
                        .gname(Optional.ofNullable(grid).map(GridEntity::getGname).orElse(null))
                        // --- 指标
                        .defectCount(defectEntry.getValue().stream().map(RecordWorkOrderUnqualifiedEntity::getDefectCount).filter(Objects::nonNull).reduce(Double::sum).orElse(0d))
                        .craftProcedureName(craftProcedureName)
                        .build();
                results.add(result);
            }
        }
        // 物料的
        commonMetricsService.setMaterialAttr(results);
        return results;
    }


}
