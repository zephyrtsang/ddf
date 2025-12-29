package com.yelink.dfs.entity.product.vo;

import com.yelink.dfs.entity.product.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuang
 * @description 替代方案对象
 * @Date 2021/5/26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ReplaceSchemeVO {

    /**
     * 方案编码
     */
    @Schema(description = "方案编码")
    private String schemeCode;

    /**
     * 方案名称
     */
    @Schema(description = "方案名称")
    private String schemeName;

    /**
     * 主物料编码
     */
    @Schema(description = "主物料编码")
    private String mainMaterialCode;

    /**
     * 主用量：分子
     */
    @Schema(description = "主用量：分子")
    private Double mainMolecule;

    /**
     * 主用量：分母
     */
    @Schema(description = "主用量：分母")
    private Double mainDenominator;

    /**
     * 替代方案物料行id
     */
    @Schema(description = "替代方案物料行id")
    private Integer replaceMaterialId;

    /**
     * 替代物料编码
     */
    @Schema(description = "替代物料编码")
    private String replaceMaterialCode;

    /**
     * 替代用量：分子
     */
    @Schema(description = "替代用量：分子")
    private Double replaceMolecule;

    /**
     * 替代用量：分母
     */
    @Schema(description = "替代用量：分母")
    private Double replaceDenominator;

    /**
     * 主物料拓展字段
     */
    @Schema(description = "主物料拓展字段")
    private MaterialEntity mainMaterialFields;

    /**
     * 替代物料拓展字段
     */
    @Schema(description = "替代物料拓展字段")
    private MaterialEntity replaceMaterialFields;


}
