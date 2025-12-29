package com.yelink.dfscommon.dto.ams.purchase;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuangweiqin
 * @Date 2021-04-10 16:43
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseMaterialDTO {

    /**
     * 物料id
     */
    @Schema(description = "物料id")
    private Integer materialId;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    /**
     * 实际采购数量
     */
    @Schema(description = "实际采购数量")
    private Double num;

    /**
     * 计划采购数量
     */
    @Schema(description = "计划采购数量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Double planNum;

    /**
     * 成本单价
     */
    @Schema(description = "成本单价")
    private Double price;

    /**
     * 物料描述
     */
    @Schema(description = "物料描述")
    private String materialDesc;

    /**
     * 物料备注
     */
    @Schema(description = "物料备注")
    private String materialRemark;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    private Integer skuId;

}
