package com.yelink.dfs.service.impl.target.metrics.method.quality;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.constant.defect.DefectTypeDictEnum;
import com.yelink.dfs.entity.defect.DefectDefineEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderDayCountEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsQualityLineMaterialDefectDailyEntity;
import com.yelink.dfs.event.WorkOrderDayCountDeleteEvent;
import com.yelink.dfs.event.WorkOrderDayCountRelateDeleteEvent;
import com.yelink.dfs.event.WorkOrderDayCountRelateUpdateEvent;
import com.yelink.dfs.event.WorkOrderDayCountUpdateEvent;
import com.yelink.dfs.event.listener.WorkOrderDayCountListener;
import com.yelink.dfs.event.listener.WorkOrderDayCountRelateListener;
import com.yelink.dfs.metrics.service.CommonMetricsService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.defect.DefectDefineService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.target.metrics.MetricsQualityLineMaterialDefectDailyService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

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
 * 每日质量： 产线产品不良
 * @author shiqidi
 */
@Service("qualityLineMaterialDefectDaily")
@Slf4j
public class QualityLineMaterialDefectDailyImpl extends AbstractMethodServiceImpl implements WorkOrderDayCountListener, WorkOrderDayCountRelateListener {
    @Resource
    private MetricsQualityLineMaterialDefectDailyService metricsQualityLineMaterialDefectDailyService;

    @Resource
    private RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService;

    @Resource
    private WorkOrderService workOrderService;

    @Resource
    private MaterialService materialService;

    @Resource
    private DefectDefineService defectDefineService;

    @Resource
    private DictService dictService;
    @Resource
    private GridService gridService;
    @Resource
    private CommonMetricsService commonMetricsService;
    @Override
    public void deal(TargetModelEntity entity) {
        // 记录日期
        Date recordDate = dictService.getRecordDate(new Date());
        List<MetricsQualityLineMaterialDefectDailyEntity> results = dealData(recordDate);
        targetAlarmService.triggerAlarmInner(entity, results);
    }

