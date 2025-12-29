package com.yelink.dfs.utils;

import cn.hutool.extra.spring.SpringUtil;
import com.yelink.dfs.service.common.config.QueryFieldConfigService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.dfs.QueryFieldConfigEntity;
import com.yelink.filter.domain.QueryDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author: shuang
 * @time: 2021/9/16
 */
@Slf4j
public class SqlUtil {

    /**
     * 生成SQL查询字符串
     *
     * @param dto 查询条件对象
     * @return SQL查询字符串
     */
    private static <T extends QueryDTO.QueryCriteriaDTO> String concatSelectSql(QueryDTO<T> dto, boolean hasWhere) {
        StringBuilder sqlBuilder = new StringBuilder();

        List<T> filter = dto.getFilter();
        // 处理过滤条件
        if (CollectionUtils.isNotEmpty(filter)) {
            if(hasWhere) {
                sqlBuilder.append(" where ");
            }
            for (int i = 0; i < filter.size(); i++) {
                QueryDTO.QueryCriteriaDTO criteria = filter.get(i);
                String tableField = criteria.getTableField();
                String operator = criteria.getOperator();
                Object value = criteria.getValue();
                String logic = criteria.getLogic();
                String group = criteria.getGroup();

                if (QueryDTO.GROUP_START.equals(group)) {
                    sqlBuilder.append("(");
                }

                // 处理操作符
                if (StringUtils.isNotBlank(operator)) {
                    if (StringUtils.isBlank(tableField)) {
                        throw new ResponseException(RespCodeEnum.TABLE_FIELD_NOT_FOUND.fmtDes(criteria.getField()));
                    }
                    switch (operator) {
                        // =、<、<=、>、>=、!=、like
                        case QueryDTO.OPERATOR_EQUAL:
                        case QueryDTO.OPERATOR_LESS_THAN:
                        case QueryDTO.OPERATOR_LESS_OR_EQUAL:
                        case QueryDTO.OPERATOR_GREATER_THAN:
                        case QueryDTO.OPERATOR_GREATER_OR_EQUAL:
                        case QueryDTO.OPERATOR_NOT_EQUAL:
                        case QueryDTO.OPERATOR_LIKE:
                            sqlBuilder.append(tableField).append(" ").append(operator).append(" ").append(getValueBuilder(value));
                            break;
                        // is null、is not null
                        case QueryDTO.OPERATOR_IS_NULL:
                        case QueryDTO.OPERATOR_IS_NOT_NULL:
                            sqlBuilder.append(tableField).append(" ").append(operator);
                            break;
                        // in
                        case QueryDTO.OPERATOR_IN:
                            if (value instanceof List) {
                                List<?> values = (List<?>) value;
                                sqlBuilder.append(tableField).append(" ").append(operator).append(" (");
                                for (int j = 0; j < values.size(); j++) {
                                    sqlBuilder.append(getValueBuilder(values.get(j)));
                                    if (j < values.size() - 1) {
                                        sqlBuilder.append(", ");
                                    }
                                }
                                sqlBuilder.append(")");
                            } else {
                                throw new ResponseException(RespCodeEnum.IN_VALUE_MUST_BE_ARRAY);
                            }
                            break;
                        default:
                            throw new ResponseException(RespCodeEnum.OPERATOR_ILLEGAL.fmtDes(operator));
                    }
                }
                if (QueryDTO.GROUP_END.equals(group)) {
                    sqlBuilder.append(")");
                }

                // 条件连接符，最后一个条件的logic不拼接
                if (StringUtils.isNotBlank(logic) && i < filter.size() - 1) {
                    if (QueryDTO.LOGIC_AND.equals(logic)) {
                        sqlBuilder.append(" and ");
                    } else if (QueryDTO.LOGIC_OR.equals(logic)) {
                        sqlBuilder.append(" or ");
                    } else {
                        throw new ResponseException(RespCodeEnum.LOGIC_ILLEGAL.fmtDes(logic));
                    }
                }
            }
        }
        // 处理分页
        //if (dto.getCurrent() != null && dto.getSize() != null) {
        //    int offset = (dto.getCurrent() - 1) * dto.getSize();
        //    sqlBuilder.append(" limit ").append(offset).append(", ").append(dto.getSize());
        //}

        return sqlBuilder.toString();
    }
    private static <T extends QueryDTO.QueryCriteriaDTO> String concatSortSql(QueryDTO<T> dto, boolean hasOrderBy) {
        StringBuilder sqlBuilder = new StringBuilder();
        // 处理排序条件
        List<QueryDTO.SortCriteriaDTO> sort = dto.getSort();
        if (CollectionUtils.isNotEmpty(sort)) {
            if(hasOrderBy) {
                sqlBuilder.append(" order by ");
            }
            for (int i = 0; i < sort.size(); i++) {
                String tableField = sort.get(i).getTableField();
                String logic = sort.get(i).getLogic();

                sqlBuilder.append(tableField);
                if (QueryDTO.SORT_DESC.equals(logic)) {
                    sqlBuilder.append(" desc");
                } else if (QueryDTO.SORT_ASC.equals(logic)) {
                    sqlBuilder.append(" asc");
                } else {
                    throw new ResponseException(RespCodeEnum.LOGIC_ILLEGAL.fmtDes(logic));
                }

                if (i < dto.getSort().size() - 1) {
                    sqlBuilder.append(", ");
                }
            }
        }
        return sqlBuilder.toString();
    }

