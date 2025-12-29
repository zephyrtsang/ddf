package com.yelink.dfs.open.v2.craft.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.ToString;

import java.util.Optional;

/**
 * @author idea
 */
@Data
@ToString
public class CraftUnitDTO {

    @Schema(description = "工艺编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String originCode;

    @Schema(description = "工艺版本号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String craftVersion;

    @Schema(description = "是否是模板; 默认否")
    private Boolean isTemplate;

    public Boolean getIsTemplate() {
        return Optional.ofNullable(isTemplate).orElse(false);
    }
}