    private List<MetricsQualityLineMaterialDefectDailyEntity> dealData(Date recordDate) {
        // 当日的不合格记录 - 带不良类型的
        List<RecordWorkOrderUnqualifiedEntity> unqualifiedEntities = recordWorkOrderUnqualifiedService.lambdaQuery()
                .eq(RecordWorkOrderUnqualifiedEntity::getRecordDate, recordDate)
                .list();
        if(CollectionUtils.isEmpty(unqualifiedEntities)) {
            return Collections.emptyList();
        }
        List<String> workOrderNumbers = unqualifiedEntities.stream().map(RecordWorkOrderUnqualifiedEntity::getWorkOrderNumber).distinct().collect(Collectors.toList());
        List<String> materialCodes = unqualifiedEntities.stream().map(RecordWorkOrderUnqualifiedEntity::getMaterialCode).distinct().collect(Collectors.toList());
        List<Integer> defectIds = unqualifiedEntities.stream().map(RecordWorkOrderUnqualifiedEntity::getDefectId).distinct().collect(Collectors.toList());

        // 查工单 -> 获取产线
        List<WorkOrderEntity> workOrderEntities = workOrderService.lambdaQuery()
                .in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers)
                .list();
        if(CollUtil.isEmpty(workOrderEntities)) {
            return Collections.emptyList();
        }
        Map<String, WorkOrderEntity> workOrderNumberMap = workOrderEntities.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, Function.identity(), (v1, v2) -> v1));
        // 产线-工单 Map
        Map<Integer, WorkOrderEntity> lineIdWorkOrderMap = workOrderEntities.stream().collect(Collectors.toMap(WorkOrderEntity::getLineId, Function.identity(), (v1, v2) -> v1));

        // 物料编码-物料 Map
        List<MaterialEntity> materialEntities = materialService.lambdaQuery()
                .in(MaterialEntity::getCode, materialCodes)
                .list();
        Map<String, MaterialEntity> materialCodeMap = materialEntities.stream().collect(Collectors.toMap(MaterialEntity::getCode, Function.identity(), (v1, v2) -> v1));

        // 不良项id-不良项 Map
        List<DefectDefineEntity> defectDefineEntities = defectDefineService.lambdaQuery()
                .in(DefectDefineEntity::getDefectId, defectIds)
                .list();
        Map<Integer, DefectDefineEntity> defectIdMap = defectDefineEntities.stream().collect(Collectors.toMap(DefectDefineEntity::getDefectId, Function.identity(), (v1, v2) -> v1));


        // 按 [产线 ; 物料; 不良项]: 分组
        Map<String, List<RecordWorkOrderUnqualifiedEntity>> group = unqualifiedEntities.stream().collect(Collectors.groupingBy(e -> {
            String workOrderNumber = e.getWorkOrderNumber();
            Integer lindId = Optional.ofNullable(workOrderNumberMap.get(workOrderNumber)).map(WorkOrderEntity::getLineId).orElse(null);
            return lindId + Constant.SEMICOLON + e.getMaterialCode() + Constant.SEMICOLON + e.getDefectId();
        }));
        // 不良类型
        List<DictEntity> defectTypes = dictService.listByType(DefectTypeDictEnum.DEFECT_TYPE.getCode());
        Map<String, String> defectTypeCodeNameMap = defectTypes.stream().collect(Collectors.toMap(DictEntity::getCode, DictEntity::getName));
        // 车间
        Map<Integer, GridEntity> lindIdGridMap = gridService.getLindIdGridMap(lineIdWorkOrderMap.keySet());
        // 统计
        List<MetricsQualityLineMaterialDefectDailyEntity> results = new ArrayList<>();
        for(Map.Entry<String, List<RecordWorkOrderUnqualifiedEntity>> entry: group.entrySet()) {
            String uniKey = entry.getKey();
            List<RecordWorkOrderUnqualifiedEntity> groupList = entry.getValue();
            try {
                String[] split = uniKey.split(Constant.SEMICOLON);
                String lindIdStr = split[0];
                String materialCodeStr = split[1];
                String defectIdStr = split[2];
                // 分离参数
                Integer lindId = StringUtils.isNumeric(lindIdStr)? Integer.valueOf(lindIdStr) : null;
                String materialCode = !"null".equals(materialCodeStr)? materialCodeStr: null;
                Integer defectId = StringUtils.isNumeric(defectIdStr)? Integer.valueOf(defectIdStr) : null;
                GridEntity grid = lindIdGridMap.get(lindId);

                MetricsQualityLineMaterialDefectDailyEntity result = MetricsQualityLineMaterialDefectDailyEntity.builder()
                        .lineId(lindId)
                        .lineName(Optional.ofNullable(lineIdWorkOrderMap.get(lindId)).map(WorkOrderEntity::getLineName).orElse(null))
                        .gid(Optional.ofNullable(grid).map(GridEntity::getGid).orElse(null))
                        .gname(Optional.ofNullable(grid).map(GridEntity::getGname).orElse(null))
                        .materialCode(materialCode)
                        .materialName(Optional.ofNullable(materialCodeMap.get(materialCode)).map(MaterialEntity::getName).orElse(null))
                        .defectId(defectId)
                        .defectName(Optional.ofNullable(defectIdMap.get(defectId)).map(DefectDefineEntity::getDefectName).orElse(null))
                        .defectTypeCode(Optional.ofNullable(defectIdMap.get(defectId)).map(DefectDefineEntity::getDefectType).orElse(null))
                        .unqualifiedQuantity((double) groupList.size())
                        .time(new Date())
                        .recordDate(recordDate)
                        .build();
                result.setDefectTypeName(defectTypeCodeNameMap.get(result.getDefectTypeCode()));
                results.add(result);
            }catch (Exception e) {
                log.error("[每日质量: 产线产品不良]:遇到错误！{}", e.getMessage());
            }
        }
        if(CollUtil.isNotEmpty(results)) {
            commonMetricsService.setMaterialAttrForce(results);
            metricsQualityLineMaterialDefectDailyService.saveOrUpdateBatchByUnique(results);
        }
        return results;
    }

    private void dealListener(List<Date> recordDates, String logInfo) {
        if(noExists()) {
            return;
        }
        Date nowRecordDate = dictService.getRecordDate(new Date());
        log.info("[每日质量：产线产品不良]: 监听到{}", logInfo);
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

        LambdaQueryWrapper<MetricsQualityLineMaterialDefectDailyEntity> wrapper = new LambdaQueryWrapper<>();
        List<RecordWorkOrderDayCountEntity> delRecords = event.getRecords();
        // 没有defectId, 这里不用uniCode
        for(RecordWorkOrderDayCountEntity del: delRecords) {
            wrapper.or(w1 -> {
                w1.eq(MetricsQualityLineMaterialDefectDailyEntity::getRecordDate, del.getTime());
                w1.eq(MetricsQualityLineMaterialDefectDailyEntity::getLineId, del.getLineId());
                w1.eq(MetricsQualityLineMaterialDefectDailyEntity::getMaterialCode, del.getMaterialCode());
            });
        }
        int deleteCount = metricsQualityLineMaterialDefectDailyService.getBaseMapper().delete(wrapper);
        log.info("[每日质量：产线产品不良品]: 关联删除了{}条", deleteCount);
    }
}
