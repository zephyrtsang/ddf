package com.yelink.dfs.manager.cube;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CubeQueryDTO {

    private String queryType;
    private QueryDetailDTO query;

    public CubeQueryDTO(List<String> measures, List<String> dimensions, List<Filter> filters, List<List<String>> order) {
        this.queryType = "multi";
        this.query = QueryDetailDTO.builder()
                .measures(measures)
                .order(order)
                .dimensions(dimensions)
                .filters(filters)
                .build();
    }

    public CubeQueryDTO(List<String> measures, List<String> dimensions, List<Filter> filters, List<List<String>> order, Integer current, Integer size) {
        this.queryType = "multi";
        if (current == null || size == null) {
            this.query = QueryDetailDTO.builder()
                    .measures(measures)
                    .order(order)
                    .dimensions(dimensions)
                    .filters(filters)
                    .build();
        } else {
            QueryDetailPageDTO pageDTO = new QueryDetailPageDTO(true, size, (current - 1) * size);
            pageDTO.setMeasures(measures);
            pageDTO.setOrder(order);
            pageDTO.setDimensions(dimensions);
            pageDTO.setFilters(filters);
            this.query = pageDTO;
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QueryDetailDTO {
        private List<String> measures;
        private List<List<String>> order;
        private List<String> dimensions;
        private List<Filter> filters;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QueryDetailPageDTO extends QueryDetailDTO {
        private Boolean total;
        private Integer limit;
        private Integer offset;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Filter {

        private String member;
        private String operator;
        private List<String> values;


        public static QueryBuilder queryBuilder() {
            return new QueryBuilder();
        }
    }

    public static class QueryBuilder {
        private List<Filter> list;

        private QueryBuilder() {
            this.list = new ArrayList<>();
        }

        public List<Filter> queryBuild() {
            return this.list;
        }

        public <T> QueryBuilder contains(boolean condition, SFunction<T, ?> function, String... values) {
            if (condition) {
                Filter dto = new Filter();
                dto.setMember(ColumnUtil.getTableNameJoinFieldName(function));
                dto.setOperator("contains");
                dto.setValues(Arrays.asList(values));
                this.list.add(dto);
            }
            return this;
        }

        public <T> QueryBuilder notContains(boolean condition, SFunction<T, ?> function, String... values) {
            if (condition) {
                Filter dto = new Filter();
                dto.setMember(ColumnUtil.getTableNameJoinFieldName(function));
                dto.setOperator("notContains");
                dto.setValues(Arrays.asList(values));
                this.list.add(dto);
            }
            return this;
        }

        public <T> QueryBuilder equals(boolean condition, SFunction<T, ?> function, Object... values) {
            if (condition) {
                Filter dto = new Filter();
                dto.setMember(ColumnUtil.getTableNameJoinFieldName(function));
                dto.setOperator("equals");
                dto.setValues(Stream.of(values).map(String::valueOf).collect(Collectors.toList()));
                this.list.add(dto);
            }
            return this;
        }

        public <T> QueryBuilder notEquals(boolean condition, SFunction<T, ?> function, Object... values) {
            if (condition) {
                Filter dto = new Filter();
                dto.setMember(ColumnUtil.getTableNameJoinFieldName(function));
                dto.setOperator("notEquals");
                dto.setValues(Stream.of(values).map(String::valueOf).collect(Collectors.toList()));
                this.list.add(dto);
            }
            return this;
        }

        public <T> QueryBuilder startsWith(boolean condition, SFunction<T, ?> function, String... values) {
            if (condition) {
                Filter dto = new Filter();
                dto.setMember(ColumnUtil.getTableNameJoinFieldName(function));
                dto.setOperator("startsWith");
                dto.setValues(Arrays.asList(values));
                this.list.add(dto);
            }
            return this;
        }

        public <T> QueryBuilder notStartsWith(boolean condition, SFunction<T, ?> function, String... values) {
            if (condition) {
                Filter dto = new Filter();
                dto.setMember(ColumnUtil.getTableNameJoinFieldName(function));
                dto.setOperator("notStartsWith");
                dto.setValues(Arrays.asList(values));
                this.list.add(dto);
            }
            return this;
        }

        public <T> QueryBuilder endsWith(boolean condition, SFunction<T, ?> function, String... values) {
            if (condition) {
                Filter dto = new Filter();
                dto.setMember(ColumnUtil.getTableNameJoinFieldName(function));
                dto.setOperator("endsWith");
                dto.setValues(Arrays.asList(values));
                this.list.add(dto);
            }
            return this;
        }

        public <T> QueryBuilder notEndsWith(boolean condition, SFunction<T, ?> function, String... values) {
            if (condition) {
                Filter dto = new Filter();
                dto.setMember(ColumnUtil.getTableNameJoinFieldName(function));
                dto.setOperator("notEndsWith");
                dto.setValues(Arrays.asList(values));
                this.list.add(dto);
            }
            return this;
        }

        public <T, R extends Number> QueryBuilder gt(boolean condition, SFunction<T, ?> function, R... values) {
            if (condition) {
                Filter dto = new Filter();
                dto.setMember(ColumnUtil.getTableNameJoinFieldName(function));
                dto.setOperator("gt");
                dto.setValues(Stream.of(values).map(String::valueOf).collect(Collectors.toList()));
                this.list.add(dto);
            }
            return this;
        }

        public <T, R extends Number> QueryBuilder gte(boolean condition, SFunction<T, ?> function, R... values) {
            if (condition) {
                Filter dto = new Filter();
                dto.setMember(ColumnUtil.getTableNameJoinFieldName(function));
                dto.setOperator("gte");
                dto.setValues(Stream.of(values).map(String::valueOf).collect(Collectors.toList()));
                this.list.add(dto);
            }
            return this;
        }

        public <T, R extends Number> QueryBuilder lt(boolean condition, SFunction<T, ?> function, R... values) {
            if (condition) {
                Filter dto = new Filter();
                dto.setMember(ColumnUtil.getTableNameJoinFieldName(function));
                dto.setOperator("lt");
                dto.setValues(Stream.of(values).map(String::valueOf).collect(Collectors.toList()));
                this.list.add(dto);
            }
            return this;
        }

        public <T, R extends Number> QueryBuilder lte(boolean condition, SFunction<T, ?> function, R... values) {
            if (condition) {
                Filter dto = new Filter();
                dto.setMember(ColumnUtil.getTableNameJoinFieldName(function));
                dto.setOperator("lte");
                dto.setValues(Stream.of(values).map(String::valueOf).collect(Collectors.toList()));
                this.list.add(dto);
            }
            return this;
        }


        public <T> QueryBuilder inDateRange(boolean condition, SFunction<T, ?> function, String... values) {
            if (condition) {
                Filter dto = new Filter();
                dto.setMember(ColumnUtil.getTableNameJoinFieldName(function));
                dto.setOperator("inDateRange");
                dto.setValues(Arrays.asList(values));
                this.list.add(dto);
            }
            return this;
        }

        public <T> QueryBuilder notInDateRange(boolean condition, SFunction<T, ?> function, String... values) {
            if (condition) {
                Filter dto = new Filter();
                dto.setMember(ColumnUtil.getTableNameJoinFieldName(function));
                dto.setOperator("notInDateRange");
                dto.setValues(Arrays.asList(values));
                this.list.add(dto);
            }
            return this;
        }

        public <T> QueryBuilder afterDate(boolean condition, SFunction<T, ?> function, String... values) {
            if (condition) {
                Filter dto = new Filter();
                dto.setMember(ColumnUtil.getTableNameJoinFieldName(function));
                dto.setOperator("afterDate");
                dto.setValues(Arrays.asList(values));
                this.list.add(dto);
            }
            return this;
        }

        public <T> QueryBuilder beforeDate(boolean condition, SFunction<T, ?> function, String... values) {
            if (condition) {
                Filter dto = new Filter();
                dto.setMember(ColumnUtil.getTableNameJoinFieldName(function));
                dto.setOperator("beforeDate");
                dto.setValues(Arrays.asList(values));
                this.list.add(dto);
            }
            return this;
        }

        public <T> QueryBuilder inDateRange(boolean condition, SFunction<T, ?> function, Date... values) {
            if (condition) {
                Filter dto = new Filter();
                dto.setMember(ColumnUtil.getTableNameJoinFieldName(function));
                dto.setOperator("inDateRange");
                SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATETIME_FORMAT);
                dto.setValues(Stream.of(values).map(format::format).collect(Collectors.toList()));
                this.list.add(dto);
            }
            return this;
        }

        public <T> QueryBuilder notInDateRange(boolean condition, SFunction<T, ?> function, Date... values) {
            if (condition) {
                Filter dto = new Filter();
                dto.setMember(ColumnUtil.getTableNameJoinFieldName(function));
                dto.setOperator("notInDateRange");
                SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATETIME_FORMAT);
                dto.setValues(Stream.of(values).map(format::format).collect(Collectors.toList()));
                this.list.add(dto);
            }
            return this;
        }

        public <T> QueryBuilder afterDate(boolean condition, SFunction<T, ?> function, Date... values) {
            if (condition) {
                Filter dto = new Filter();
                dto.setMember(ColumnUtil.getTableNameJoinFieldName(function));
                dto.setOperator("afterDate");
                SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATETIME_FORMAT);
                dto.setValues(Stream.of(values).map(format::format).collect(Collectors.toList()));
                this.list.add(dto);
            }
            return this;
        }

        public <T> QueryBuilder beforeDate(boolean condition, SFunction<T, ?> function, Date... values) {
            if (condition) {
                Filter dto = new Filter();
                dto.setMember(ColumnUtil.getTableNameJoinFieldName(function));
                dto.setOperator("beforeDate");
                SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATETIME_FORMAT);
                dto.setValues(Stream.of(values).map(format::format).collect(Collectors.toList()));
                this.list.add(dto);
            }
            return this;
        }

        public <T> QueryBuilder notNull(boolean condition, SFunction<T, ?> function) {
            if (condition) {
                Filter dto = new Filter();
                dto.setMember(ColumnUtil.getTableNameJoinFieldName(function));
                dto.setOperator("notEquals");
                List<String> strings = new ArrayList<>();
                strings.add(null);
                dto.setValues(strings);
                this.list.add(dto);
            }
            return this;
        }

    }


}
