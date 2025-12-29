package com.yelink.dfs.filter.search.processor.impl.order;

import com.yelink.dfs.service.common.config.OrderPushDownIdentifierService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.PushDownIdentifierTypeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.pushdown.PushDownIdentifierStateEnum;
import com.yelink.dfscommon.entity.dfs.OrderPushDownIdentifierEntity;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.orm.search.processor.SpecialFieldProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 下推标识字段处理器
 * 处理形如 "saleOrder.productOrder.noPushDown" 格式的下推标识筛选条件
 *
 * @author cwp
 * @date 2025/8/20
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class PushdownIdentifierProcessor implements SpecialFieldProcessor {

    private static final String FIELD_NAME = "pushDownIdentifier";
    private static final String IDENTIFIER_SEPARATOR = ".";
    private static final String WORK_ORDER_ID_FIELD = "workOrderId";
    private static final String ID_FIELD = "id";
    private static final String WORK_ORDER_TYPE = "workOrder";

    private final OrderPushDownIdentifierService orderPushDownIdentifierService;

    @Override
    public boolean supports(String fieldName) {
        return FIELD_NAME.equals(fieldName);
    }

    @Override
    public ProcessResult process(QueryDTO.QueryCriteriaDTO criteria, List<QueryDTO.QueryCriteriaDTO> allFilters) {
        // 检查是否有多个 pushDownIdentifier 条件
        long pushDownCount = allFilters.stream()
                .filter(filter -> filter.getField() != null && filter.getField().contains(FIELD_NAME)).count();

        if (pushDownCount > 1) {
            throw new ResponseException("不支持多个下推标识筛选条件，请使用单个条件进行查询");
        }
        // 检查是否有其他pushDownIdentifier条件，如果有，则只处理第一个，避免重复处理
        List<QueryDTO.QueryCriteriaDTO> pushdownFilters = allFilters.stream()
                .filter(filter -> FIELD_NAME.equals(filter.getField()))
                .collect(Collectors.toList());

        // 如果当前条件不是第一个pushDownIdentifier条件，则跳过处理
        if (pushdownFilters.size() > 1 && !pushdownFilters.get(0).equals(criteria)) {
            return new SpecialFieldProcessor.ProcessResult(true); // 移除当前条件，由第一个条件统一处理
        }

        // 收集所有pushDownIdentifier条件的值和逻辑关系，只处理 in 操作
        List<ConditionInfo> allConditions = new ArrayList<>();
        for (int i = 0; i < pushdownFilters.size(); i++) {
            QueryDTO.QueryCriteriaDTO filter = pushdownFilters.get(i);
            Object value = filter.getValue();
            String operator = filter.getOperator();
            String logic = filter.getLogic();

            // 只处理 in 操作符
            if (!"=".equals(operator)) {
                log.warn("下推标识筛选只支持 = 操作符，跳过操作符: {}", operator);
                continue;
            }

            if (value == null) {
                log.warn("下推标识筛选条件值为空");
                continue;
            }

            List<String> identifierValues = parseIdentifierValues(value);
            if (!identifierValues.isEmpty()) {
                // 最后一个条件忽略拼接条件
                String finalLogic = (i == pushdownFilters.size() - 1) ? null : logic;
                allConditions.add(new ConditionInfo(identifierValues, operator, finalLogic));
            }
        }

        if (allConditions.isEmpty()) {
            log.warn("所有下推标识筛选条件解析后为空");
            return new SpecialFieldProcessor.ProcessResult(true);
        }

        // 处理 in 操作的筛选逻辑
        return processInConditions(allConditions);
    }

    /**
     * 处理 in 操作的条件
     */
    private ProcessResult processInConditions(List<ConditionInfo> allConditions) {
        List<QueryDTO.QueryCriteriaDTO> newFilters = new ArrayList<>();
        String sourceTypeCode = null;

        // 首先按下推类型分组（相同的 sourceType.targetType 为一组）
        Map<String, List<ConditionInfo>> typeGroups = groupConditionsByPushDownType(allConditions);

        log.debug("按下推类型分组结果：共{}个类型", typeGroups.size());
        for (Map.Entry<String, List<ConditionInfo>> entry : typeGroups.entrySet()) {
            log.debug("类型{}：包含{}个条件", entry.getKey(), entry.getValue().size());
        }

        // 统一处理单个或多个类型组的情况
        log.debug("处理下推类型查询，共{}个类型", typeGroups.size());

        // 检查是否所有条件都来自不同的原始条件（即多个独立的pushDownIdentifier条件）
        boolean isMultipleIndependentConditions = checkIfMultipleIndependentConditions(allConditions);

        // 确定原单据类型（从第一个条件中提取）
        String sourceType = extractSourceTypeFromConditions(allConditions);
        String fieldName = getFieldNameBySourceType(sourceType);
        log.debug("原单据类型：{}，使用字段：{}", sourceType, fieldName);

        // 收集所有类型组的工单ID，区分in和notin操作
        List<FilterCondition> allTypeFilterConditions = new ArrayList<>();

        for (Map.Entry<String, List<ConditionInfo>> typeEntry : typeGroups.entrySet()) {
            String pushDownType = typeEntry.getKey();
            List<ConditionInfo> typeConditions = typeEntry.getValue();

            // 处理每个类型组的条件，获取过滤条件
            List<QueryDTO.QueryCriteriaDTO> typeFilters = processMultiTypeConditions(pushDownType, typeConditions, fieldName);

            // 检查是否包含所有状态的标记
            if (containsAllStatesMarker(typeFilters)) {
                log.debug("类型{}：包含所有状态，直接返回不添加任何过滤条件", pushDownType);
                return new SpecialFieldProcessor.ProcessResult(true); // 直接返回，不添加任何过滤条件
            }

            // 从过滤条件中提取工单ID和操作符信息
            FilterCondition filterCondition = extractFilterConditionFromFilters(typeFilters);
            if (filterCondition != null && !filterCondition.workOrderIds.isEmpty()) {
                allTypeFilterConditions.add(filterCondition);
                log.debug("类型{}：提取到{}个工单ID，操作符：{}", pushDownType, filterCondition.workOrderIds.size(), filterCondition.operator);
            }
        }

        // 根据逻辑关系进行集合运算，考虑in和notin操作符
        if (!allTypeFilterConditions.isEmpty()) {
            QueryDTO.QueryCriteriaDTO resultFilter = performSetOperations(allTypeFilterConditions, isMultipleIndependentConditions, fieldName);
            if (resultFilter != null) {
                newFilters.add(resultFilter);
            }
        } else {
            // 没有任何有效的过滤条件，可能是所有类型组都包含全部状态
            log.debug("没有提取到任何过滤条件，可能所有类型组都包含全部状态");
        }

        return new ProcessResult(true, newFilters);
    }

    /**
     * 按下推类型分组条件
     * 相同的 sourceType.targetType 为一组
     */
    private Map<String, List<ConditionInfo>> groupConditionsByPushDownType(List<ConditionInfo> allConditions) {
        Map<String, List<ConditionInfo>> typeGroups = new LinkedHashMap<>();

        for (ConditionInfo condition : allConditions) {
            // 按类型分组，一个条件可能包含多个不同类型的标识符
            Map<String, List<String>> conditionTypeGroups = new LinkedHashMap<>();

            // 先将当前条件的标识符按类型分组
            for (String identifierValue : condition.identifierValues) {
                String pushDownType = extractPushDownType(identifierValue);
                if (pushDownType != null) {
                    conditionTypeGroups.computeIfAbsent(pushDownType, k -> new ArrayList<>()).add(identifierValue);
                }
            }

            // 为每个类型创建独立的ConditionInfo
            for (Map.Entry<String, List<String>> typeEntry : conditionTypeGroups.entrySet()) {
                String pushDownType = typeEntry.getKey();
                List<String> typeIdentifiers = typeEntry.getValue();

                // 创建只包含当前类型标识符的新ConditionInfo
                ConditionInfo typeCondition = new ConditionInfo(typeIdentifiers, condition.operator, condition.logic);
                typeGroups.computeIfAbsent(pushDownType, k -> new ArrayList<>()).add(typeCondition);
            }
        }

        return typeGroups;
    }

    /**
     * 检查是否为多个独立的条件
     * 如果每个ConditionInfo只包含一个标识符值，则认为是多个独立条件
     */
    private boolean checkIfMultipleIndependentConditions(List<ConditionInfo> allConditions) {
        if (allConditions.size() <= 1) {
            return false;
        }

        // 如果每个条件都只包含一个标识符值，则认为是多个独立条件
        for (ConditionInfo condition : allConditions) {
            if (condition.identifierValues.size() > 1) {
                return false; // 有条件包含多个值，说明是单个条件内的多个值
            }
        }

        return true; // 所有条件都只包含一个值，说明是多个独立条件
    }

    /**
     * 过滤条件信息，包含工单ID集合和操作符
     */
    private static class FilterCondition {
        Set<Integer> workOrderIds;
        String operator; // "in" 或 "notin"

        FilterCondition(Set<Integer> workOrderIds, String operator) {
            this.workOrderIds = workOrderIds;
            this.operator = operator;
        }
    }

    /**
     * 从过滤条件中提取FilterCondition信息
     */
    private FilterCondition extractFilterConditionFromFilters(List<QueryDTO.QueryCriteriaDTO> filters) {
        for (QueryDTO.QueryCriteriaDTO filter : filters) {
            // 检查字段名是否为workOrderId或id，且操作符为in或notin
            if ((WORK_ORDER_ID_FIELD.equals(filter.getField()) || ID_FIELD.equals(filter.getField()))
                && ("in".equals(filter.getOperator()) || "notin".equals(filter.getOperator()))) {

                Set<Integer> ids = new HashSet<>();
                Object value = filter.getValue();
                if (value instanceof List) {
                    @SuppressWarnings("unchecked")
                    List<Object> valueList = (List<Object>) value;
                    for (Object item : valueList) {
                        if (item instanceof Integer) {
                            ids.add((Integer) item);
                        } else if (item instanceof String) {
                            try {
                                ids.add(Integer.valueOf((String) item));
                            } catch (NumberFormatException e) {
                                log.warn("无法转换ID: {}", item);
                            }
                        }
                    }
                }

                if (!ids.isEmpty()) {
                    return new FilterCondition(ids, filter.getOperator());
                }
            }
        }

        return null;
    }

    /**
     * 根据原单据类型确定字段名
     */
    private String getFieldNameBySourceType(String sourceType) {
        if (WORK_ORDER_TYPE.equals(sourceType)) {
            return WORK_ORDER_ID_FIELD;
        } else {
            return ID_FIELD;
        }
    }

    /**
     * 从条件中提取原单据类型
     */
    private String extractSourceTypeFromConditions(List<ConditionInfo> conditions) {
        for (ConditionInfo condition : conditions) {
            for (String identifierValue : condition.identifierValues) {
                String[] parts = identifierValue.split("\\" + IDENTIFIER_SEPARATOR);
                if (parts.length >= 1) {
                    return parts[0]; // 返回第一个部分作为原单据类型
                }
            }
        }
        return WORK_ORDER_TYPE; // 默认返回工单类型
    }

    /**
     * 提取下推类型（sourceType.targetType）
     */
    private String extractPushDownType(String identifierValue) {
        String[] parts = identifierValue.split("\\" + IDENTIFIER_SEPARATOR);
        if (parts.length == 3) {
            return parts[0] + "." + parts[1]; // sourceType.targetType
        }
        return null;
    }





    /**
     * 处理多类型情况下的单个类型组条件
     */
    private List<QueryDTO.QueryCriteriaDTO> processMultiTypeConditions(String pushDownType, List<ConditionInfo> conditions, String fieldName) {
        List<QueryDTO.QueryCriteriaDTO> filters = new ArrayList<>();

        // 检查逻辑关系
        boolean hasAndRelation = false;
        for (int i = 0; i < conditions.size() - 1; i++) {
            String logic = conditions.get(i).logic;
            if ("and".equals(logic)) {
                hasAndRelation = true;
                break;
            }
        }

        // 如果同类型条件之间有AND关系，返回 is null 条件
        if (hasAndRelation) {
            log.debug("类型{}：存在AND关系，返回 is null 条件", pushDownType);
            QueryDTO.QueryCriteriaDTO nullFilter = new QueryDTO.QueryCriteriaDTO();
            nullFilter.setField(fieldName);
            nullFilter.setOperator("is null");
            nullFilter.setValue(null);
            filters.add(nullFilter);
            return filters;
        }

        // 收集所有涉及的下推状态
        Set<String> requestedStates = new HashSet<>();
        for (ConditionInfo condition : conditions) {
            for (String identifierValue : condition.identifierValues) {
                ProcessedIdentifier processed = parseIdentifierValue(identifierValue);
                if (processed != null) {
                    requestedStates.add(processed.pushDownState);
                }
            }
        }

        log.debug("类型{}：请求的状态有：{}", pushDownType, requestedStates);

        // 定义所有可能的状态
        Set<String> allStates = Set.of(
            PushDownIdentifierStateEnum.NO_PUSH_DOWN.getCode(),
            PushDownIdentifierStateEnum.PART_PUSH_DOWN.getCode(),
            PushDownIdentifierStateEnum.ALL_PUSH_DOWN.getCode()
        );

        // 如果包含所有三个状态，不处理，返回特殊标记
        if (requestedStates.containsAll(allStates)) {
            log.debug("类型{}：包含所有三个状态，不处理", pushDownType);
            // 返回一个特殊的过滤条件作为标记
            QueryDTO.QueryCriteriaDTO allStatesMarker = new QueryDTO.QueryCriteriaDTO();
            allStatesMarker.setField("__ALL_STATES_MARKER__");
            allStatesMarker.setOperator("all");
            allStatesMarker.setValue(null);
            filters.add(allStatesMarker);
            return filters;
        }

        // 直接查询请求的状态对应的工单ID
        Set<Integer> includeIds = new HashSet<>();
        String sourceOrderType = mapOrderTypeCode(pushDownType.split("\\.")[0]);
        String targetOrderType = mapOrderTypeCode(pushDownType.split("\\.")[1]);

        // 先收集所有非noPushDown状态的工单ID
        Set<Integer> otherStateIds = new HashSet<>();
        for (String requestedState : requestedStates) {
            if (!PushDownIdentifierStateEnum.NO_PUSH_DOWN.getCode().equals(requestedState)) {
                Set<Integer> stateIds = queryMaterialIdsByStateAndType(sourceOrderType, targetOrderType, requestedState);
                otherStateIds.addAll(stateIds);
                includeIds.addAll(stateIds);
                log.debug("类型{}：状态{}查询到{}个工单", pushDownType, requestedState, stateIds.size());
            }
        }

        // 处理noPushDown状态
        if (requestedStates.contains(PushDownIdentifierStateEnum.NO_PUSH_DOWN.getCode())) {
            // noPushDown状态：查询所有已下推的工单，然后排除掉其他状态已包含的工单
            Set<Integer> partPushDownIds = queryMaterialIdsByStateAndType(sourceOrderType, targetOrderType,
                PushDownIdentifierStateEnum.PART_PUSH_DOWN.getCode());
            Set<Integer> allPushDownIds = queryMaterialIdsByStateAndType(sourceOrderType, targetOrderType,
                PushDownIdentifierStateEnum.ALL_PUSH_DOWN.getCode());

            Set<Integer> allPushedIds = new HashSet<>();
            allPushedIds.addAll(partPushDownIds);
            allPushedIds.addAll(allPushDownIds);

            // 从所有已下推的工单中排除掉其他状态已经包含的工单
            allPushedIds.removeAll(otherStateIds);

            if (!allPushedIds.isEmpty()) {
                QueryDTO.QueryCriteriaDTO excludeFilter = new QueryDTO.QueryCriteriaDTO();
                excludeFilter.setField(fieldName);
                excludeFilter.setOperator("notin");
                excludeFilter.setValue(new ArrayList<>(allPushedIds));
                filters.add(excludeFilter);
                log.debug("类型{}：noPushDown状态，排除{}个已下推工单（已减去其他状态包含的{}个工单）",
                    pushDownType, allPushedIds.size(), otherStateIds.size());
            }
        }

        // 如果有需要包含的工单ID，添加in条件
        if (!includeIds.isEmpty()) {
            QueryDTO.QueryCriteriaDTO includeFilter = new QueryDTO.QueryCriteriaDTO();
            includeFilter.setField(fieldName);
            includeFilter.setOperator("in");
            includeFilter.setValue(new ArrayList<>(includeIds));
            filters.add(includeFilter);
            log.debug("类型{}：构建包含条件，包含{}个工单", pushDownType, includeIds.size());
        }

        return filters;
    }









    /**
     * 解析下推标识值
     * 格式: 上游单据类型.下游单据类型.下推状态
     * 例如: saleOrder.productOrder.noPushDown
     */
    private ProcessedIdentifier parseIdentifierValue(String identifierValue) {
        String[] parts = identifierValue.split("\\" + IDENTIFIER_SEPARATOR);
        if (parts.length != 3) {
            return null;
        }

        String sourceOrderType = mapOrderTypeCode(parts[0]);
        String targetOrderType = mapOrderTypeCode(parts[1]);
        String pushDownState = mapPushDownState(parts[2]);

        if (sourceOrderType == null || targetOrderType == null || pushDownState == null) {
            return null;
        }

        return new ProcessedIdentifier(sourceOrderType, targetOrderType, pushDownState);
    }

    /**
     * 映射单据类型代码
     */
    private String mapOrderTypeCode(String typeCode) {
        switch (typeCode.toLowerCase()) {
            case "workorder":
                return PushDownIdentifierTypeEnum.WORK_ORDER.getTypeCode();
            case "workordermateriallist":
                return PushDownIdentifierTypeEnum.WORK_ORDER_MATERIAL_LIST.getTypeCode();
            default:
                return typeCode; // 保持原值，可能是直接的类型代码
        }
    }

    /**
     * 映射下推状态代码
     */
    private String mapPushDownState(String stateCode) {
        switch (stateCode.toLowerCase()) {
            case "nopushdown":
                return PushDownIdentifierStateEnum.NO_PUSH_DOWN.getCode();
            case "partpushdown":
                return PushDownIdentifierStateEnum.PART_PUSH_DOWN.getCode();
            case "allpushdown":
                return PushDownIdentifierStateEnum.ALL_PUSH_DOWN.getCode();
            default:
                return stateCode; // 保持原值，可能是直接的状态代码
        }
    }

    /**
     * 查询已下推的物料行ID（包括已下推和部分下推状态）
     */
    private Set<Integer> queryPushedMaterialIds(String sourceOrderType, String targetOrderType) {
        List<OrderPushDownIdentifierEntity> identifiers = orderPushDownIdentifierService.lambdaQuery()
                .eq(OrderPushDownIdentifierEntity::getOrderType, sourceOrderType)
                .eq(OrderPushDownIdentifierEntity::getTargetOrderType, targetOrderType)
                .list();

        if (CollectionUtils.isEmpty(identifiers)) {
            return new HashSet<>();
        }

        return identifiers.stream()
                .map(OrderPushDownIdentifierEntity::getOrderMaterialId).map(Integer::valueOf)
                .collect(Collectors.toSet());
    }

    /**
     * 根据下推标识状态查询物料行ID
     */
    private Set<Integer> queryMaterialIdsByState(ProcessedIdentifier identifier) {
        List<OrderPushDownIdentifierEntity> identifiers = orderPushDownIdentifierService.lambdaQuery()
                .eq(OrderPushDownIdentifierEntity::getOrderType, identifier.sourceOrderType)
                .eq(OrderPushDownIdentifierEntity::getTargetOrderType, identifier.targetOrderType)
                .eq(OrderPushDownIdentifierEntity::getState, identifier.pushDownState)
                .list();

        if (CollectionUtils.isEmpty(identifiers)) {
            return new HashSet<>();
        }

        return identifiers.stream()
                .map(OrderPushDownIdentifierEntity::getOrderMaterialId).map(Integer::valueOf)
                .collect(Collectors.toSet());
    }

    /**
     * 根据下推状态和类型查询物料行ID
     */
    private Set<Integer> queryMaterialIdsByStateAndType(String sourceOrderType, String targetOrderType, String state) {
        List<OrderPushDownIdentifierEntity> identifiers = orderPushDownIdentifierService.lambdaQuery()
                .eq(OrderPushDownIdentifierEntity::getOrderType, sourceOrderType)
                .eq(OrderPushDownIdentifierEntity::getTargetOrderType, targetOrderType)
                .eq(OrderPushDownIdentifierEntity::getState, state)
                .list();

        if (CollectionUtils.isEmpty(identifiers)) {
            return new HashSet<>();
        }

        return identifiers.stream()
                .map(OrderPushDownIdentifierEntity::getOrderMaterialId).map(Integer::valueOf)
                .collect(Collectors.toSet());
    }

    /**
     * 解析标识符值列表
     */
    private List<String> parseIdentifierValues(Object value) {
        List<String> identifierValues = new ArrayList<>();

        if (value instanceof String stringValue) {
            if (stringValue.contains(Constants.SEP)) {
                // 逗号分隔的多个值
                for (String item : stringValue.split(Constants.SEP)) {
                    if (!item.trim().isEmpty()) {
                        identifierValues.add(item.trim());
                    }
                }
            } else {
                identifierValues.add(stringValue);
            }
        } else if (value instanceof List) {
            // 列表形式的值
            @SuppressWarnings("unchecked")
            List<Object> listValue = (List<Object>) value;
            identifierValues = listValue.stream()
                    .map(Object::toString)
                    .filter(s -> !s.trim().isEmpty())
                    .collect(Collectors.toList());
        } else {
            identifierValues.add(value.toString());
        }

        return identifierValues;
    }

    /**
     * 条件信息
     */
    private record ConditionInfo(List<String> identifierValues, String operator, String logic) {
    }

    /**
     * 已处理的下推标识
     */
    private record ProcessedIdentifier(String sourceOrderType, String targetOrderType, String pushDownState) {
    }

    /**
     * 执行集合运算，处理in和notin操作符的组合
     */
    private QueryDTO.QueryCriteriaDTO performSetOperations(List<FilterCondition> filterConditions,
                                                           boolean isMultipleIndependentConditions,
                                                           String fieldName) {
        if (filterConditions.size() == 1) {
            // 只有一个过滤条件，直接使用
            FilterCondition condition = filterConditions.get(0);
            log.debug("单个过滤条件，操作符：{}，工单数：{}", condition.operator, condition.workOrderIds.size());

            QueryDTO.QueryCriteriaDTO filter = new QueryDTO.QueryCriteriaDTO();
            filter.setField(fieldName);
            filter.setOperator(condition.operator);
            filter.setValue(new ArrayList<>(condition.workOrderIds));
            return filter;
        }

        // 多个过滤条件的情况
        if (isMultipleIndependentConditions) {
            // 多个独立条件，需要取交集
            return performIntersectionOperation(filterConditions, fieldName);
        } else {
            // 单个条件内的多个值，需要取并集
            return performUnionOperation(filterConditions, fieldName);
        }
    }

    /**
     * 执行交集运算（AND关系）
     */
    private QueryDTO.QueryCriteriaDTO performIntersectionOperation(List<FilterCondition> filterConditions, String fieldName) {
        // 分离in和notin条件
        List<Set<Integer>> inConditions = new ArrayList<>();
        List<Set<Integer>> notinConditions = new ArrayList<>();

        for (FilterCondition condition : filterConditions) {
            if ("in".equals(condition.operator)) {
                inConditions.add(condition.workOrderIds);
            } else if ("notin".equals(condition.operator)) {
                notinConditions.add(condition.workOrderIds);
            }
        }

        log.debug("交集运算：{}个in条件，{}个notin条件", inConditions.size(), notinConditions.size());

        // 处理交集逻辑
        if (!inConditions.isEmpty() && !notinConditions.isEmpty()) {
            // 既有in又有notin：in条件取交集，然后排除notin条件的并集
            Set<Integer> includeIds = new HashSet<>(inConditions.get(0));
            for (int i = 1; i < inConditions.size(); i++) {
                includeIds.retainAll(inConditions.get(i));
            }

            Set<Integer> excludeIds = new HashSet<>();
            for (Set<Integer> notinSet : notinConditions) {
                excludeIds.addAll(notinSet);
            }

            includeIds.removeAll(excludeIds);
            log.debug("交集运算结果：{}个工单", includeIds.size());

            if (includeIds.isEmpty()) {
                // 结果为空，返回is null
                QueryDTO.QueryCriteriaDTO filter = new QueryDTO.QueryCriteriaDTO();
                filter.setField(fieldName);
                filter.setOperator("is null");
                filter.setValue(null);
                return filter;
            } else {
                QueryDTO.QueryCriteriaDTO filter = new QueryDTO.QueryCriteriaDTO();
                filter.setField(fieldName);
                filter.setOperator("in");
                filter.setValue(new ArrayList<>(includeIds));
                return filter;
            }
        } else if (!inConditions.isEmpty()) {
            // 只有in条件：取交集
            Set<Integer> result = new HashSet<>(inConditions.get(0));
            for (int i = 1; i < inConditions.size(); i++) {
                result.retainAll(inConditions.get(i));
            }

            if (result.isEmpty()) {
                QueryDTO.QueryCriteriaDTO filter = new QueryDTO.QueryCriteriaDTO();
                filter.setField(fieldName);
                filter.setOperator("is null");
                filter.setValue(null);
                return filter;
            } else {
                QueryDTO.QueryCriteriaDTO filter = new QueryDTO.QueryCriteriaDTO();
                filter.setField(fieldName);
                filter.setOperator("in");
                filter.setValue(new ArrayList<>(result));
                return filter;
            }
        } else {
            // 只有notin条件：取并集后用notin
            Set<Integer> excludeIds = new HashSet<>();
            for (Set<Integer> notinSet : notinConditions) {
                excludeIds.addAll(notinSet);
            }

            QueryDTO.QueryCriteriaDTO filter = new QueryDTO.QueryCriteriaDTO();
            filter.setField(fieldName);
            filter.setOperator("notin");
            filter.setValue(new ArrayList<>(excludeIds));
            return filter;
        }
    }

    /**
     * 执行并集运算（OR关系）
     */
    private QueryDTO.QueryCriteriaDTO performUnionOperation(List<FilterCondition> filterConditions, String fieldName) {
        // 分离in和notin条件
        List<Set<Integer>> inConditions = new ArrayList<>();
        List<Set<Integer>> notinConditions = new ArrayList<>();

        for (FilterCondition condition : filterConditions) {
            if ("in".equals(condition.operator)) {
                inConditions.add(condition.workOrderIds);
            } else if ("notin".equals(condition.operator)) {
                notinConditions.add(condition.workOrderIds);
            }
        }

        log.debug("并集运算：{}个in条件，{}个notin条件", inConditions.size(), notinConditions.size());

        // 处理并集逻辑
        if (!inConditions.isEmpty() && !notinConditions.isEmpty()) {
            // 既有in又有notin：OR关系下的复杂处理
            // in条件取并集（明确要包含的工单）
            Set<Integer> includeIds = new HashSet<>();
            for (Set<Integer> inSet : inConditions) {
                includeIds.addAll(inSet);
            }

            // notin条件取交集（明确要排除的工单）
            Set<Integer> excludeIds = new HashSet<>(notinConditions.get(0));
            for (int i = 1; i < notinConditions.size(); i++) {
                excludeIds.retainAll(notinConditions.get(i));
            }

            // OR关系：notin条件减去in条件，最终用notin表示
            // 因为 in[A] OR notin[B] = notin[B中不在A里的部分]
            excludeIds.removeAll(includeIds);

            log.debug("OR关系混合条件：in条件{}个工单，notin条件{}个工单，最终排除{}个工单",
                includeIds.size(), excludeIds.size() + includeIds.size(), excludeIds.size());

            if (!excludeIds.isEmpty()) {
                QueryDTO.QueryCriteriaDTO filter = new QueryDTO.QueryCriteriaDTO();
                filter.setField(fieldName);
                filter.setOperator("notin");
                filter.setValue(new ArrayList<>(excludeIds));
                return filter;
            } else {
                // 如果最终没有要排除的工单，表示查询所有工单，不添加任何条件
                return null;
            }
        } else if (!inConditions.isEmpty()) {
            // 只有in条件：取并集
            Set<Integer> result = new HashSet<>();
            for (Set<Integer> inSet : inConditions) {
                result.addAll(inSet);
            }

            QueryDTO.QueryCriteriaDTO filter = new QueryDTO.QueryCriteriaDTO();
            filter.setField(fieldName);
            filter.setOperator("in");
            filter.setValue(new ArrayList<>(result));
            return filter;
        } else {
            // 只有notin条件：取交集后用notin
            Set<Integer> excludeIds = new HashSet<>(notinConditions.get(0));
            for (int i = 1; i < notinConditions.size(); i++) {
                excludeIds.retainAll(notinConditions.get(i));
            }

            QueryDTO.QueryCriteriaDTO filter = new QueryDTO.QueryCriteriaDTO();
            filter.setField(fieldName);
            filter.setOperator("notin");
            filter.setValue(new ArrayList<>(excludeIds));
            return filter;
        }
    }

    /**
     * 检查过滤条件中是否包含所有状态的标记
     */
    private boolean containsAllStatesMarker(List<QueryDTO.QueryCriteriaDTO> filters) {
        for (QueryDTO.QueryCriteriaDTO filter : filters) {
            if ("__ALL_STATES_MARKER__".equals(filter.getField()) && "all".equals(filter.getOperator())) {
                return true;
            }
        }
        return false;
    }

}
