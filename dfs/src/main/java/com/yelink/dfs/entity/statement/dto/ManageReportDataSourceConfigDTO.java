package com.yelink.dfs.entity.statement.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Objects;

/**
 * @author sunwu
 * @Date 2023/7/6 12:06
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ManageReportDataSourceConfigDTO {
    private String dataSourceCode;
    private String dataSourceCodeName;

    private List<CodeNameDTO> fields;
    private List<FieldConfigDTO> fieldConfigs;

    @Data
    @Builder
    public static class FieldConfigDTO {
        /**
         * 前端的字段类型：例：日期：date-rage、多选：select、单选：single-select
         */
        private String type;
        /**
         * 是否必须
         */
        private Boolean must;
        /**
         * 筛选字段，例：createTime
         */
        private String field;
        /**
         * 筛选字段名称，例：创建时间
         */
        private String fieldName;
        /**
         * 外层字段, 有时候,筛选有多层,例：timeRange 有多层
         * {
         *     "timeRange":{
         *         "startTime":"",
         *         "endTime":""
         *     },
         *     "createStartTime":"",
         *     "createEndTime":""
         * }
         */
        private String outerField;
        /**
         * 字段查询的时候的筛选条件，例：createStartTime、createEndTime
         */
        private List<String> filterFields;
        /**
         * type为可选类型时,可选择的值
         */
        private List<CodeNameDTO> optionValues;
        /**
         * 可选值来源类型：api数据集:apiSource
         */
        private String optionValueType;
        private String optionValue;

        /**
         * 前端是否默认勾选
         */
        private Boolean show;

        public Boolean getMust() {
            if (Objects.isNull(must)) {
                return false;
            }
            return must;
        }

        public Boolean getShow() {
            if (Objects.isNull(show)) {
                return false;
            }
            return show;
        }
    }

}
