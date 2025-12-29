package com.yelink.dfs.filter.search.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.entity.order.dto.WorkOrderMaterialListPageDTO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderMaterialListMaterialVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderMaterialListVO;
import com.yelink.dfs.service.order.WorkOrderMaterialListEnrichmentService;
import com.yelink.dfs.service.order.WorkOrderMaterialListMaterialService;
import com.yelink.dfs.service.order.WorkOrderMaterialListService;
import com.yelink.dfscommon.common.unit.UnitUtil;
import com.yelink.dfscommon.entity.ams.SaleOrderEntity;
import com.yelink.dfscommon.entity.ams.SaleOrderMaterialEntity;
import com.yelink.dfscommon.entity.dfs.WorkOrderMaterialListEntity;
import com.yelink.dfscommon.entity.dfs.WorkOrderMaterialListMaterialEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.domain.WebPageResult;
import com.yelink.filter.orm.search.AbstractModelWebSearchHandler;
import com.yelink.filter.service.CommonQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 生产工单用料清单物料搜索处理器
 * <p>
 * 负责处理生产工单用料清单物料明细的查询，采用标准模式：
 * 物料明细 → 用料清单 → 增强处理 → 提取对应物料明细
 * <p>
 * 支持按需加载附加信息：
 * - sum: 统计汇总信息
 *
 * @author AI Assistant
 * @date 2025/8/26
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class WorkOrderMaterialListMaterialSearchHandler extends AbstractModelWebSearchHandler<WorkOrderMaterialListMaterialEntity, WorkOrderMaterialListMaterialVO> {

    private final CommonQueryService commonQueryService;
    private final WorkOrderMaterialListService workOrderMaterialListService;
    private final WorkOrderMaterialListEnrichmentService workOrderMaterialListEnrichmentService;

    @Override
    public String getModelName() {
        return QueryConstants.ModelNames.WORK_ORDER_MATERIAL_LIST_MATERIAL;
    }

    @Override
    public WebPageResult<WorkOrderMaterialListMaterialVO> doWebSearchRead(QueryDTO<?> queryDTO) {
        return searchByMaterialsWithMaterialListLogic(queryDTO);
    }

    /**
     * 通过物料明细查询，并关联用料清单信息
     */
    private WebPageResult<WorkOrderMaterialListMaterialVO> searchByMaterialsWithMaterialListLogic(QueryDTO<?> queryDTO) {
        // 步骤1：分页查询用料清单物料明细实体
        Page<WorkOrderMaterialListMaterialEntity> materialPage = commonQueryService.queryByConditions(getModelName(), queryDTO,
                WorkOrderMaterialListMaterialEntity.class
        );

        List<String> queryAddition = queryDTO.getQueryAddition();
        List<WorkOrderMaterialListMaterialEntity> originalMaterials = materialPage.getRecords();

        if (CollectionUtils.isEmpty(originalMaterials)) {
            return createEmptyResult(materialPage);
        }

        // 步骤2：查询并增强用料清单信息
        List<WorkOrderMaterialListEntity> enhancedMaterialLists = queryAndEnhanceMaterialLists(originalMaterials, queryAddition);
        if (CollectionUtils.isEmpty(enhancedMaterialLists)) {
            return createEmptyResult(materialPage);
        }

        // 步骤3. 构建增强后的物料明细
        List<WorkOrderMaterialListMaterialEntity> enhancedMaterials = buildEnhancedMaterials(originalMaterials, enhancedMaterialLists);

        // 步骤4：转换为VO并设置z主对象信息
        List<WorkOrderMaterialListMaterialVO> materialVOs = convertToVOsWithInfo(enhancedMaterials, enhancedMaterialLists);

        // 步骤5：构建最终的分页结果
        return buildFinalResult(materialPage, materialVOs, originalMaterials, queryAddition);
    }

    private List<WorkOrderMaterialListMaterialEntity> buildEnhancedMaterials(List<WorkOrderMaterialListMaterialEntity> originalMaterials, List<WorkOrderMaterialListEntity> enhancedMaterialLists) {
        // 建立原始物料明细ID到增强后物料明细的映射关系
        Map<Integer, WorkOrderMaterialListMaterialEntity> enhancedMaterialMap = createEnhancedMaterialMap(enhancedMaterialLists);

        // 按照原始分页查询的顺序，提取增强后的物料明细
        List<WorkOrderMaterialListMaterialEntity> enhancedMaterials = new ArrayList<>();
        for (WorkOrderMaterialListMaterialEntity originalMaterial : originalMaterials) {
            WorkOrderMaterialListMaterialEntity enhancedMaterial = enhancedMaterialMap.get(originalMaterial.getId());
            if (enhancedMaterial != null) {
                enhancedMaterials.add(enhancedMaterial);
            } else {
                // 如果没找到增强后的数据，使用原始数据（理论上不应该出现）
                log.warn("未找到增强后的物料明细，物料ID：{}，生产工单用料清单ID：{}",
                        originalMaterial.getId(), originalMaterial.getMaterialListId());
                enhancedMaterials.add(originalMaterial);
            }
        }

        return enhancedMaterials;
    }

    private Map<Integer, WorkOrderMaterialListMaterialEntity> createEnhancedMaterialMap(List<WorkOrderMaterialListEntity> enhancedMaterialLists) {
        Map<Integer, WorkOrderMaterialListMaterialEntity> enhancedMaterialMap = new HashMap<>();
        for (WorkOrderMaterialListEntity entity : enhancedMaterialLists) {
            List<WorkOrderMaterialListMaterialEntity> enhancedMaterials = entity.getRelatedMaterialList();
            if (!CollectionUtils.isEmpty(enhancedMaterials)) {
                for (WorkOrderMaterialListMaterialEntity material : enhancedMaterials) {
                    enhancedMaterialMap.put(material.getId(), material);
                }
            }
        }
        return enhancedMaterialMap;
    }

    /**
     * 转换为VO并设置采购需求订单信息
     */
    private List<WorkOrderMaterialListMaterialVO> convertToVOsWithInfo(List<WorkOrderMaterialListMaterialEntity> enhancedMaterials,
                                                                       List<WorkOrderMaterialListEntity> enhancedRequests) {
        // 转换为 WorkOrderMaterialListMaterialVO
        List<WorkOrderMaterialListMaterialVO> materialVOs = JacksonUtil.convertArray(enhancedMaterials, WorkOrderMaterialListMaterialVO.class);
        // 建立采购需求订单ID到实体的映射
        Map<Integer, WorkOrderMaterialListEntity> requestEntitiesMap = enhancedRequests.stream()
                .collect(Collectors.toMap(WorkOrderMaterialListEntity::getMaterialListId, entity -> entity));

        // 为每个物料VO设置采购需求订单信息
        for (WorkOrderMaterialListMaterialVO materialVO : materialVOs) {
            WorkOrderMaterialListEntity entity = requestEntitiesMap.get(materialVO.getMaterialListId());
            if (entity != null) {
                WorkOrderMaterialListVO requestVO = JacksonUtil.convertObject(entity, WorkOrderMaterialListVO.class);
                // 清空物料明细列表，避免重复返回
                requestVO.setRelatedMaterialList(null);
                materialVO.setWorkOrderMaterialListVO(requestVO);
            }
        }
        UnitUtil.formatObj(materialVOs);
        return materialVOs;
    }

    /**
     * 查询并增强用料清单信息
     */
    private List<WorkOrderMaterialListEntity> queryAndEnhanceMaterialLists(List<WorkOrderMaterialListMaterialEntity> materials, List<String> queryAddition) {

        // 按用料清单ID分组
        Map<Integer, List<WorkOrderMaterialListMaterialEntity>> materialsByListId =
                materials.stream()
                        .filter(m -> m.getMaterialListId() != null)
                        .collect(Collectors.groupingBy(
                                WorkOrderMaterialListMaterialEntity::getMaterialListId,
                                LinkedHashMap::new,
                                Collectors.toList()
                        ));

        // 查询对应的用料清单基本信息
        List<Integer> listIds = new ArrayList<>(materialsByListId.keySet());
        List<WorkOrderMaterialListEntity> listEntities = workOrderMaterialListService.listByIds(listIds);

        if (CollectionUtils.isEmpty(listEntities)) {
            log.warn("未找到对应的生产工单用料清单，用料清单ID列表：{}", listIds);
            return new ArrayList<>();
        }

        // 设置基础显示名称
        workOrderMaterialListService.setNameForList(listEntities);

        // 调用现有的增强逻辑处理用料清单
        workOrderMaterialListEnrichmentService.setAdditionInfo(listEntities, queryAddition);

        return listEntities;
    }

    /**
     * 构建最终的分页结果
     */
    private WebPageResult<WorkOrderMaterialListMaterialVO> buildFinalResult(
            Page<WorkOrderMaterialListMaterialEntity> page,
            List<WorkOrderMaterialListMaterialVO> materialVOs,
            List<WorkOrderMaterialListMaterialEntity> materials,
            List<String> queryAddition) {

        // 构建返回结果
        WebPageResult<WorkOrderMaterialListMaterialVO> result = new WebPageResult<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(materialVOs);

        // 计算统计数据
        if (queryAddition.contains(QueryConstants.AdditionKeys.SUM)) {
            WorkOrderMaterialListPageDTO statisticsResult = workOrderMaterialListEnrichmentService.calculateMaterialStatistics(materials);
            result.setSum(statisticsResult);
        }

        return result;
    }

    /**
     * 创建空结果
     */
    private WebPageResult<WorkOrderMaterialListMaterialVO> createEmptyResult(Page<WorkOrderMaterialListMaterialEntity> page) {
        return new WebPageResult<>(page.getCurrent(), page.getSize(), page.getTotal());
    }
}
