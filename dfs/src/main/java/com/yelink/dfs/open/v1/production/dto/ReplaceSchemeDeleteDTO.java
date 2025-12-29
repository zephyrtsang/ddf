package com.yelink.dfs.open.v1.production.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/12/31
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ReplaceSchemeDeleteDTO {

    /**
     * 方案编码
     */
    @Schema(description = "方案编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "方案编码不能为空")
    private String schemeCode;

    /**
     * 方案名称
     */
    @Schema(description = "方案名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "方案名称不能为空")
    private String schemeName;

}
