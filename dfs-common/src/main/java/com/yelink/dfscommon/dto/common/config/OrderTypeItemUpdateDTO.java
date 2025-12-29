package com.yelink.dfscommon.dto.common.config;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@ToString
public class OrderTypeItemUpdateDTO {

    @NotNull
    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer id;
    @Schema(description = "描述")
    private String description;
    @Schema(description = "是否默认（默认为否）")
    private Boolean isDefault = false;
    @Schema(description = "是否启用（默认为启用）")
    private Boolean enable = true;
    @Schema(description = "顺序")
    private Integer sort = 1;
    @Schema(description = "描述")
    private String businessType;

}
