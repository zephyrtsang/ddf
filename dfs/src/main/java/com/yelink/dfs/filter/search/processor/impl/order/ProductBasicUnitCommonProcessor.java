package com.yelink.dfs.filter.search.processor.impl.order;

import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.orm.search.processor.SpecialFieldProcessor.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 生产基本单元字段处理器
 * 处理用户传值格式："workCenterType" + "_" + "productionBasicUnitId"
 * 即工作中心类型 + 生产基本单元id
 *
 * @author cwp
 * @date 2025/8/20
 */
@Component
@Slf4j
public abstract class ProductBasicUnitCommonProcessor {

    // 工作中心类型常量 - 与 WorkOrderExtendService.getBasicUnit() 返回的类型保持一致
    private static final String LINE_TYPE = "line";
    private static final String DEVICE_TYPE = "device";
    private static final String TEAM_TYPE = "team";

    public ProcessResult process(QueryDTO.QueryCriteriaDTO criteria, List<QueryDTO.QueryCriteriaDTO> allFilters, String field) {
        try {
            Object value = criteria.getValue();
            String operator = criteria.getOperator();

            if (value == null) {
                log.warn("生产基本单元筛选条件值为空");
                return new ProcessResult(true);
            }

            // 解析用户传值，支持单个值或数组
            List<String> valueList = parseValueList(value);
            if (valueList.isEmpty()) {
                log.warn("生产基本单元筛选条件值解析后为空");
                return new ProcessResult(true);
            }

            // 解析所有生产基本单元值
            List<ProductionBasicUnitInfo> unitInfoList = new ArrayList<>();
            for (String valueStr : valueList) {
                ProductionBasicUnitInfo unitInfo = parseProductionBasicUnitValue(valueStr);
                if (unitInfo != null) {
                    unitInfoList.add(unitInfo);
                } else {
                    log.warn("无效的生产基本单元筛选条件值: {}", valueStr);
                }
            }

            if (unitInfoList.isEmpty()) {
                log.warn("所有生产基本单元筛选条件值解析失败");
                return new ProcessResult(true);
            }

            // 根据操作符和工作中心类型生成对应的筛选条件
            List<QueryDTO.QueryCriteriaDTO> newFilters = createFiltersForProductionBasicUnits(unitInfoList, operator, field);

            return new ProcessResult(true, newFilters);

        } catch (Exception e) {
            log.error("处理生产基本单元筛选条件时发生异常", e);
            return new ProcessResult(true); // 移除有问题的条件
        }
    }

    /**
     * 解析值列表，支持单个值或数组
     *
     * @param value 用户传入的值
     * @return 解析后的值列表
     */
    private List<String> parseValueList(Object value) {
        List<String> valueList = new ArrayList<>();

        if (value instanceof String stringValue) {
            if (!StringUtils.isEmpty(stringValue.trim())) {
                valueList.add(stringValue.trim());
            }
        } else if (value instanceof List) {
            // 列表形式的值
            @SuppressWarnings("unchecked")
            List<Object> listValue = (List<Object>) value;
            for (Object item : listValue) {
                if (item != null) {
                    String itemStr = item.toString().trim();
                    if (!StringUtils.isEmpty(itemStr)) {
                        valueList.add(itemStr);
                    }
                }
            }
        } else {
            // 其他类型转换为字符串
            String valueStr = value.toString().trim();
            if (!StringUtils.isEmpty(valueStr)) {
                valueList.add(valueStr);
            }
        }

        return valueList;
    }

    /**
     * 解析生产基本单元值
     * 格式：workCenterType + "_" + productionBasicUnitId
     *
     * @param value 用户传入的值
     * @return 解析后的生产基本单元信息
     */
    private ProductionBasicUnitInfo parseProductionBasicUnitValue(String value) {
        if (StringUtils.isEmpty(value)) {
            return null;
        }

        // 按下划线分割
        String[] parts = value.split("_", 2);
        if (parts.length != 2) {
            log.warn("生产基本单元值格式不正确，应为 'workCenterType_productionBasicUnitId'，实际值: {}", value);
            return null;
        }

        String workCenterType = parts[0].trim();
        String unitIdStr = parts[1].trim();

        // 验证工作中心类型
        if (!isValidWorkCenterType(workCenterType)) {
            log.warn("不支持的工作中心类型: {}", workCenterType);
            return null;
        }

        // 解析生产基本单元ID
        int unitId;
        try {
            unitId = Integer.parseInt(unitIdStr);
        } catch (NumberFormatException e) {
            log.warn("无效的生产基本单元ID格式: {}", unitIdStr);
            return null;
        }

        return new ProductionBasicUnitInfo(workCenterType, unitId);
    }

