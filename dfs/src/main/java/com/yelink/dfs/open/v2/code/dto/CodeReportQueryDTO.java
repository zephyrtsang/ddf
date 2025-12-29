package com.yelink.dfs.open.v2.code.dto;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.domain.QueryDTO;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhenghengqiu
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class CodeReportQueryDTO extends QueryDTO<CodeReportQueryDTO.CustomerQueryCriteriaDTO> {

    /**
     * 附加查询信息
     */
    @Schema(description =
            """
                    workOrderEntity: 工单信息
                    materialFields: 工单的物料信息（展示该信息时，workOrderEntity必传）
                    """)
    private List<String> queryAddition = new ArrayList<>();

    @Data
    @ToString
    @EqualsAndHashCode(callSuper = true)
    public static class CustomerQueryCriteriaDTO extends QueryCriteriaDTO {
        /**
         * 字段名
         */
        @Schema(description = "字段名", extensions = @Extension(properties = {@ExtensionProperty(name = "modelName", value = QueryConstants.ModelNames.CODE_REPORT)}))
        private String field;
    }
}
