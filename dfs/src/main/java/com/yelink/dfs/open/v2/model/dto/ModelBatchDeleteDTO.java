package com.yelink.dfs.open.v2.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 工厂模型批量删除DTO
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ModelBatchDeleteDTO {
    
    @Schema(description = "模型编码列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "模型编码列表不能为空")
    private List<String> codes;
}