package com.yelink.dfs.entity.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zm
 * @description 替代方案关联BOM对象
 * @Date 2021/5/26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ReplaceSchemeRelateBomVO {

    /**
     * BOMid
     */
    @Schema(description = "BOMid")
    private Integer id;

    /**
     * BOMid
     */
    @Schema(description = "bom子物料id")
    private Integer bomMaterialId;

    /**
     * bom编码
     */
    @Schema(description = "bom编码")
    private String bomNum;

    /**
     * bom主物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * bom主物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * bom主物料特征信息
     */
    @Schema(description = "特征信息")
    private String skuName;

    /**
     * bom子物料拓展字段
     */
    @Schema(description = "子物料拓展字段")
    private Object extendOne;

}
