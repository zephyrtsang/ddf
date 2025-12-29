package com.yelink.dfs.service.impl.target.metrics.method.line;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.constant.defect.DefectTypeDictEnum;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsLineMaterialDefectDailyEntity;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.target.metrics.MetricsLineMaterialDefectDailyService;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 产线物料每日不良项统计
 * @author shiqidi
 */
@Slf4j
@Service("lineMaterialDefectDaily")
public class LineMaterialDefectDailyImpl extends AbstractMethodServiceImpl {

    @Resource
    private RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService;
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private MetricsLineMaterialDefectDailyService metricsLineMaterialDefectDailyService;
    @Resource
    private DictService dictService;
    @Resource
    private MaterialService materialService;
    @Resource
    private ProductionLineService lineService;


    @Override
    public void deal(TargetModelEntity entity) {
        // 获取时间
        Date now = new Date();
        Date recordDate = dictService.getRecordDate(now);
        Date startTime = dictService.getDayOutputBeginTime(now);
        Date endTime = DateUtil.addDate(startTime, 1);

        List<RecordWorkOrderUnqualifiedEntity> unqualifiedRecords = recordWorkOrderUnqualifiedService.lambdaQuery()
                .ge(RecordWorkOrderUnqualifiedEntity::getCreateDate, startTime)
                .lt(RecordWorkOrderUnqualifiedEntity::getCreateDate, endTime)
                .list();

        if(CollUtil.isEmpty(unqualifiedRecords)) {
            return;
        }
        // 工单
        List<String> workOrderNumbers = unqualifiedRecords.stream().map(RecordWorkOrderUnqualifiedEntity::getWorkOrderNumber).collect(Collectors.toList());
        List<WorkOrderEntity> workOrders = workOrderService.simpleList(workOrderNumbers);
        Map<String, Integer> workOrderLineMap = workOrders.stream().filter(e -> e.getLineId() != null)
                .collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, WorkOrderEntity::getLineId, (v1, v2) -> v1));
        // 过滤掉没有产线的, 并赋予产线值
        List<RecordWorkOrderUnqualifiedEntity> lineUnqualifiedRecords = unqualifiedRecords.stream().filter(e -> {
            Integer lineId = workOrderLineMap.get(e.getWorkOrderNumber());
            e.setLineId(lineId);
            return lineId != null;
        }).collect(Collectors.toList());
        if(CollUtil.isEmpty(lineUnqualifiedRecords)) {
            return;
        }

        // 物料信息
        List<String> materialCodes = lineUnqualifiedRecords.stream().map(RecordWorkOrderUnqualifiedEntity::getMaterialCode).collect(Collectors.toList());
        Map<String, String> materialCodeNameMap = materialService.getMaterialCodeNameMap(materialCodes);
        // 不良类类型
        List<String> defectTypeCodes = lineUnqualifiedRecords.stream().map(RecordWorkOrderUnqualifiedEntity::getDefectType).collect(Collectors.toList());
        List<DictEntity> defectTypes = CollUtil.isEmpty(defectTypeCodes)? Collections.emptyList() : dictService.lambdaQuery()
                .eq(DictEntity::getType, DefectTypeDictEnum.DEFECT_TYPE.getCode())
                .in(DictEntity::getCode, defectTypeCodes)
                .list();
        Map<String, String> defectTypeNameCodeMap = defectTypes.stream().filter(e -> e.getName() != null)
                .collect(Collectors.toMap(DictEntity::getCode, DictEntity::getName, (v1, v2) -> v1));
        // 产线
        List<Integer> lineIds = lineUnqualifiedRecords.stream().map(RecordWorkOrderUnqualifiedEntity::getLineId).distinct().collect(Collectors.toList());
        Map<Integer, String> lineIdNameMap = lineService.getIdNameMap(lineIds);

        // 产线 + 按物料 + 不良项 + 日期 分组
        Map<String, List<RecordWorkOrderUnqualifiedEntity>> groups = lineUnqualifiedRecords.stream().collect(Collectors.groupingBy(RecordWorkOrderUnqualifiedEntity::materialDefectDailyCode));
        List<MetricsLineMaterialDefectDailyEntity> results = groups.values().stream().map(records -> {
            RecordWorkOrderUnqualifiedEntity record = records.get(0);
            return MetricsLineMaterialDefectDailyEntity.builder()
                    .lineId(record.getLineId())
                    .lineName(lineIdNameMap.get(record.getLineId()))
                    .materialCode(record.getMaterialCode())
                    .materialName(materialCodeNameMap.get(record.getMaterialCode()))
                    .defectId(record.getDefectId())
                    .defectName(record.getAbnormalName())
                    .defectTypeCode(record.getDefectType())
                    .defectTypeName(defectTypeNameCodeMap.get(record.getDefectType()))
                    .recordDate(recordDate)
                    .unqualifiedRecordItemQuantity((double) records.size())
                    .time(now)
                    .build();
        }).collect(Collectors.toList());
        if(CollUtil.isNotEmpty(results)) {
            metricsLineMaterialDefectDailyService.saveOrUpdateBatchByUnique(results);
            targetAlarmService.triggerAlarmInner(entity, results);
        }
    }

}
