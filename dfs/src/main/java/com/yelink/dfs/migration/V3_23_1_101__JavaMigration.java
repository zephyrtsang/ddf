package com.yelink.dfs.migration;

import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.service.common.config.OrderPushDownIdentifierService;
import com.yelink.dfs.service.common.config.OrderPushDownRecordService;
import com.yelink.dfs.service.order.WorkOrderMaterialListMaterialService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.constant.OrderNumTypeEnum;
import com.yelink.dfscommon.constant.dfs.pushdown.PushDownIdentifierStateEnum;
import com.yelink.dfscommon.entity.dfs.OrderPushDownIdentifierEntity;
import com.yelink.dfscommon.entity.dfs.OrderPushDownRecordEntity;
import com.yelink.dfscommon.entity.dfs.WorkOrderMaterialListMaterialEntity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * 数据迁移：从OrderPushDownRecordEntity迁移数据到OrderPushDownIdentifierEntity
 *
 * @author idea
 */
@Slf4j
public class V3_23_1_101__JavaMigration extends BaseJavaMigration {

    @Override
    public void migrate(Context context) {
        try {
            log.info("开始迁移下推标识数据");
            // 迁移数据
            migrateData();
            log.info("数据迁移完成");
        } catch (Exception e) {
            log.error("数据迁移失败", e);
            throw new RuntimeException("数据迁移失败", e);
        }
    }

    /**
     * 执行数据迁移
     */
    private void migrateData() {
        OrderPushDownRecordService pushDownRecordService = SpringUtil.getBean(OrderPushDownRecordService.class);
        OrderPushDownIdentifierService pushDownIdentifierService = SpringUtil.getBean(OrderPushDownIdentifierService.class);
        // 直接查询相关的下推记录数据
        List<OrderPushDownRecordEntity> recordList = pushDownRecordService.lambdaQuery()
                .in(OrderPushDownRecordEntity::getSourceOrderType, "workOrderMaterialsList", "workOrder")
                .isNotNull(OrderPushDownRecordEntity::getSourceOrderMaterialId)
                .list();
        if (recordList.isEmpty()) {
            log.info("没有需要迁移的下推记录数据");
            return;
        }
        log.info("找到 {} 条下推记录数据", recordList.size());
        Map<String, List<OrderPushDownRecordEntity>> groupedRecords = recordList.stream()
                .collect(Collectors.groupingBy(this::buildGroupKey));
        log.info("分组后得到 {} 个唯一的标识组合需要迁移", groupedRecords.size());
        if (groupedRecords.isEmpty()) {
            log.info("没有相关的记录需要迁移");
            return;
        }
        List<OrderPushDownIdentifierEntity> identifierList = new ArrayList<>();
        int processedCount = 0;
        int skippedCount = 0;
        // 处理每个分组
        for (Map.Entry<String, List<OrderPushDownRecordEntity>> entry : groupedRecords.entrySet()) {
            try {
                List<OrderPushDownRecordEntity> records = entry.getValue();
                OrderPushDownRecordEntity firstRecord = records.get(0);
                // 检查是否已存在相同的标识记录
                OrderPushDownIdentifierEntity existingIdentifier = pushDownIdentifierService.getByOrderTypeAndMaterialIdAndBatch(
                        firstRecord.getSourceOrderType(),
                        String.valueOf(firstRecord.getSourceOrderMaterialId()),
                        firstRecord.getTargetOrderType(),
                        firstRecord.getSourceOrderBatch()
                );
                if (existingIdentifier != null) {
                    skippedCount++;
                    continue;
                }
                // 创建新的标识记录
                OrderPushDownIdentifierEntity identifier = createIdentifierFromRecord(firstRecord, records);
                identifierList.add(identifier);
                processedCount++;
                // 分批处理，避免内存溢出
                if (identifierList.size() >= 1000) {
                    pushDownIdentifierService.batchAddIdentifier(identifierList);
                    identifierList.clear();
                }
            } catch (Exception e) {
                log.error("处理分组 {} 时发生错误", entry.getKey(), e);
                // 继续处理其他记录，不中断整个迁移过程
            }
        }

        // 处理剩余的记录
        if (!identifierList.isEmpty()) {
            pushDownIdentifierService.batchAddIdentifier(identifierList);
        }
        log.info("数据迁移完成：处理 {} 条，跳过 {} 条", processedCount, skippedCount);
    }

