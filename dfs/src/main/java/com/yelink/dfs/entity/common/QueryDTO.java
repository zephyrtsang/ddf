package com.yelink.dfs.entity.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

import static io.swagger.v3.oas.annotations.media.Schema.AccessMode.READ_ONLY;

/**
 * @author zhenghengqiu
 * @Date 2025/3/24 16:26
 */
@Data
@SuperBuilder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class QueryDTO<K extends QueryDTO.QueryCriteriaDTO> {

    public static final String OPERATOR_EQUAL = "=";
    public static final String OPERATOR_LESS_THAN = "<";
    public static final String OPERATOR_LESS_OR_EQUAL = "<=";
    public static final String OPERATOR_GREATER_THAN = ">";
    public static final String OPERATOR_GREATER_OR_EQUAL = ">=";
    public static final String OPERATOR_NOT_EQUAL = "!=";
    public static final String OPERATOR_LIKE = "like";
    public static final String OPERATOR_IN = "in";
    public static final String OPERATOR_IS_NULL = "is null";
    public static final String OPERATOR_IS_NOT_NULL = "is not null";
    public static final String GROUP_START = "start";
    public static final String GROUP_END = "end";
    public static final String LOGIC_AND = "and";
    public static final String LOGIC_OR = "or";
    public static final String SORT_ASC = "asc";
    public static final String SORT_DESC = "desc";

    /**
     * 附加查询信息
     */
    @Schema(description = "附加查询信息")
    private List<String> queryAddition = new ArrayList<>();

    /**
     * 查询条件数组
     */
    @Schema(description = "查询条件数组")
    private List<K> filter;

    /**
     * 排序数组
     */
    @Schema(description = "排序数组")
    private List<SortCriteriaDTO> sort;

    /**
     * 当前页
     */
    @Schema(description = "当前页")
    private Integer current;

    /**
     * 每页大小
     */
    @Schema(description = "每页大小")
    private Integer size;

    @Schema(description = "分页对象", hidden = true)
    public <T> Page<T> getPage() {
        return new Page<>(current, size);
    }

    @Data
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class QueryCriteriaDTO {
        /**
         * 字段名
         */
        @Schema(description = "字段名")
        private String field;

        /**
         * 表字段名
         */
        @Schema(description = "表字段名", accessMode = READ_ONLY)
        private String tableField;

        /**
         * 操作符：=、<、<=、>、>=、!=、like、in、is null、is not null
         */
        @Schema(description = "操作符：=、<、<=、>、>=、!=、like、in、is null、is not null")
        private String operator;

        /**
         * 值，Object类型。operator=in时，value传数组。operator=is null、is not null时该字段无效。operator=like时，value值需要自己拼接百分号%
         */
        @Schema(description = "值，Object类型。operator=in时，value传数组。operator=is null、is not null时该字段无效。operator=like时，value值需要自己拼接百分号%")
        private Object value;

        /**
         * 括号：start左括号、end右括号
         */
        @Schema(description = "括号：start左括号、end右括号")
        private String group;

        /**
         * 连接符，条件连接：and、or
         */
        @Schema(description = "连接符，条件连接：and、or")
        private String logic;
    }

    @Data
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SortCriteriaDTO {
        /**
         * 字段名
         */
        @Schema(description = "字段名，支持字段跟filter查询条件的field字段一样")
        private String field;

        /**
         * 表字段名
         */
        @Schema(description = "表字段名", accessMode = READ_ONLY)
        private String tableField;

        /**
         * 连接符，排序连接：asc、desc
         */
        @Schema(description = "连接符，排序连接：asc、desc")
        private String logic;
    }

}
