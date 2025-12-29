package com.yelink.dfs.open.v2.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 工厂模型详情查询DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "工厂模型详情查询DTO")
public class ModelDetailQueryDTO {
    
    @Schema(description = "模型类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "模型类型不能为空")
    private String type;
    
    @Schema(description = "模型名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "模型名称不能为空")
    private String name;
}