package com.yelink.dfs.open.v2.model.dto;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.swagger.annotation.Query;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;


/**
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = false)
public class FacilitiesQueryDTO extends QueryDTO<FacilitiesQueryDTO.FacilitiesQueryCriteriaDTO> {


    /**
     * 附加查询信息
     */
    @Schema(description = """
            defectScheme:质检方案
            maintainScheme:维修方案
            """
    )
    private List<String> queryAddition;

    @Data
    @ToString
    @EqualsAndHashCode(callSuper = false)
    public static class FacilitiesQueryCriteriaDTO extends QueryDTO.QueryCriteriaDTO {
        /**
         * 字段名
         */
        @Query(prefixs = {"facilities", "facUser", "model"})
        @Schema(description = "字段名", extensions = @Extension(properties = {@ExtensionProperty(name = "modelName", value = QueryConstants.ModelNames.FACILITY)}))
        private String field;
    }

}

























