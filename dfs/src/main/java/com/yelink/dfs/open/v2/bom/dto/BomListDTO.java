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
 * @description BOM批量操作包装类
 * @Date 2025-08-27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "BOM批量操作请求")
public class BomListDTO {

    /**
     * BOM列表
     */
    @Schema(description = "BOM列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @Valid
    @NotEmpty(message = "BOM列表不能为空")
    private List<BomUpdateInsertDTO> boms;
}
