package com.yelink.dfs.open.v2.craft.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhenghengqiu
 * @Date 2025/3/24 16:26
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftAppendixDTO {

    /**
     * 工艺编码
     */
    @Schema(description = "工艺编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "工艺编码不能为空")
    private String craftCode;

    /**
     * 工位类型
     */
    @Schema(description = "工位类型")
    private String facType;

    /**
     * 是否是模板，默认否
     */
    @Schema(description = "是否是模板，默认否")
    private Boolean isTemplate = false;
}
