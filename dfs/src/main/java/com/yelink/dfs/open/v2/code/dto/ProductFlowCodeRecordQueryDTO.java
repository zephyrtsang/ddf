package com.yelink.dfs.open.v2.code.dto;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.swagger.annotation.Query;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/10/27
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductFlowCodeRecordQueryDTO extends QueryDTO<ProductFlowCodeRecordQueryDTO.CustomerQueryCriteriaDTO> {

    /**
     * 附加查询信息
     */
    @Schema(description = "附加查询信息:craftProcedureVO:工艺工序信息")
    private List<String> queryAddition;

    public List<String> getQueryAddition() {
        return queryAddition == null ? new ArrayList<>() : queryAddition;
    }

    @Data
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CustomerQueryCriteriaDTO extends QueryDTO.QueryCriteriaDTO {
        /**
         * 字段名
         */
        @Query(prefixs = {"codeRecord"})
        @Schema(description = "字段名")
        private String field;
    }

}

