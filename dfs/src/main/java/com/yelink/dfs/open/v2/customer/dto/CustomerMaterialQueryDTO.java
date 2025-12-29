package com.yelink.dfs.open.v2.customer.dto;

import com.yelink.filter.domain.QueryDTO;
import com.yelink.swagger.annotation.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author AI Assistant
 * @description 客户物料查询DTO
 * @Date 2025-07-25
 */
@Data
@ToString
@AllArgsConstructor
public class CustomerMaterialQueryDTO extends QueryDTO<CustomerMaterialQueryDTO.CustomerMaterialQueryCriteriaDTO> {

    @Data
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CustomerMaterialQueryCriteriaDTO extends QueryDTO.QueryCriteriaDTO {
        /**
         * 字段名
         */
        @Query(prefixs = {"customerMaterial"})
        @Schema(description = "字段名")
        private String field;
    }
}
