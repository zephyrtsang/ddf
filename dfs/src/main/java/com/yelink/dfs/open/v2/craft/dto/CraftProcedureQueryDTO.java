package com.yelink.dfs.open.v2.craft.dto;

import com.yelink.filter.domain.QueryDTO;
import com.yelink.swagger.annotation.Query;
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
public class CraftProcedureQueryDTO extends QueryDTO<CraftProcedureQueryDTO.CustomerQueryCriteriaDTO> {

    @Data
    @ToString
    @EqualsAndHashCode(callSuper = true)
    public static class CustomerQueryCriteriaDTO extends QueryDTO.QueryCriteriaDTO {
        /**
         * 字段名
         */
        @Query(prefixs = {"craftProcedure"})
        @Schema(description = "字段名")
        private String field;
    }

}

























