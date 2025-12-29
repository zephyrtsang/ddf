package com.yelink.dfs.open.v2.craft.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@ToString
public class CraftProcedureProcessAssemblyDTO {

    @Schema(description = "主键; 仅更新时使用")
    private Integer id;

    @NotBlank
    @Schema(description = "工装编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String processAssemblyCode;

    @NotBlank
    @Schema(description = "数量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Double number;
}


