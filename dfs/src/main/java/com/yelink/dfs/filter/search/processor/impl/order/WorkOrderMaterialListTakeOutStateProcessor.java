package com.yelink.dfs.filter.search.processor.impl.order;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.constant.order.MaterialListTakeOutStateEnum;
import com.yelink.dfs.service.order.WorkOrderMaterialListMaterialService;
import com.yelink.dfscommon.entity.dfs.WorkOrderMaterialListMaterialEntity;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.orm.search.processor.SpecialFieldProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 生产工单用料清单领料状态字段处理器
 * 处理用料清单模型中的领料状态字段，根据物料行的计划数量和实际数量计算领料状态
 *
 * @author AI Assistant
 * @date 2025/8/26
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class WorkOrderMaterialListTakeOutStateProcessor implements SpecialFieldProcessor {

    private static final String FIELD_NAME = "takeOutState";

    private final WorkOrderMaterialListMaterialService workOrderMaterialListMaterialService;

    @Override
    public boolean supports(String fieldName) {
        return FIELD_NAME.equals(fieldName);
    }

    @Override
    public boolean supports(String modelName, String fieldName) {
        // 只有生产工单用料清单模型才符合条件查询
        return FIELD_NAME.equals(fieldName) && (modelName.equals(QueryConstants.ModelNames.WORK_ORDER_MATERIAL_LIST)
        || modelName.equals(QueryConstants.ModelNames.WORK_ORDER_MATERIAL_LIST_MATERIAL));
    }

    @Override
    public ProcessResult process(QueryDTO.QueryCriteriaDTO criteria, List<QueryDTO.QueryCriteriaDTO> allFilters) {
        try {
            Object value = criteria.getValue();
            // 操作符
            String operator = criteria.getOperator();
            if (value == null) {
                log.warn("领料状态筛选条件值为空");
                return new ProcessResult(true);
            }

            // 解析领料状态值
            String takeOutStateName = parseTakeOutStateValue(value, operator);
            if (takeOutStateName == null) {
                log.warn("无效的领料状态筛选条件值: {}", value);
                return new ProcessResult(true);
            }

            List<QueryDTO.QueryCriteriaDTO> newFilters = new ArrayList<>();

            // 根据领料状态查询符合条件的用料清单ID
            Set<Integer> materialListIds = queryMaterialListIdsByTakeOutState(takeOutStateName);

            if (materialListIds.isEmpty()) {
                // 如果没有符合条件的用料清单，构造一个永远不匹配的条件
                QueryDTO.QueryCriteriaDTO emptyFilter = new QueryDTO.QueryCriteriaDTO();
                emptyFilter.setField("materialListId");
                emptyFilter.setOperator("in");
                emptyFilter.setValue(new ArrayList<>());
                emptyFilter.setLogic("and");
                newFilters.add(emptyFilter);
            } else {
                // 使用 IN 逻辑包含符合条件的用料清单
                QueryDTO.QueryCriteriaDTO includeFilter = new QueryDTO.QueryCriteriaDTO();
                includeFilter.setField("materialListId");
                includeFilter.setOperator("in");
                includeFilter.setValue(new ArrayList<>(materialListIds));
                includeFilter.setLogic("and");
                newFilters.add(includeFilter);
            }

            return new ProcessResult(true, newFilters);

        } catch (Exception e) {
            log.error("处理领料状态筛选条件时发生异常", e);
            return new ProcessResult(true); // 移除有问题的条件
        }
    }

    /**
     * 解析领料状态值
     * 根据操作符和值来判断最终的领料状态名称
     *
     * @param value 值
     * @param operator 操作符，支持 "=" 和 "!="
     * @return 解析后的领料状态名称
     */
    private String parseTakeOutStateValue(Object value, String operator) {
        // 先将值转换为领料状态名称
        String stateName = convertToTakeOutStateName(value);
        if (stateName == null) {
            return null;
        }

        // 根据操作符判断最终结果
        if ("ne_include_null".equals(operator)) {
            // 不等于操作，暂时不支持，直接返回null
            log.warn("领料状态筛选暂不支持不等于操作符: {}", operator);
            return null;
        } else {
            // "=" 或其他操作符，直接返回状态名称
            return stateName;
        }
    }

    /**
     * 将值转换为领料状态名称
     */
    private String convertToTakeOutStateName(Object value) {
        if (value instanceof String) {
            String stringValue = ((String) value).trim();
            // 验证是否为有效的领料状态名称
            for (MaterialListTakeOutStateEnum stateEnum : MaterialListTakeOutStateEnum.values()) {
                if (String.valueOf(stateEnum.getCode()).equals(stringValue)) {
                    return stateEnum.getName();
                }
            }
        }
        if (value instanceof Number) {
            int intValue = ((Number) value).intValue();
            // 根据编码获取状态名称
            String stateName = MaterialListTakeOutStateEnum.getNameByCode(intValue);
            if (stateName != null) {
                return stateName;
            }
        }
        return null;
    }

    /**
     * 根据领料状态查询符合条件的用料清单ID集合
     */
    private Set<Integer> queryMaterialListIdsByTakeOutState(String takeOutStateName) {
        // 查询所有用料清单的物料行
        List<WorkOrderMaterialListMaterialEntity> allMaterials = workOrderMaterialListMaterialService.list();

        if (CollectionUtils.isEmpty(allMaterials)) {
            return new HashSet<>();
        }

        // 按用料清单ID分组
        return allMaterials.stream()
                .collect(Collectors.groupingBy(WorkOrderMaterialListMaterialEntity::getMaterialListId))
                .entrySet().stream()
                .filter(entry -> {
                    // 计算每个用料清单的领料状态
                    String calculatedState = calculateTakeOutState(entry.getValue());
                    return takeOutStateName.equals(calculatedState);
                })
                .map(entry -> entry.getKey())
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    /**
     * 计算领料状态（参考 WorkOrderMaterialListImpl#getTakeOutState 方法）
     */
    private String calculateTakeOutState(List<WorkOrderMaterialListMaterialEntity> materialEntities) {
        if (CollectionUtils.isEmpty(materialEntities)) {
            return MaterialListTakeOutStateEnum.UNPICKED_MATERIALS.getName();
        }

        int size = materialEntities.size();
        int eligibleSize = 0;

        for (WorkOrderMaterialListMaterialEntity materialEntity : materialEntities) {
            BigDecimal actualQuantity = materialEntity.getActualQuantity();
            BigDecimal planQuantity = materialEntity.getPlanQuantity();

            // 处理null值
            if (actualQuantity == null) {
                actualQuantity = BigDecimal.ZERO;
            }
            if (planQuantity == null) {
                planQuantity = BigDecimal.ZERO;
            }

            if (actualQuantity.compareTo(planQuantity) >= 0) {
                eligibleSize++;
            }
        }

        if (size == eligibleSize) {
            return MaterialListTakeOutStateEnum.PICKED_MATERIALS.getName();
        } else if (eligibleSize > 0) {
            return MaterialListTakeOutStateEnum.PARTIAL_PICKED_MATERIALS.getName();
        } else {
            return MaterialListTakeOutStateEnum.UNPICKED_MATERIALS.getName();
        }
    }
}
