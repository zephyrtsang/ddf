package com.yelink.dfs.utils;

import com.yelink.filter.domain.QueryDTO;
import lombok.Data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * @author zhenghengqiu
 * @Date 2025/5/8 17:14
 */
@Data
public class QueryDTOWrapper<K extends QueryDTO> {

    private final List<String> queryAddition = new ArrayList<>();
    private final List<QueryDTO.QueryCriteriaDTO> filter = new ArrayList<>();
    private final List<QueryDTO.SortCriteriaDTO> sort = new ArrayList<>();
    private final K queryDTO;

    public QueryDTOWrapper(Class<K> dtoClass) {
        try {
            this.queryDTO = dtoClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("Failed to instantiate QueryDTO subclass", e);
        }
    }

    public static <T extends QueryDTO> QueryDTOWrapper<T> build(Class<T> dtoClass) {
        return new QueryDTOWrapper<>(dtoClass);
    }

    /**
     * eq 条件：等于
     */
    public QueryDTOWrapper<K> eq(String field, Object value) {
        return addCriterion(field, value, QueryDTO.OPERATOR_EQUAL, QueryDTO.LOGIC_AND);
    }

    /**
     * like 条件：模糊匹配
     */
    public QueryDTOWrapper<K> like(String field, Object value) {
        String likeValue = "%" + value + "%";
        return addCriterion(field, likeValue, QueryDTO.OPERATOR_LIKE, QueryDTO.LOGIC_AND);
    }

    /**
     * like 条件：左模糊匹配
     */
    public QueryDTOWrapper<K> likeLeft(String field, Object value) {
        String likeValue = "%" + value;
        return addCriterion(field, likeValue, QueryDTO.OPERATOR_LIKE, QueryDTO.LOGIC_AND);
    }

    /**
     * like 条件：右模糊匹配
     */
    public QueryDTOWrapper<K> likeRight(String field, Object value) {
        String likeValue = value + "%";
        return addCriterion(field, likeValue, QueryDTO.OPERATOR_LIKE, QueryDTO.LOGIC_AND);
    }

    /**
     * in 条件：包含在集合中
     */
    public QueryDTOWrapper<K> in(String field, Collection<?> values) {
        return addCriterion(field, values, QueryDTO.OPERATOR_IN, QueryDTO.LOGIC_AND);
    }

    /**
     * gt 条件：大于
     */
    public QueryDTOWrapper<K> gt(String field, Object value) {
        return addCriterion(field, value, QueryDTO.OPERATOR_GREATER_THAN, QueryDTO.LOGIC_AND);
    }

    /**
     * ge 条件：大于等于
     */
    public QueryDTOWrapper<K> ge(String field, Object value) {
        return addCriterion(field, value, QueryDTO.OPERATOR_GREATER_OR_EQUAL, QueryDTO.LOGIC_AND);
    }

    /**
     * lt 条件：小于
     */
    public QueryDTOWrapper<K> lt(String field, Object value) {
        return addCriterion(field, value, QueryDTO.OPERATOR_LESS_THAN, QueryDTO.LOGIC_AND);
    }

    /**
     * le 条件：小于等于
     */
    public QueryDTOWrapper<K> le(String field, Object value) {
        return addCriterion(field, value, QueryDTO.OPERATOR_LESS_OR_EQUAL, QueryDTO.LOGIC_AND);
    }

    /**
     * ne 条件：不等于
     */
    public QueryDTOWrapper<K> ne(String field, Object value) {
        return addCriterion(field, value, QueryDTO.OPERATOR_NOT_EQUAL, QueryDTO.LOGIC_AND);
    }

    /**
     * isNull 条件：字段为空
     */
    public QueryDTOWrapper<K> isNull(String field) {
        return addCriterion(field, null, QueryDTO.OPERATOR_IS_NULL, QueryDTO.LOGIC_AND);
    }

    /**
     * isNotNull 条件：字段非空
     */
    public QueryDTOWrapper<K> isNotNull(String field) {
        return addCriterion(field, null, QueryDTO.OPERATOR_IS_NOT_NULL, QueryDTO.LOGIC_AND);
    }

    /**
     * and 条件连接符
     */
    public QueryDTOWrapper<K> and() {
        if (!filter.isEmpty()) {
            QueryDTO.QueryCriteriaDTO last = filter.get(filter.size() - 1);
            last.setLogic(QueryDTO.LOGIC_AND);
        }
        return this;
    }

    /**
     * or 条件连接符
     */
    public QueryDTOWrapper<K> or() {
        if (!filter.isEmpty()) {
            QueryDTO.QueryCriteriaDTO last = filter.get(filter.size() - 1);
            last.setLogic(QueryDTO.LOGIC_OR);
        }
        return this;
    }

    /**
     * 开始括号
     */
    public QueryDTOWrapper<K> startGroup() {
        return addCriterion(null, null, null, null, QueryDTO.GROUP_START);
    }

    /**
     * 结束括号
     */
    public QueryDTOWrapper<K> endGroup() {
        return addCriterion(null, null, null, null, QueryDTO.GROUP_END);
    }

    /**
     * 添加查询条件
     */
    public QueryDTOWrapper<K> addCriterion(String field, Object value, String operator, String logic) {
        return addCriterion(field, value, operator, logic, null);
    }

    /**
     * 添加查询条件
     */
    public QueryDTOWrapper<K> addCriterion(String field, Object value, String operator, String logic, String group) {
        QueryDTO.QueryCriteriaDTO criteria = new QueryDTO.QueryCriteriaDTO();
        criteria.setField(field);
        criteria.setValue(value);
        criteria.setOperator(operator);
        criteria.setLogic(logic);
        criteria.setGroup(group);
        filter.add(criteria);
        return this;
    }

    /**
     * 顺序排序
     */
    public QueryDTOWrapper<K> orderByAsc(String field) {
        return addSortCriteria(field, QueryDTO.SORT_ASC);
    }

    /**
     * 倒序排序
     */
    public QueryDTOWrapper<K> orderByDesc(String field) {
        return addSortCriteria(field, QueryDTO.SORT_DESC);
    }

    /**
     * 添加排序条件
     */
    public QueryDTOWrapper<K> addSortCriteria(String field, String logic) {
        QueryDTO.SortCriteriaDTO criteria = new QueryDTO.SortCriteriaDTO();
        criteria.setField(field);
        criteria.setLogic(logic);
        sort.add(criteria);
        return this;
    }

    /**
     * 当前页
     */
    public QueryDTOWrapper<K> current(Integer current) {
        queryDTO.setCurrent(current);
        return this;
    }

    /**
     * 每页大小
     */
    public QueryDTOWrapper<K> size(Integer size) {
        queryDTO.setSize(size);
        return this;
    }

    /**
     * 附加查询信息
     */
    public QueryDTOWrapper<K> queryAddition(String... additions) {
        queryAddition.addAll(Arrays.asList(additions));
        return this;
    }

    public K getQueryDTO() {
        queryDTO.setQueryAddition(queryAddition);
        queryDTO.setFilter(filter);
        queryDTO.setSort(sort);
        return (K)queryDTO;
    }
}
