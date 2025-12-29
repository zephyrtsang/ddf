package com.yelink.dfs.open.v2.craft.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class CraftProcedureDefectSchemeUpdateDTO extends BaseCraftProcedureConfigDTO {


    /**
     * 质检方案名称
     */
    @Schema(description = "质检方案名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String schemeName;
}


