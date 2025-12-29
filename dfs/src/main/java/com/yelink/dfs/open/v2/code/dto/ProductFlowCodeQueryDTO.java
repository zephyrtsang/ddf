package com.yelink.dfs.open.v2.code.dto;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.domain.QueryDTO;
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
 * @author zhenghengqiu
 * @Date 2025/3/24 16:26
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductFlowCodeQueryDTO extends QueryDTO<ProductFlowCodeQueryDTO.CustomerQueryCriteriaDTO> {

    /**
     * 附加查询信息
     */
    @Schema(description =
            """
                    materialFields: 查询关联的物料信息
                    extendMap: 扩展属性
                    """)
    private List<String> queryAddition = new ArrayList<>();

    @Data
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CustomerQueryCriteriaDTO extends QueryCriteriaDTO {
        /**
         * 字段名
         */
        @Schema(description = "字段名", extensions = @Extension(properties = {@ExtensionProperty(name = "modelName", value = QueryConstants.ModelNames.PRODUCT_FLOW_CODE)}))
        private String field;
    }
}
