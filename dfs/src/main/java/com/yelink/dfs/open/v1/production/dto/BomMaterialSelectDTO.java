package com.yelink.dfs.open.v1.production.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuangweiqin
 * @Date 2021-04-06 19:38
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomMaterialSelectDTO {

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * skuId
     */
    @Schema(description = "skuId")
    private Integer skuId;

    /**
     * bom编码
     */
    @Schema(description = "bom编码")
    private String bomCode;

    /**
     * 生产状态
     */
    @Schema(description = "生产状态(testProduction-试产,massProduction-量产)")
    private String productionState;


}
