package com.yelink.dfs.open.v2.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 工厂模型类型同步DTO
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "模型批量操作请求")
public class ModelSyncDTO {
    
    @Schema(description = "模型类型列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "模型类型列表不能为空")
    private List<ModelInsertOrUpdateDTO> models;
}