    /**
     * 构建分组键
     */
    private String buildGroupKey(OrderPushDownRecordEntity record) {
        String batchNumber = StringUtils.isBlank(record.getSourceOrderBatch()) ? "NULL" : record.getSourceOrderBatch();
        return record.getSourceOrderType() + "_" + record.getSourceOrderMaterialId() + "_" + record.getTargetOrderType() + "_" + batchNumber;
    }

    /**
     * 从下推记录创建标识记录
     */
    private OrderPushDownIdentifierEntity createIdentifierFromRecord(OrderPushDownRecordEntity firstRecord,
                                                                     List<OrderPushDownRecordEntity> allRecords) {
        OrderPushDownIdentifierEntity identifier = new OrderPushDownIdentifierEntity();
        // 设置基本字段
        identifier.setOrderType(firstRecord.getSourceOrderType());
        identifier.setOrderMaterialId(String.valueOf(firstRecord.getSourceOrderMaterialId()));
        identifier.setBatchNumber(firstRecord.getSourceOrderBatch());
        identifier.setTargetOrderType(firstRecord.getTargetOrderType());
        // 计算下推状态
        String state = calculatePushDownState(firstRecord.getPushDownQuantity(), allRecords);
        identifier.setState(state);
        return identifier;
    }

    /**
     * 根据下推记录计算下推状态
     */
    private String calculatePushDownState(Double sourceOrderPushDownQuantity, List<OrderPushDownRecordEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return PushDownIdentifierStateEnum.NO_PUSH_DOWN.getCode();
        }

        // 获取第一条记录用于查询物料行信息
        OrderPushDownRecordEntity firstRecord = records.get(0);

        // 根据单据类型和物料行id获取真实的计划数量
        double planQuantity = getPlanQuantityByMaterialId(firstRecord.getSourceOrderType(), firstRecord.getSourceOrderMaterialId());

        // 如果无法获取计划数量，使用传入的参数作为备用
        if (planQuantity <= 0) {
            planQuantity = sourceOrderPushDownQuantity != null ? sourceOrderPushDownQuantity : 0.0;
            log.warn("无法获取物料行计划数量，使用传入参数作为备用值: {}, 单据类型: {}, 物料行ID: {}",
                    planQuantity, firstRecord.getSourceOrderType(), firstRecord.getSourceOrderMaterialId());
        }

        // 统计有原单据下推数量
        double sum = records.stream()
                .filter(record -> StringUtils.isNotBlank(record.getTargetOrderNumber()))
                .filter(record -> record.getIsAbnormal() == null || !record.getIsAbnormal())
                .mapToDouble(OrderPushDownRecordEntity::getPushDownQuantity)
                .sum();

        // 如果目标下推数量0，认为是未下推
        if (sum == 0) {
            return PushDownIdentifierStateEnum.NO_PUSH_DOWN.getCode();
        }
        // 如果目标下推数量大于等于计划数量，认为是已下推
        if (sum >= planQuantity) {
            return PushDownIdentifierStateEnum.ALL_PUSH_DOWN.getCode();
        }
        // 否则认为是部分下推
        return PushDownIdentifierStateEnum.PART_PUSH_DOWN.getCode();
    }

    /**
     * 根据单据类型和物料行id获取计划数量
     */
    private double getPlanQuantityByMaterialId(String sourceOrderType, Integer sourceOrderMaterialId) {
        try {
            if (OrderNumTypeEnum.WORK_ORDER_MATERIAL_LIST.getTypeCode().equals(sourceOrderType)) {
                // 工单用料清单物料
                WorkOrderMaterialListMaterialService materialService = SpringUtil.getBean(WorkOrderMaterialListMaterialService.class);
                WorkOrderMaterialListMaterialEntity materialEntity = materialService.getById(sourceOrderMaterialId);
                if (materialEntity != null && materialEntity.getPlanQuantity() != null) {
                    return materialEntity.getPlanQuantity().doubleValue();
                }
            } else if (OrderNumTypeEnum.WORK_ORDER.getTypeCode().equals(sourceOrderType)) {
                // 工单
                WorkOrderService workOrderService = SpringUtil.getBean(WorkOrderService.class);
                WorkOrderEntity workOrderEntity = workOrderService.getById(sourceOrderMaterialId);
                if (workOrderEntity != null && workOrderEntity.getPlanQuantity() != null) {
                    return workOrderEntity.getPlanQuantity();
                }
            }
        } catch (Exception e) {
            log.error("获取物料行计划数量时发生异常，单据类型: {}, 物料行ID: {}", sourceOrderType, sourceOrderMaterialId, e);
        }
        return 0.0;
    }
}

