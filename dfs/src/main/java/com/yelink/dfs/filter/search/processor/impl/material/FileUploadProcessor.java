package com.yelink.dfs.filter.search.processor.impl.material;

import com.yelink.dfs.constant.AppendixTypeEnum;
import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.service.common.AppendixService;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.orm.search.processor.SpecialFieldProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 文件上传字段处理器
 * 处理物料模型中的是否上传附件字段，根据附件表查询有/无附件的物料ID
 *
 * @author cwp
 * @date 2025/8/20
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class FileUploadProcessor implements SpecialFieldProcessor {

    private static final String FIELD_NAME = "uploadFile";

    private final AppendixService appendixService;

    @Override
    public boolean supports(String fieldName) {
        return FIELD_NAME.equals(fieldName);
    }

    @Override
    public boolean supports(String modelName, String fieldName) {
        if (StringUtils.isEmpty(fieldName)) {
            return false;
        }
        // 只有物料模型才符合条件查询
        return FIELD_NAME.equals(fieldName) && modelName.equals(QueryConstants.ModelNames.MATERIAL);
    }

    @Override
    public ProcessResult process(QueryDTO.QueryCriteriaDTO criteria, List<QueryDTO.QueryCriteriaDTO> allFilters) {
        try {
            Object value = criteria.getValue();
            // 操作符
            String operator = criteria.getOperator();
            if (value == null) {
                log.warn("文件上传筛选条件值为空");
                return new ProcessResult(true);
            }

            // 解析布尔值
            Boolean uploadFile = parseUploadFileValue(value, operator);
            if (uploadFile == null) {
                log.warn("无效的文件上传筛选条件值: {}", value);
                return new ProcessResult(true);
            }

            List<QueryDTO.QueryCriteriaDTO> newFilters = new ArrayList<>();

            if (uploadFile) {
                // 查询有附件的物料ID
                Set<Integer> materialIdsWithFiles = queryMaterialIdsWithFiles();
                if (materialIdsWithFiles.isEmpty()) {
                    // 如果没有任何物料有附件，构造一个永远不匹配的条件
                    QueryDTO.QueryCriteriaDTO emptyFilter = new QueryDTO.QueryCriteriaDTO();
                    emptyFilter.setField("id");
                    emptyFilter.setOperator("in");
                    emptyFilter.setValue(new ArrayList<>());
                    emptyFilter.setLogic("and");
                    newFilters.add(emptyFilter);
                } else {
                    // 使用 IN 逻辑包含有附件的物料
                    QueryDTO.QueryCriteriaDTO includeFilter = new QueryDTO.QueryCriteriaDTO();
                    includeFilter.setField("id");
                    includeFilter.setOperator("in");
                    includeFilter.setValue(new ArrayList<>(materialIdsWithFiles));
                    includeFilter.setLogic("and");
                    newFilters.add(includeFilter);
                }
            } else {
                // 查询有附件的物料ID，然后排除它们
                Set<Integer> materialIdsWithFiles = queryMaterialIdsWithFiles();
                if (!materialIdsWithFiles.isEmpty()) {
                    // 使用 NOT IN 逻辑排除有附件的物料
                    QueryDTO.QueryCriteriaDTO excludeFilter = new QueryDTO.QueryCriteriaDTO();
                    excludeFilter.setField("id");
                    excludeFilter.setOperator("notin");
                    excludeFilter.setValue(new ArrayList<>(materialIdsWithFiles));
                    excludeFilter.setLogic("and");
                    newFilters.add(excludeFilter);
                }
                // 如果没有任何物料有附件，说明所有物料都是无附件状态，不需要额外筛选
            }

            return new ProcessResult(true, newFilters);

        } catch (Exception e) {
            log.error("处理文件上传筛选条件时发生异常", e);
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
     * 查询有附件的物料ID集合
     */
    private Set<Integer> queryMaterialIdsWithFiles() {
        List<AppendixEntity> appendixEntities = appendixService.lambdaQuery()
                .eq(AppendixEntity::getType, AppendixTypeEnum.MATERIAL_APPENDIX.getCode())
                .select(AppendixEntity::getRelateId)
                .list();

        if (CollectionUtils.isEmpty(appendixEntities)) {
            return new HashSet<>();
        }

        return appendixEntities.stream()
                .map(AppendixEntity::getRelateId)
                .filter(relateId -> relateId != null && !relateId.trim().isEmpty())
                .map(relateId -> {
                    try {
                        return Integer.valueOf(relateId);
                    } catch (NumberFormatException e) {
                        log.warn("无效的物料ID格式: {}", relateId);
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }
}
