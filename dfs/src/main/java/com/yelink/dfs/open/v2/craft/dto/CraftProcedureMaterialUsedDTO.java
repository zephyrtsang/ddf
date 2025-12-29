package com.yelink.dfs.open.v2.craft.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@ToString
public class CraftProcedureMaterialUsedDTO {

    @Schema(description = "主键; 仅更新时使用")
    private Integer id;

    @Schema(description = "物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String materialCode;

    @Schema(description = "用量", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    @Min(0)
    private Double number;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "扩展字段1")
    private String extend;

    @Schema(description = "扩展字段2")
    private String extend2;

    @Schema(description = "扩展字段3")
    private String extend3;

    @Schema(description = "扩展字段4")
    private String extend4;

    @Schema(description = "扩展字段5")
    private String extend5;

    @Schema(description = "唯一标识符")
    private String uniCode;
}


