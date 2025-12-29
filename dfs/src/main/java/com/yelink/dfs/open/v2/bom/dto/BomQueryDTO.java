package com.yelink.dfs.open.v2.bom.dto;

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
public class BomQueryDTO extends QueryDTO<BomQueryDTO.CustomerQueryCriteriaDTO> {

    /**
     * 附加查询信息
     */
    @Schema(description = "bomRawMaterialEntities: bom物料清单\n")
    private List<String> queryAddition = new ArrayList<>();

    @Data
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CustomerQueryCriteriaDTO extends QueryDTO.QueryCriteriaDTO {
        /**
         * 字段名
         */
        @Query(prefixs = {"bom", "bomMaterial"})
        @Schema(description = "字段名",extensions = @Extension(properties={@ExtensionProperty(name = "modelName", value = QueryConstants.ModelNames.BOM)} ))
        private String field;
    }

}

