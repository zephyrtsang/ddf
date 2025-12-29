package com.yelink.dfs.open.v2.model.dto;


import com.yelink.dfs.entity.common.QueryDTO;
import com.yelink.swagger.annotation.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;

@Validated
public class ModelListQueryDTO extends QueryDTO<ModelListQueryDTO.ModelQueryCriteriaDTO> {

    /**
     * 附加查询信息
     */
    @Schema(description =
            "showChildren: 是否显示所有子节点")
    private List<String> queryAddition = new ArrayList<>();

    @Data
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ModelQueryCriteriaDTO extends QueryDTO.QueryCriteriaDTO {
        /**
         * 字段名
         */
        @Query(prefixs = {"model"})
        @Schema(description = "字段名")
        private String field;
    }
}
