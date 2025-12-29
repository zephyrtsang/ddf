package com.yelink.dfscommon.dto.common.config;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OrderTypeTreeInsertDTO {

    /**
     * 编码
     */
    @Schema(description = "编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    /**
     * 名称
     */
    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    /**
     * 关联的单据大类编码
     */
    @Schema(description = "父路径，如果不填，则为单据大类。如果填了，则为单据大类下的业务类型")
    private String relatedCategoryCode = "";

    /**
     * 描述
     */
    @Schema(description = "描述")
    private String description;

    /**
     * 业务类型下的单据类型列表
     */
    @Schema(description = "业务类型下的单据类型列表，如果未放置在业务类型下，系统会默认添加和单据大类名称相同的业务类型数据，将单据类型自动放置到业务类型下")
    private List<OrderTypeItemInsertDTO> orderTypeItems;


}
