package com.yelink.dfs.open.v2.valuation.dto;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.swagger.annotation.Query;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;


/**
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = false)
public class ValuationConfigQueryDTO extends QueryDTO<ValuationConfigQueryDTO.CustomerQueryCriteriaDTO> {

    @Data
    @ToString
    @EqualsAndHashCode(callSuper = true)
    public static class CustomerQueryCriteriaDTO extends QueryDTO.QueryCriteriaDTO {
        /**
         * 字段名
         */
        @Query(prefixs = {"valuationConfig"})
        @Schema(description = "字段名")
        private String field;
    }

}

























