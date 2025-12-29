package com.yelink.dfs.open.v2.bom.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author AI Assistant
 * @description BOM删除DTO
 * @Date 2025-08-26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomDeleteDTO {

    /**
     * BOM编号
     */
    @Schema(description = "BOM编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "BOM编号不能为空")
    private String bomNum;

    /**
     * BOM版本
     */
    @Schema(description = "BOM版本")
    private String version;

}
