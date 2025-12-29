package com.yelink.dfs.open.v2.defect.dto;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.swagger.annotation.Query;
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
public class RecordWorkOrderUnqualifiedQueryDTO extends QueryDTO<RecordWorkOrderUnqualifiedQueryDTO.CustomerQueryCriteriaDTO> {

    /**
     * 附加查询信息
     */
    @Schema(description =
            """
                    picUrls: 图片信息
                    sumEntity: 不良总览信息
                    workOrderEntity: 不良总览关联的工单信息（展示该信息时，sumEntity必传）
                    materialFields: 不良总览关联的物料信息（展示该信息时，sumEntity必传）
                    """)
    private List<String> queryAddition = new ArrayList<>();

    @Data
    @ToString
    @EqualsAndHashCode(callSuper = true)
    public static class CustomerQueryCriteriaDTO extends QueryDTO.QueryCriteriaDTO {
        /**
         * 字段名
         */
        @Query(prefixs = {"recordWorkOrderUnqualified"})
        @Schema(description = "字段名", extensions = @Extension(properties = {@ExtensionProperty(name = "modelName", value = QueryConstants.ModelNames.DEFECT_RECORD_DETAIL)}))
        private String field;
    }
}