    /**
     * 验证工作中心类型是否有效
     */
    private boolean isValidWorkCenterType(String workCenterType) {
        return LINE_TYPE.equals(workCenterType) ||
                DEVICE_TYPE.equals(workCenterType) ||
                TEAM_TYPE.equals(workCenterType);
    }

    /**
     * 根据多个生产基本单元信息创建筛选条件
     */
    private List<QueryDTO.QueryCriteriaDTO> createFiltersForProductionBasicUnits(List<ProductionBasicUnitInfo> unitInfoList, String operator, String field) {
        List<QueryDTO.QueryCriteriaDTO> filters = new ArrayList<>();

        // 按工作中心类型分组
        Map<String, List<Integer>> typeToIdsMap = new HashMap<>();
        for (ProductionBasicUnitInfo unitInfo : unitInfoList) {
            String workCenterType = unitInfo.getWorkCenterType();
            typeToIdsMap.computeIfAbsent(workCenterType, k -> new ArrayList<>()).add(unitInfo.getUnitId());
        }

        // 判断是否为否定操作符
        boolean isNegativeOperator = isNegativeOperator(operator);
        String targetOperator = determineTargetOperator(isNegativeOperator);

        // 收集所有关联单号
        List<String> allRelationNumbers = new ArrayList<>();

        // 为每种工作中心类型查询对应的关联单号
        for (Map.Entry<String, List<Integer>> entry : typeToIdsMap.entrySet()) {
            String workCenterType = entry.getKey();
            List<Integer> unitIds = entry.getValue();

            // 根据工作中心类型和生产基本单元ID查询关联单号
            List<String> relationNumbers = queryRelationNumbersByTypeAndIds(workCenterType, unitIds);
            if (!relationNumbers.isEmpty()) {
                allRelationNumbers.addAll(relationNumbers);
            } else {
                log.warn("未找到工作中心类型 {} 和生产基本单元ID {} 对应的工单", workCenterType, unitIds);
            }
        }

        // 如果找到了关联单号，创建以workOrderNumber为字段的筛选条件
        if (!allRelationNumbers.isEmpty()) {
            // 去重
            List<String> distinctRelationNumbers = allRelationNumbers.stream().distinct().collect(Collectors.toList());

            QueryDTO.QueryCriteriaDTO filter = new QueryDTO.QueryCriteriaDTO();
            filter.setField(field);
            filter.setOperator(targetOperator);
            filter.setValue(distinctRelationNumbers);
            filter.setLogic("and");
            filters.add(filter);
        } else {
            QueryDTO.QueryCriteriaDTO filter = new QueryDTO.QueryCriteriaDTO();
            filter.setField(field);
            filter.setOperator("is null");
            filter.setValue(null);
            filter.setLogic("and");
            filters.add(filter);
        }

        return filters;
    }

    /**
     * 根据工作中心类型和生产基本单元ID查询关联单号
     */
    public List<String> queryRelationNumbersByTypeAndIds(String workCenterType, List<Integer> unitIds) {
        try {
            List<String> relationNumbers = new ArrayList<>();

            // 根据工作中心类型调用不同的查询方法
            switch (workCenterType) {
                case LINE_TYPE, DEVICE_TYPE, TEAM_TYPE:
                    relationNumbers = queryRelationNumbers(workCenterType, unitIds);
                    break;
                default:
                    log.warn("未知的工作中心类型: {}", workCenterType);
                    break;
            }

            return relationNumbers;
        } catch (Exception e) {
            log.error("查询关联单号时发生异常，工作中心类型: {}, 生产基本单元ID: {}", workCenterType, unitIds, e);
            return new ArrayList<>();
        }
    }

    /**
     * 根据工作中心类型和生产基本单元ID查询关联单号
     */
    public abstract List<String> queryRelationNumbers(String workCenterType, List<Integer> unitIds);

    /**
     * 判断是否为否定操作符
     */
    private boolean isNegativeOperator(String operator) {
        return "ne_include_null".equals(operator) || "notin".equals(operator) || "!=".equals(operator);
    }

    /**
     * 确定目标操作符
     */
    private String determineTargetOperator(boolean isNegativeOperator) {
        if (isNegativeOperator) {
            return "notin";
        } else {
            // 对于 "="、"in" 或其他正向操作符，都使用 "in"
            return "in";
        }
    }

    /**
     * 生产基本单元信息封装类
     */
    private static class ProductionBasicUnitInfo {
        private final String workCenterType;
        private final Integer unitId;

        public ProductionBasicUnitInfo(String workCenterType, Integer unitId) {
            this.workCenterType = workCenterType;
            this.unitId = unitId;
        }

        public String getWorkCenterType() {
            return workCenterType;
        }

        public Integer getUnitId() {
            return unitId;
        }
    }
}
