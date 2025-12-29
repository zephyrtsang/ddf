package com.yelink.dfs.service.impl.target.metrics.method.quality;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.constant.defect.DefectTypeDictEnum;
import com.yelink.dfs.entity.datax.DataxProductOrderEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsQualityProductOrderDefectDailyEntity;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.datax.DataxProductOrderService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.target.metrics.MetricsQualityProductOrderDefectDailyService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 每日质量：生产订单不良
 * @author shiqidi
 */
@Slf4j
@Service("qualityProductOrderDefectDaily")
public class QualityProductOrderDefectDailyImpl extends AbstractMethodServiceImpl  {

    @Resource
    private MetricsQualityProductOrderDefectDailyService metricsQualityProductOrderDefectDailyService;

    @Resource
    private WorkOrderService workOrderService;

    @Resource
    private DictService dictService;

    @Resource
    private DataxProductOrderService dataxProductOrderService;

    @Resource
    private RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService;
    @Resource
    private MaterialService materialService;

    @Override
    public void deal(TargetModelEntity entity) {
        Date now = new Date();
        Date recordDate = dictService.getRecordDate(now);
        // 处于生效状态的订单
        List<DataxProductOrderEntity> productOrders = dataxProductOrderService.lambdaQuery().eq(DataxProductOrderEntity::getState, 2).list();
        if(productOrders.isEmpty()) {
            return;
        }
        Set<String> originProductOrderNumbers = productOrders.stream().map(DataxProductOrderEntity::getProductOrderNumber).collect(Collectors.toSet());
        // 获取工单
        List<WorkOrderEntity> workOrders = workOrderService.lambdaQuery().in(WorkOrderEntity::getProductOrderNumber, originProductOrderNumbers).list();
        if(workOrders.isEmpty()) {
            return;
        }
        List<String> workOrderNumbers = workOrders.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
        // 工单号：订单号 映射
        Map<String, String> workOrderProductOrderMap = workOrders.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, WorkOrderEntity::getProductOrderNumber));
        // 查不良记录
        List<RecordWorkOrderUnqualifiedEntity> unqualifiedRecords = recordWorkOrderUnqualifiedService.lambdaQuery()
                .in(RecordWorkOrderUnqualifiedEntity::getWorkOrderNumber, workOrderNumbers)
                .isNotNull(RecordWorkOrderUnqualifiedEntity::getMaterialCode)
                .isNotNull(RecordWorkOrderUnqualifiedEntity::getDefectType)
                .eq(RecordWorkOrderUnqualifiedEntity::getRecordDate, recordDate)
                .list();
        if(unqualifiedRecords.isEmpty()) {
            return;
        }
        Map<String, List<RecordWorkOrderUnqualifiedEntity>> group = unqualifiedRecords.stream().collect(Collectors.groupingBy(e -> {
            String productOrderNumber = workOrderProductOrderMap.get(e.getWorkOrderNumber());
            return productOrderNumber + Constant.SEMICOLON + e.getMaterialCode() + Constant.SEMICOLON + e.getDefectType();
        }));
        // 物料
        List<String> materialCodes = workOrders.stream().map(WorkOrderEntity::getMaterialCode).distinct().collect(Collectors.toList());
        Map<String, String> materialCodeNameMap = materialService.getMaterialCodeNameMap(materialCodes);

        // 不良类型
        List<DictEntity> defectTypes = dictService.listByType(DefectTypeDictEnum.DEFECT_TYPE.getCode());
        Map<String, String> defectTypeCodeNameMap = defectTypes.stream().collect(Collectors.toMap(DictEntity::getCode, DictEntity::getName));

        List<MetricsQualityProductOrderDefectDailyEntity> results = new ArrayList<>();
        // 统计
        for(Map.Entry<String, List<RecordWorkOrderUnqualifiedEntity>> entry: group.entrySet()) {
            String uniKey = entry.getKey();
            List<RecordWorkOrderUnqualifiedEntity> groupList = entry.getValue();
            try {
                String[] split = uniKey.split(Constant.SEMICOLON);
                String productOrderNumber = split[0];
                String materialCode = split[1];
                String defectTypeCode = split[2];
                double count = groupList.stream().map(RecordWorkOrderUnqualifiedEntity::getSequenceId).distinct().count();
                results.add(
                        MetricsQualityProductOrderDefectDailyEntity.builder()
                                .productOrderNumber(productOrderNumber)
                                .materialCode(materialCode)
                                .materialName(materialCodeNameMap.get(materialCode))
                                .defectTypeCode(defectTypeCode)
                                .defectTypeName(defectTypeCodeNameMap.get(defectTypeCode))
                                .unqualifiedRecordItemQuantity((double) groupList.size())
                                .unqualifiedRecordQuantity(count)
                                .recordDate(recordDate)
                                .time(now)
                                .build()
                );
            }catch (Exception e) {
                log.error("[每日质量：生产订单不良]:分组遇到错误！{}", e.getMessage());
            }
        }
        if(CollUtil.isNotEmpty(results)) {
            metricsQualityProductOrderDefectDailyService.saveOrUpdateBatchByUnique(results);
            targetAlarmService.triggerAlarmInner(entity, results);
        }
    }

}
