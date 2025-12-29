package com.yelink.inner.listen.manager.impl.pushdown;//package com.yelink.inner.listen.manager.impl;


import com.yelink.dfs.constant.ValueChainKafkaMessageConstants;
import com.yelink.dfs.service.common.config.OrderPushDownIdentifierService;
import com.yelink.dfs.service.common.config.OrderPushDownRecordService;
import com.yelink.dfs.service.order.WorkOrderMaterialListMaterialService;
import com.yelink.dfscommon.constant.OrderNumTypeEnum;
import com.yelink.dfscommon.constant.dfs.pushdown.PushDownIdentifierStateEnum;
import com.yelink.dfscommon.entity.dfs.OrderPushDownIdentifierEntity;
import com.yelink.dfscommon.entity.dfs.OrderPushDownRecordEntity;
import com.yelink.dfscommon.entity.dfs.WorkOrderMaterialListMaterialEntity;
import com.yelink.dfscommon.utils.WrapperUtil;
import com.yelink.inner.listen.manager.OrderPushDownMessageService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author shiqidi
 */
@Slf4j
@Service(ValueChainKafkaMessageConstants.WORK_ORDER_MATERIAL_LIST_PUSH_MSG_SERVICE)
public class WorkOrderMaterialListPushMsgServiceImpl implements OrderPushDownMessageService {

    @Resource
    private WorkOrderMaterialListMaterialService workOrderMaterialListMaterialService;
    @Resource
    private OrderPushDownIdentifierService pushDownIdentifierService;
    @Resource
    private OrderPushDownRecordService orderPushDownRecordService;

    @Async
    @Override
    public void deal(List<OrderPushDownRecordEntity> recordEntities) {
        if (CollectionUtils.isEmpty(recordEntities)) {
            return;
        }

        try {
            // 1. 按物料行ID和目标单据类型分组传入的下推记录
            Map<Integer, Map<String, List<OrderPushDownRecordEntity>>> recordsByMaterialIdAndTargetType = recordEntities.stream()
                    .filter(record -> Objects.nonNull(record.getSourceOrderMaterialId()) && Objects.nonNull(record.getTargetOrderType()))
                    .collect(Collectors.groupingBy(
                            OrderPushDownRecordEntity::getSourceOrderMaterialId,
                            Collectors.groupingBy(OrderPushDownRecordEntity::getTargetOrderType)
                    ));

            if (recordsByMaterialIdAndTargetType.isEmpty()) {
                log.warn("未找到有效的物料行ID和目标单据类型，跳过处理");
                return;
            }

            // 2. 查询涉及的工单用料清单物料信息
            List<Integer> materialIds = new ArrayList<>(recordsByMaterialIdAndTargetType.keySet());
            List<WorkOrderMaterialListMaterialEntity> materialEntities = workOrderMaterialListMaterialService.lambdaQuery()
                    .in(WorkOrderMaterialListMaterialEntity::getId, materialIds)
                    .list();

            if (CollectionUtils.isEmpty(materialEntities)) {
                log.warn("未找到对应的工单用料清单物料信息，物料行ID: {}", materialIds);
                return;
            }

            // 3. 为每个物料行的每种目标单据类型计算下推状态并更新标识
            List<OrderPushDownIdentifierEntity> identifierEntities = new ArrayList<>();
            for (WorkOrderMaterialListMaterialEntity materialEntity : materialEntities) {
                Map<String, List<OrderPushDownRecordEntity>> targetTypeRecords = recordsByMaterialIdAndTargetType.get(materialEntity.getId());
                if (targetTypeRecords == null) {
                    continue;
                }

                // 为每种目标单据类型分别处理
                for (Map.Entry<String, List<OrderPushDownRecordEntity>> entry : targetTypeRecords.entrySet()) {
                    String targetOrderType = entry.getKey();
                    List<OrderPushDownRecordEntity> currentBatchRecords = entry.getValue();

                    // 查询该物料行对该目标单据类型的所有历史下推记录
                    List<OrderPushDownRecordEntity> allTypeRecords = orderPushDownRecordService.lambdaQuery()
                            .eq(OrderPushDownRecordEntity::getSourceOrderMaterialId, materialEntity.getId().toString())
                            .eq(OrderPushDownRecordEntity::getSourceOrderType, OrderNumTypeEnum.WORK_ORDER_MATERIAL_LIST.getTypeCode())
                            .eq(OrderPushDownRecordEntity::getTargetOrderType, targetOrderType)
                            .list();

                    // 计算该目标单据类型的下推状态（合并历史记录和当前批次记录）
                    String pushDownState = calculatePushDownState(materialEntity, allTypeRecords, currentBatchRecords);

                    // 创建或更新下推标识
                    OrderPushDownIdentifierEntity identifierEntity = OrderPushDownIdentifierEntity.builder()
                            .orderType(OrderNumTypeEnum.WORK_ORDER_MATERIAL_LIST.getTypeCode())
                            .orderMaterialId(materialEntity.getId().toString())
                            .targetOrderType(targetOrderType)
                            .state(pushDownState)
                            .build();

                    identifierEntities.add(identifierEntity);
                }
            }

            // 4. 批量保存或更新下推标识
            if (CollectionUtils.isNotEmpty(identifierEntities)) {
                updatePushDownIdentifiers(identifierEntities);
            }

        } catch (Exception e) {
            log.error("处理工单用料清单下推标识时发生异常", e);
        }
    }

