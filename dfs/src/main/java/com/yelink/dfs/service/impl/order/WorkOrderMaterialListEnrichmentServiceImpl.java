package com.yelink.dfs.service.impl.order;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.entity.order.dto.WorkOrderMaterialListPageDTO;
import com.yelink.dfs.service.common.config.FormFieldRuleConfigService;
import com.yelink.dfs.service.common.config.OrderPushDownIdentifierService;
import com.yelink.dfs.service.order.WorkOrderMaterialListEnrichmentService;
import com.yelink.dfs.service.order.WorkOrderMaterialListMaterialService;
import com.yelink.dfs.service.order.WorkOrderMaterialListService;
import com.yelink.dfscommon.api.wms.StockInventoryLedgerInterface;
import com.yelink.dfscommon.constant.OrderNumTypeEnum;
import com.yelink.dfscommon.dto.dfs.PushDownIdentifierInfoDTO;
import com.yelink.dfscommon.dto.wms.StockInventoryLedgerSelectDTO;
import com.yelink.dfscommon.entity.dfs.WorkOrderMaterialListEntity;
import com.yelink.dfscommon.entity.dfs.WorkOrderMaterialListMaterialEntity;
import com.yelink.dfscommon.entity.wms.StockInventoryLedgerEntity;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 生产工单用料清单增强服务实现
 * <p>
 * 负责为生产工单用料清单查询结果添加附加信息
 *
 * @author AI Assistant
 * @date 2025/10/14
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkOrderMaterialListEnrichmentServiceImpl implements WorkOrderMaterialListEnrichmentService {

    private final WorkOrderMaterialListMaterialService workOrderMaterialListMaterialService;
    private final StockInventoryLedgerInterface stockInventoryLedgerInterface;
    private final FormFieldRuleConfigService formFieldRuleConfigService;
    private final OrderPushDownIdentifierService orderPushDownIdentifierService;
    private final WorkOrderMaterialListService workOrderMaterialListService;

    @Override
    public void setAdditionInfo(List<WorkOrderMaterialListEntity> records, List<String> queryAddition) {
        if (CollectionUtils.isEmpty(records) || CollectionUtils.isEmpty(queryAddition)) {
            return;
        }

        // 批量处理用料清单物料信息
        if (queryAddition.contains(QueryConstants.AdditionKeys.RELATED_MATERIAL_LIST)) {
            setBatchMaterialListMaterials(records);
        }
    }

    /**
     * 批量设置用料清单物料信息
     * 与 WorkOrderMaterialListImpl#getList 中的 MATERIAL 模式处理逻辑保持一致
     *
     * 注意：物料应该已经通过 processAndSortMaterials 处理过，此处只需补充库存台账和下推标识信息
     */
    private void setBatchMaterialListMaterials(List<WorkOrderMaterialListEntity> records) {
        // 1. 收集所有用料清单ID
        List<Integer> listIds = records.stream()
                .map(WorkOrderMaterialListEntity::getMaterialListId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(listIds)) {
            return;
        }

        // 2. 批量查询物料信息
        List<WorkOrderMaterialListMaterialEntity> allMaterials = workOrderMaterialListMaterialService.lambdaQuery()
                .in(WorkOrderMaterialListMaterialEntity::getMaterialListId, listIds).list();

        if (CollectionUtils.isEmpty(allMaterials)) {
            return;
        }

        // 3. 按用料清单ID分组
        Map<Integer, List<WorkOrderMaterialListMaterialEntity>> materialMap =
                allMaterials.stream()
                        .collect(Collectors.groupingBy(
                                WorkOrderMaterialListMaterialEntity::getMaterialListId
                        ));

        // 4. 对物料行进行完整的处理（包括排序、BOM信息、库存信息、数量计算等）
        List<WorkOrderMaterialListMaterialEntity> processedMaterials = new ArrayList<>();
        for (List<WorkOrderMaterialListMaterialEntity> materials : materialMap.values()) {
            processedMaterials.addAll(workOrderMaterialListMaterialService.processAndSortMaterials(materials));
        }

        // 5. 查询台账信息（与 getList 中的逻辑保持一致）
        List<String> materialCodes = processedMaterials.stream()
                .map(WorkOrderMaterialListMaterialEntity::getMaterialCode)
                .collect(Collectors.toList());
        StockInventoryLedgerSelectDTO selectBuild = StockInventoryLedgerSelectDTO.builder()
                .materialCodes(materialCodes)
                .businessUnitCode(CollectionUtils.isEmpty(processedMaterials) ? null : processedMaterials.getFirst().getBusinessUnitCode())
                .build();
        List<StockInventoryLedgerEntity> inventoryLedgers = JacksonUtil.getResponseArray(
                stockInventoryLedgerInterface.listStockInventoryLedger(selectBuild),
                StockInventoryLedgerEntity.class);
        Map<String, List<StockInventoryLedgerEntity>> codeSkuIdLedgersMap = inventoryLedgers.stream()
                .collect(Collectors.groupingBy(dto -> ColumnUtil.getMaterialSku(dto.getProductCode(), dto.getSkuId())));

        // 6. 设置表单拓展字段名称
        Map<String, String> fieldRuleConfMap = formFieldRuleConfigService.getExtendFieldNameMap("workOrderMaterialList.list.material");

        // 7. 批量查询物料的下推标识信息
        Map<Integer, List<PushDownIdentifierInfoDTO>> materialPushDownMap = workOrderMaterialListService.batchGetPushDownIdentifierInfos(processedMaterials);

        // 8. 为每个用料清单设置物料列表，并补充库存和下推标识信息
        records.forEach(record -> {
            List<WorkOrderMaterialListMaterialEntity> processedList = processedMaterials.stream()
                    .filter(m -> m.getMaterialListId().equals(record.getMaterialListId()))
                    .collect(Collectors.toList());

            if (!CollectionUtils.isEmpty(processedList)) {
                // 补充库存信息和下推标识信息
                for (WorkOrderMaterialListMaterialEntity material : processedList) {
                    // 获取即时库存信息
                    double stockQuantity = 0;
                    List<StockInventoryLedgerEntity> ledgers = codeSkuIdLedgersMap.getOrDefault(
                            ColumnUtil.getMaterialSku(material.getMaterialCode(), material.getSkuId()),
                            new ArrayList<>());
                    for (StockInventoryLedgerEntity ledger : ledgers) {
                        stockQuantity = com.yelink.dfscommon.utils.MathUtil.add(stockQuantity, ledger.getInventoryImmediately());
                    }
                    material.setStockQuantity(BigDecimal.valueOf(stockQuantity));

                    // 设置拓展字段中文名
                    setMaterialExtendFieldName(fieldRuleConfMap, material);

                    // 设置物料的下推标识信息
                    material.setPushDownIdentifierInfos(materialPushDownMap.getOrDefault(material.getId(), new ArrayList<>()));
                }
                record.setRelatedMaterialList(processedList);
            } else {
                record.setRelatedMaterialList(new ArrayList<>());
            }
        });
    }

    /**
     * 设置物料扩展字段中文名
     */
    private void setMaterialExtendFieldName(Map<String, String> fieldRuleConfMap, WorkOrderMaterialListMaterialEntity entity) {
        entity.setMaterialListMaterialExtendFieldOneName(fieldRuleConfMap.getOrDefault("materialListMaterialExtendFieldOneName" + entity.getMaterialListMaterialExtendFieldOne(), entity.getMaterialListMaterialExtendFieldOne()));
        entity.setMaterialListMaterialExtendFieldTwoName(fieldRuleConfMap.getOrDefault("materialListMaterialExtendFieldTwoName" + entity.getMaterialListMaterialExtendFieldTwo(), entity.getMaterialListMaterialExtendFieldTwo()));
        entity.setMaterialListMaterialExtendFieldThreeName(fieldRuleConfMap.getOrDefault("materialListMaterialExtendFieldThreeName" + entity.getMaterialListMaterialExtendFieldThree(), entity.getMaterialListMaterialExtendFieldThree()));
        entity.setMaterialListMaterialExtendFieldFourName(fieldRuleConfMap.getOrDefault("materialListMaterialExtendFieldFourName" + entity.getMaterialListMaterialExtendFieldFour(), entity.getMaterialListMaterialExtendFieldFour()));
        entity.setMaterialListMaterialExtendFieldFiveName(fieldRuleConfMap.getOrDefault("materialListMaterialExtendFieldFiveName" + entity.getMaterialListMaterialExtendFieldFive(), entity.getMaterialListMaterialExtendFieldFive()));
        entity.setMaterialListMaterialExtendFieldSixName(fieldRuleConfMap.getOrDefault("materialListMaterialExtendFieldSixName" + entity.getMaterialListMaterialExtendFieldSix(), entity.getMaterialListMaterialExtendFieldSix()));
        entity.setMaterialListMaterialExtendFieldSevenName(fieldRuleConfMap.getOrDefault("materialListMaterialExtendFieldSevenName" + entity.getMaterialListMaterialExtendFieldSeven(), entity.getMaterialListMaterialExtendFieldSeven()));
        entity.setMaterialListMaterialExtendFieldEightName(fieldRuleConfMap.getOrDefault("materialListMaterialExtendFieldEightName" + entity.getMaterialListMaterialExtendFieldEight(), entity.getMaterialListMaterialExtendFieldEight()));
        entity.setMaterialListMaterialExtendFieldNineName(fieldRuleConfMap.getOrDefault("materialListMaterialExtendFieldNineName" + entity.getMaterialListMaterialExtendFieldNine(), entity.getMaterialListMaterialExtendFieldNine()));
        entity.setMaterialListMaterialExtendFieldTenName(fieldRuleConfMap.getOrDefault("materialListMaterialExtendFieldTenName" + entity.getMaterialListMaterialExtendFieldTen(), entity.getMaterialListMaterialExtendFieldTen()));
    }

    @Override
    public WorkOrderMaterialListPageDTO calculateStatistics(List<WorkOrderMaterialListEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return new WorkOrderMaterialListPageDTO();
        }

        // 收集所有物料明细
        List<WorkOrderMaterialListMaterialEntity> allMaterials = records.stream()
                .filter(record -> record.getRelatedMaterialList() != null)
                .flatMap(record -> record.getRelatedMaterialList().stream())
                .collect(Collectors.toList());

        return calculateMaterialStatistics(allMaterials);
    }

    @Override
    public WorkOrderMaterialListPageDTO calculateMaterialStatistics(List<WorkOrderMaterialListMaterialEntity> materials) {
        if (CollectionUtils.isEmpty(materials)) {
            return new WorkOrderMaterialListPageDTO();
        }

        WorkOrderMaterialListPageDTO result = new WorkOrderMaterialListPageDTO();

        // 总计划数量（使用 planQuantity）
        BigDecimal totalPlanQuantity = materials.stream()
                .map(WorkOrderMaterialListMaterialEntity::getPlanQuantity)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.setTotalPlanQuantity(totalPlanQuantity);

        // 总实际数量
        BigDecimal totalActualQuantity = materials.stream()
                .map(WorkOrderMaterialListMaterialEntity::getActualQuantity)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.setTotalActualQuantity(totalActualQuantity);

        // 总领用数量（使用 actualQuantity，因为实际数量就是领用数量）
        BigDecimal totalPickQuantity = materials.stream()
                .map(WorkOrderMaterialListMaterialEntity::getActualQuantity)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.setTotalPickQuantity(totalPickQuantity);

        // 总退料数量
        BigDecimal totalReturnQuantity = materials.stream()
                .map(WorkOrderMaterialListMaterialEntity::getReturnQuantity)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.setTotalReturnQuantity(totalReturnQuantity);

        // 总累计计划数量
        BigDecimal totalAccumulatePlanQuantity = materials.stream()
                .map(WorkOrderMaterialListMaterialEntity::getTotalPlanQuantity)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.setTotalAccumulatePlanQuantity(totalAccumulatePlanQuantity);

        // 总累计领用数量
        BigDecimal totalAccumulatePickQuantity = materials.stream()
                .map(WorkOrderMaterialListMaterialEntity::getTotalReceiveQuantity)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.setTotalAccumulatePickQuantity(totalAccumulatePickQuantity);

        // 总未领数量
        BigDecimal totalUnpickedQuantity = materials.stream()
                .map(WorkOrderMaterialListMaterialEntity::getUncollectedQuantity)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.setTotalUnpickedQuantity(totalUnpickedQuantity);

        return result;
    }
}

