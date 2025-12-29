package com.yelink.dfs.open.v2.rule.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

/**
 * 规则类型配置新增DTO
 */
@Data
@Builder
public class ParentRuleTypeConfigInsertDTO {

    @NotNull(message = "类型编码不能为空")
    @Schema(description = "类型编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String parentType;

    @NotBlank(message = "类型名称不能为空")
    @Schema(description = "类型名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String parentModuleName;

}