        /**
         * 生成SQL查询字符串
         *
         * @param dto 查询条件对象
         * @return SQL查询字符串
         */
    public static <T extends QueryDTO.QueryCriteriaDTO> String getSql(QueryDTO<T> dto) {
        return getSelectSql(dto, true) + getSortSql(dto, true);
    }

    public static <T extends QueryDTO.QueryCriteriaDTO> String getSelectSql(QueryDTO<T> dto, boolean hasWhere) {
        if(dto == null) {
            return "";
        }
        // 查询字段配置
        Map<String, String> tableFieldMap = getTableFieldMap();

        // 设置数据库表字段
        setTableField(dto.getFilter(), tableFieldMap);
        return concatSelectSql(dto, hasWhere);
    }
    public static <T extends QueryDTO.QueryCriteriaDTO> String getSortSql(QueryDTO<T> dto, boolean hasOrderBy) {
        if(dto == null) {
            return "";
        }
        Map<String, String> tableFieldMap = getTableFieldMap();

        // 设置数据库表字段
        setSortTableField(dto.getSort(), tableFieldMap);
        return concatSortSql(dto, hasOrderBy);
    }

    private static Map<String, String> getTableFieldMap() {
        // 查询字段配置
        QueryFieldConfigService queryFieldConfigService = SpringUtil.getBean(QueryFieldConfigService.class);
        return queryFieldConfigService.getList().stream()
                .collect(Collectors.toMap(QueryFieldConfigEntity::getField, QueryFieldConfigEntity::getTableFieldCode));
    }


