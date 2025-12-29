package com.yelink.dfs.open.v2.unit.dto;

import com.yelink.filter.domain.QueryDTO;
import com.yelink.swagger.annotation.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/9/23
 */
@Data
@ToString
@AllArgsConstructor
public class UnitQueryDTO extends QueryDTO<UnitQueryDTO.CustomerQueryCriteriaDTO> {

    @Schema(description = "过滤条件SQL", hidden = true)
    private String filterSql;

    @Schema(description = "排序条件SQL", hidden = true)
    private String orderBySql;

    @Data
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CustomerQueryCriteriaDTO extends QueryDTO.QueryCriteriaDTO {
        /**
         * 字段名
         */
        @Query(prefixs = {"unit"})
        @Schema(description = "字段名")
        private String field;
    }

}
