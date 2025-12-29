package com.yelink.dfs.open.v2.bom.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author AI Assistant
 * @description BOM批量删除DTO
 * @Date 2025-08-26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomBatchDeleteDTO {

    /**
     * BOM删除列表
     */
    @Schema(description = "BOM删除列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "BOM删除列表不能为空")
    @Valid
    private List<BomDeleteDTO> boms;

}
