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
public class CraftProcedurePostDTO {

    @Schema(description = "主键; 仅更新时使用")
    private Integer id;

    @NotBlank
    @Schema(description = "岗位编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String postCode;

    /**
     * 数量
     */
    @Schema(description = "数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    @Min(0)
    private Integer number;
}