    /**
     * 设置数据库表字段
     *
     * @param list
     * @param tableFieldMap
     */
    public static <T extends QueryDTO.QueryCriteriaDTO> void setTableField(List<T> list, Map<String, String> tableFieldMap) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        for (T criteria : list) {
            String field = criteria.getField();
            if (StringUtils.isBlank(field)) {
                continue;
            }
            String[] split = field.split("\\.");
            if (split.length != 2) {
                throw new ResponseException(RespCodeEnum.FIELD_FORMAT_ILLEGAL.fmtDes(field));
            }
            String tableFieldCode = tableFieldMap.get(field);
            if (StringUtils.isBlank(tableFieldCode)) {
                throw new ResponseException(RespCodeEnum.TABLE_FIELD_NOT_FOUND.fmtDes(field));
            }
            // 设置表字段
            criteria.setTableField(split[0] + "." + tableFieldCode);
        }
    }

    /**
     * 设置数据库表字段
     *
     * @param list
     * @param tableFieldMap
     */
    public static void setSortTableField(List<QueryDTO.SortCriteriaDTO> list, Map<String, String> tableFieldMap) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        for (QueryDTO.SortCriteriaDTO criteria : list) {
            String field = criteria.getField();
            if (StringUtils.isBlank(field)) {
                continue;
            }
            String[] split = field.split("\\.");
            if (split.length != 2) {
                throw new ResponseException(RespCodeEnum.FIELD_FORMAT_ILLEGAL.fmtDes(field));
            }
            String tableFieldCode = tableFieldMap.get(field);
            if (StringUtils.isBlank(tableFieldCode)) {
                throw new ResponseException(RespCodeEnum.TABLE_FIELD_NOT_FOUND.fmtDes(field));
            }
            // 设置表字段
            criteria.setTableField(split[0] + "." + tableFieldCode);
        }
    }

    public static StringBuilder getValueBuilder(Object value) {
        StringBuilder valueBuilder = new StringBuilder();
        if (value instanceof String) {
            valueBuilder.append("'").append(value).append("'");
        } else {
            valueBuilder.append(value);
        }
        return valueBuilder;
    }

    public static void main(String[] args) {
        QueryDTO dto = new QueryDTO();
        List<QueryDTO.QueryCriteriaDTO> filter = new ArrayList<>();
        filter.add(new QueryDTO.QueryCriteriaDTO("p.name", "p.name", "=", "SCDD250320001", null, "and"));
        filter.add(new QueryDTO.QueryCriteriaDTO("p.state", "p.state", ">", 2, null, null));
        dto.setFilter(filter);
        String sql = getSql(dto);
        System.out.println("sql:" + sql);
    }

    /**
     * 根据字段名分组数据
     *
     * @param list 需要分组的数据列表
     * @param fieldExtractor 字段提取函数
     * @param defaultGroup 默认分组名
     * @return 分组后的Map
     * @param <T> 数据类型
     */
    public static <T> Map<String, List<T>> groupByTableName(List<T> list, Function<T, String> fieldExtractor, String defaultGroup) {
        if (CollectionUtils.isEmpty(list)) {
            return new HashMap<>();
        }
        return list.stream()
                .filter(item -> StringUtils.isNotBlank(fieldExtractor.apply(item)))
                .collect(Collectors.groupingBy(item -> {
                    String field = fieldExtractor.apply(item);
                    return field.contains(".") ? field.split("\\.")[0] : defaultGroup;
                }));
    }



    public static <T extends QueryDTO.QueryCriteriaDTO> Map<String, QueryDTO<T>> split(QueryDTO<T> dto, String baseModel) {
        // 将查询条件按表名分组
        Map<String, List<T>> groupedCriteria = new HashMap<>(16);
        if (com.baomidou.mybatisplus.core.toolkit.CollectionUtils.isNotEmpty(dto.getFilter())) {
            groupedCriteria = dto.getFilter().stream()
                    .filter(criteria -> StringUtils.isNotBlank(criteria.getField()))
                    .collect(Collectors.groupingBy(criteria -> {
                        String field = criteria.getField();
                        // 获取表名前缀
                        return field.contains(".") ? field.split("\\.")[0] : baseModel;
                    }));
        }
        // 将排序条件按表名分组
        Map<String, List<QueryDTO.SortCriteriaDTO>> groupedSort = new HashMap<>();
        if (com.baomidou.mybatisplus.core.toolkit.CollectionUtils.isNotEmpty(dto.getSort())) {
            groupedSort = dto.getSort().stream()
                    .filter(sort -> StringUtils.isNotBlank(sort.getField()))
                    .collect(Collectors.groupingBy(sort -> {
                        String field = sort.getField();
                        // 获取表名前缀
                        return field.contains(".") ? field.split("\\.")[0] : baseModel;
                    }));
        }
        // 为每个表构建QueryDTO
        Map<String, QueryDTO<T>> result = new HashMap<>(16);
        // 获取所有涉及的表名
        Set<String> allTables = new HashSet<>();
        allTables.addAll(groupedCriteria.keySet());
        allTables.addAll(groupedSort.keySet());

        // 处理每个表的查询条件和排序条件
        for (String tableName : allTables) {
            QueryDTO<T> queryDTO = new QueryDTO<>();
            queryDTO.setFilter(groupedCriteria.getOrDefault(tableName, new ArrayList<>()));
            queryDTO.setSort(groupedSort.getOrDefault(tableName, new ArrayList<>()));
            result.put(tableName, queryDTO);
        };
        return result;
    }

}
