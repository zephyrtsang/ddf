package com.yelink.dfs.open.v1.production.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description: 物料替代方案
 * @Author: zengzhengfu
 * @Date: 2024/6/23
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ReplaceSchemeMaterialUpdateInsertDTO {

    /**
     * 替代物料编码
     */
    @Schema(description = "替代物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String replaceMaterialCode;

    /**
     * 替代bom子项类型（1001-标准件 1002-替代件）
     */
    @Schema(description = "替代bom子项类型（1001-标准件 1002-替代件）")
    private Integer replaceBomType;

    /**
     * 替代用量：分子
     */
    @Schema(description = "替代用量：分子，默认为1")
    private Double replaceMolecule;

    /**
     * 替代用量：分母
     */
    @Schema(description = "替代用量：分母，默认为1")
    private Double replaceDenominator;

    /**
     * 优先级
     */
    @Schema(description = "优先级")
    private Integer priority;

    /**
     * 替代物备注
     *
     * @param
     * @return
     */
    @Schema(description = "替代物备注")
    private String remark;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    private Integer skuId;

}
