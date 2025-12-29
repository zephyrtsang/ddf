package com.yelink.dfs.entity.statement.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author sunwu
 * @Date 2023/7/7 9:48
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReportDownloadFilterFieldDTO {

    private Integer reportId;

    private String templateFileUrl;

    /**
     * 各报表的的查询条件
     */
    private List<ReportFilterFieldDTO> filterFields;

    /**
     * 配置的筛选条件某些字段的时间范围
     */
    private List<ReportTaskFilterRangeTimeDTO> filterRangeTime;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ReportFilterFieldDTO {
        /**
         * {@link com.yelink.dfs.constant.statement.ReportTypeEnum}
         */
        private String dataSourceCode;

        /**
         * 筛选条件
         * 前端拼接好的json字符串
         */
        private String filterFieldValue;

        /**
         * 数据源查询条件是否变化
         */
        private Boolean selectChange;

        public Boolean getSelectChange() {
            if (Objects.isNull(selectChange)) {
                return true;
            }
            return selectChange;
        }
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ReportTaskFilterRangeTimeDTO {
        /**
         * {@link com.yelink.dfs.constant.statement.ReportTypeEnum}
         */
        private String dataSourceCode;
        /**
         *
         */
        private Map<String, String> rangeFieldTypeMap;
    }

}
