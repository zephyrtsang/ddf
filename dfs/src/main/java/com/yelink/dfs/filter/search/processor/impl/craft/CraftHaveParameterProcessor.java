package com.yelink.dfs.filter.search.processor.impl.craft;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.entity.product.ProcessParameterConfigEntity;
import com.yelink.dfs.service.product.ProcessParameterConfigService;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.orm.search.processor.SpecialFieldProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 工艺字段处理器
 *
 * @author cwp
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class CraftHaveParameterProcessor implements SpecialFieldProcessor {

    private static final String FIELD_NAME = "haveProcessParameter";

    private final ProcessParameterConfigService processParameterConfigService;

    @Override
    public boolean supports(String fieldName) {
        return FIELD_NAME.equals(fieldName);
    }

    @Override
    public boolean supports(String modelName, String fieldName) {
        if (StringUtils.isEmpty(fieldName)) {
            return false;
        }

        // 获取最后一个点后面的字段名
        String lastFieldName = fieldName;
        int lastDotIndex = fieldName.lastIndexOf('.');
        if (lastDotIndex >= 0 && lastDotIndex < fieldName.length() - 1) {
            lastFieldName = fieldName.substring(lastDotIndex + 1);
        }
        // 只有工艺模型才符合条件查询
        return FIELD_NAME.equals(lastFieldName) && (modelName.equals(QueryConstants.ModelNames.CRAFT) || modelName.equals(QueryConstants.ModelNames.CRAFT_TEMPLATE));
    }

    @Override
    public ProcessResult process(QueryDTO.QueryCriteriaDTO criteria, List<QueryDTO.QueryCriteriaDTO> allFilters) {
        try {
            Object value = criteria.getValue();
            // 操作符
            String operator = criteria.getOperator();
            if (value == null) {
                log.warn("工艺参数筛选条件值为空");
                return new ProcessResult(true);
            }

            // 解析布尔值
            Boolean uploadFile = parseUploadFileValue(value, operator);
            if (uploadFile == null) {
                log.warn("无效的工艺参数筛选条件值: {}", value);
                return new ProcessResult(true);
            }

            List<QueryDTO.QueryCriteriaDTO> newFilters = new ArrayList<>();

            if (uploadFile) {
                // 查询有参数的工艺ID
                Set<Integer> ids = queryIdsWithParameter();
                if (ids.isEmpty()) {
                    // 如果没有任何工艺有参数，构造一个永远不匹配的条件
                    QueryDTO.QueryCriteriaDTO emptyFilter = new QueryDTO.QueryCriteriaDTO();
                    emptyFilter.setField("craftId");
                    emptyFilter.setOperator("in");
                    emptyFilter.setValue(new ArrayList<>());
                    emptyFilter.setLogic("and");
                    newFilters.add(emptyFilter);
                } else {
                    // 使用 IN 逻辑包含有参数的工艺
                    QueryDTO.QueryCriteriaDTO includeFilter = new QueryDTO.QueryCriteriaDTO();
                    includeFilter.setField("craftId");
                    includeFilter.setOperator("in");
                    includeFilter.setValue(new ArrayList<>(ids));
                    includeFilter.setLogic("and");
                    newFilters.add(includeFilter);
                }
            } else {
                // 查询有参数的工艺ID，然后排除它们
                Set<Integer> materialIdsWithFiles = queryIdsWithParameter();
                if (!materialIdsWithFiles.isEmpty()) {
                    // 使用 NOT IN 逻辑排除有参数的工艺
                    QueryDTO.QueryCriteriaDTO excludeFilter = new QueryDTO.QueryCriteriaDTO();
                    excludeFilter.setField("craftId");
                    excludeFilter.setOperator("notin");
                    excludeFilter.setValue(new ArrayList<>(materialIdsWithFiles));
                    excludeFilter.setLogic("and");
                    newFilters.add(excludeFilter);
                }
                // 如果没有任何工艺有参数，说明所有工艺都是无参数状态，不需要额外筛选
            }

            return new ProcessResult(true, newFilters);

        } catch (Exception e) {
            log.error("处理工艺参数条件时发生异常", e);
            return new ProcessResult(true); // 移除有问题的条件
        }
    }

    /**
     * 解析上传文件值
     * 根据操作符和值来判断最终的布尔结果
     *
     * @param value 值
     * @param operator 操作符，支持 "=" 和 "!="
     * @return 解析后的布尔值
     */
    private Boolean parseUploadFileValue(Object value, String operator) {
        // 先将值转换为布尔值
        Boolean booleanValue = convertToBoolean(value);
        if (booleanValue == null) {
            return null;
        }

        // 根据操作符判断最终结果
        if ("ne_include_null".equals(operator)) {
            // != 0 表示不等于false，即为true
            // != 1 表示不等于true，即为false
            return !booleanValue;
        } else {
            // "=" 或其他操作符，直接返回布尔值
            return booleanValue;
        }
    }

    /**
     * 将值转换为布尔值
     */
    private Boolean convertToBoolean(Object value) {
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        if (value instanceof String) {
            String stringValue = ((String) value).trim().toLowerCase();
            if ("true".equals(stringValue) || "1".equals(stringValue)) {
                return true;
            }
            if ("false".equals(stringValue) || "0".equals(stringValue)) {
                return false;
            }
        }
        if (value instanceof Number) {
            int intValue = ((Number) value).intValue();
            return intValue != 0;
        }
        return null;
    }

    /**
     * 查询有工艺参数的的工艺ID集合
     */
    private Set<Integer> queryIdsWithParameter() {
        return processParameterConfigService.lambdaQuery()
                .select(ProcessParameterConfigEntity::getCraftId)
                .list().stream()
                .map(ProcessParameterConfigEntity::getCraftId)
                .collect(Collectors.toSet());
    }
}
