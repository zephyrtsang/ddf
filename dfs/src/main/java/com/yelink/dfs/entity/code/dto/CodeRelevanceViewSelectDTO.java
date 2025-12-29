package com.yelink.dfs.entity.code.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import jakarta.validation.constraints.NotBlank;

/**
 * @author yangyang
 * @Description 条码关联关系
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CodeRelevanceViewSelectDTO {

    /**
     * 条码
     */
    @Schema(description = "条码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String code;

    /**
     * 查询类型，destination:去向（原料->成品），trace:溯源（成品->原料）
     */
    @Schema(description = "查询类型，destination:去向（原料->成品），trace:溯源（成品->原料）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String selectType;

    /**
     * 视图类型，code:条码视图，bom:Bom视图
     */
    @Schema(description = "视图类型，code:条码视图，bom:Bom视图", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String viewType;
}