    /**
     * 计算工单用料清单物料行的下推状态
     *
     * @param materialEntity 工单用料清单物料信息
     * @param allPushDownRecords 数据库中的所有下推记录
     * @param currentBatchRecords 当前批次的下推记录
     * @return 下推状态
     */
    private String calculatePushDownState(WorkOrderMaterialListMaterialEntity materialEntity,
                                        List<OrderPushDownRecordEntity> allPushDownRecords,
                                        List<OrderPushDownRecordEntity> currentBatchRecords) {

        // 合并数据库中的记录和当前批次的记录
        List<OrderPushDownRecordEntity> allRecords = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(allPushDownRecords)) {
            allRecords.addAll(allPushDownRecords);
        }
        if (CollectionUtils.isNotEmpty(currentBatchRecords)) {
            allRecords.addAll(currentBatchRecords);
        }

        allRecords = allRecords.stream()
                .filter(record -> !Boolean.TRUE.equals(record.getIsDeleted()))
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(allRecords)) {
            return PushDownIdentifierStateEnum.NO_PUSH_DOWN.getCode();
        }

        // 过滤异常记录，计算有效下推数量
        List<OrderPushDownRecordEntity> validRecords = allRecords.stream()
                .filter(record -> !Boolean.TRUE.equals(record.getIsAbnormal()))
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(validRecords)) {
            return PushDownIdentifierStateEnum.NO_PUSH_DOWN.getCode();
        }

        // 去重并计算下推数量总和（按pushDownCode去重，避免重复计算）
        List<OrderPushDownRecordEntity> distinctRecords = validRecords.stream()
                .filter(WrapperUtil.distinctByKey(OrderPushDownRecordEntity::getPushDownCode))
                .collect(Collectors.toList());

        // 取原单据当前下推数，而不是目标单据下推数
        double totalPushDownQuantity = distinctRecords.stream()
                .mapToDouble(OrderPushDownRecordEntity::getPushDownQuantity)
                .sum();

        // 物料行的计划数量
        double planQuantity = materialEntity.getPlanQuantity() != null ? materialEntity.getPlanQuantity().doubleValue() : 0.0;

        // 判断下推状态
        if (totalPushDownQuantity == 0) {
            return PushDownIdentifierStateEnum.NO_PUSH_DOWN.getCode();
        } else if (totalPushDownQuantity < planQuantity) {
            return PushDownIdentifierStateEnum.PART_PUSH_DOWN.getCode();
        } else {
            return PushDownIdentifierStateEnum.ALL_PUSH_DOWN.getCode();
        }
    }

    /**
     * 更新下推标识
     *
     * @param identifierEntities 下推标识实体列表
     */
    private void updatePushDownIdentifiers(List<OrderPushDownIdentifierEntity> identifierEntities) {
        if (CollectionUtils.isEmpty(identifierEntities)) {
            return;
        }
        // 过滤掉未下推状态的数据，未下推状态不需要保存到数据库
//        List<OrderPushDownIdentifierEntity> validEntities = identifierEntities.stream()
//                .filter(entity -> !PushDownIdentifierStateEnum.NO_PUSH_DOWN.getCode().equals(entity.getState()))
//                .collect(Collectors.toList());
//
//        if (CollectionUtils.isEmpty(validEntities)) {
//            log.debug("所有采购收料单物料行下推标识都是未下推状态，无需保存到数据库");
//            return;
//        }
        // 批量查询现有记录
        List<OrderPushDownIdentifierEntity> existingEntities = pushDownIdentifierService.lambdaQuery()
                .eq(OrderPushDownIdentifierEntity::getOrderType, identifierEntities.get(0).getOrderType())
                .in(OrderPushDownIdentifierEntity::getOrderMaterialId,
                        identifierEntities.stream().map(OrderPushDownIdentifierEntity::getOrderMaterialId).distinct().collect(Collectors.toList()))
                .list();
        // 构建现有记录的映射
        Map<String, OrderPushDownIdentifierEntity> existingMap = existingEntities.stream()
                .collect(Collectors.toMap(
                        entity -> entity.getOrderType() + "_" + entity.getOrderMaterialId() + "_" + entity.getTargetOrderType(),
                        entity -> entity
                ));
        // 分离需要新增和更新的记录
        List<OrderPushDownIdentifierEntity> toInsert = new ArrayList<>();
        List<OrderPushDownIdentifierEntity> toUpdate = new ArrayList<>();

        for (OrderPushDownIdentifierEntity entity : identifierEntities) {
            String key = entity.getOrderType() + "_" + entity.getOrderMaterialId() + "_" + entity.getTargetOrderType();
            OrderPushDownIdentifierEntity existingEntity = existingMap.get(key);

            if (existingEntity != null) {
                // 只有状态发生变化时才更新
                if (!entity.getState().equals(existingEntity.getState())) {
                    existingEntity.setState(entity.getState());
                    toUpdate.add(existingEntity);
                }
            } else {
                toInsert.add(entity);
            }
        }

        // 批量新增
        if (!CollectionUtils.isEmpty(toInsert)) {
            pushDownIdentifierService.saveBatch(toInsert);
            log.debug("批量新增工单用料清单物料行下推标识: {} 条记录", toInsert.size());
        }
        // 批量更新
        if (!CollectionUtils.isEmpty(toUpdate)) {
            pushDownIdentifierService.updateBatchById(toUpdate);
            log.debug("批量更新工单用料清单物料行下推标识: {} 条记录", toUpdate.size());
        }
        // 处理需要删除的未下推记录
        handleNoPushDownRecords(identifierEntities, existingMap);
    }

    /**
     * 处理未下推记录的删除逻辑
     * 当状态变为未下推时，需要删除数据库中对应的记录
     *
     * @param allEntities 所有下推标识实体（包括未下推状态）
     * @param existingMap 现有记录映射
     */
    private void handleNoPushDownRecords(List<OrderPushDownIdentifierEntity> allEntities,
                                       Map<String, OrderPushDownIdentifierEntity> existingMap) {
        // 找出状态为未下推且数据库中存在记录的实体
        List<Integer> toDeleteIds = new ArrayList<>();

        for (OrderPushDownIdentifierEntity entity : allEntities) {
            if (PushDownIdentifierStateEnum.NO_PUSH_DOWN.getCode().equals(entity.getState())) {
                String key = entity.getOrderType() + "_" + entity.getOrderMaterialId() + "_" + entity.getTargetOrderType();
                OrderPushDownIdentifierEntity existingEntity = existingMap.get(key);
                if (existingEntity != null) {
                    toDeleteIds.add(existingEntity.getId());
                }
            }
        }

        // 批量删除未下推状态的记录
        if (!CollectionUtils.isEmpty(toDeleteIds)) {
            pushDownIdentifierService.removeByIds(toDeleteIds);
            log.debug("批量删除工单用料清单物料行未下推状态记录: {} 条", toDeleteIds.size());
        }
    }
}
