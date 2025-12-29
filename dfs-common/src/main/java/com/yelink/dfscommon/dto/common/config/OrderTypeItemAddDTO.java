package com.yelink.dfscommon.dto.common.config;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@ToString
@Builder
public class OrderTypeItemAddDTO {

    @NotNull
    @Schema(description = "关联的业务类型编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String businessTypeCode;
    @Schema(description = "编码,非必填，不填则系统会随机生成一个编码")
    private String code;
    @NotNull
    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;
    @Schema(description = "描述")
    private String description;
    @Schema(description = "是否默认（默认为否）")
    private Boolean isDefault = false;
    @Schema(description = "是否启用（默认为启用）")
    private Boolean enable = true;
    @Schema(description = "顺序")
    private Integer sort = 1;

}
