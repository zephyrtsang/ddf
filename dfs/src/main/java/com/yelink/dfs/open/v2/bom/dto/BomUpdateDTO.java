package com.yelink.dfs.open.v2.bom.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author AI Assistant
 * @description BOM单个更新DTO
 * @Date 2025-08-26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomUpdateDTO {

    /**
     * BOM信息
     */
    @Schema(description = "BOM信息", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "BOM信息不能为空")
    @Valid
    private BomUpdateInsertDTO bom;

}
