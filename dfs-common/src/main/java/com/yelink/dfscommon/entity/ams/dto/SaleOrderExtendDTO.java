package com.yelink.dfscommon.entity.ams.dto;

import com.yelink.dfscommon.entity.ams.SaleOrderMaterialEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 销售订单拓展字段实体
 *
 * @author zhuangweiqin
 * @Date 2022-08-22 15:15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SaleOrderExtendDTO {

    /**
     * 销售订单拓展字段1
     */
    private String saleOrderExtendFieldOne;
    /**
     * 销售订单拓展字段2
     */
    private String saleOrderExtendFieldTwo;
    /**
     * 销售订单拓展字段3
     */
    private String saleOrderExtendFieldThree;
    /**
     * 销售订单拓展字段4
     */
    private String saleOrderExtendFieldFour;
    /**
     * 销售订单拓展字段5
     */
    private String saleOrderExtendFieldFive;

    /**
     * 销售订单拓展字段6
     */
    private String saleOrderExtendFieldSix;
    /**
     * 销售订单拓展字段7
     */
    private String saleOrderExtendFieldSeven;
    /**
     * 销售订单拓展字段8
     */
    private String saleOrderExtendFieldEight;
    /**
     * 销售订单拓展字段9
     */
    private String saleOrderExtendFieldNine;
    /**
     * 销售订单拓展字段10
     */
    private String saleOrderExtendFieldTen;

    /**
     * 销售订单物料拓展字段1
     */
    private String saleOrderMaterialExtendFieldOne;
    /**
     * 销售订单物料拓展字段2
     */
    private String saleOrderMaterialExtendFieldTwo;
    /**
     * 销售订单物料拓展字段3
     */
    private String saleOrderMaterialExtendFieldThree;
    /**
     * 销售订单物料拓展字段4
     */
    private String saleOrderMaterialExtendFieldFour;
    /**
     * 销售订单物料拓展字段5
     */
    private String saleOrderMaterialExtendFieldFive;

    /**
     * 销售订单物料拓展字段6
     */
    private String saleOrderMaterialExtendFieldSix;
    /**
     * 销售订单物料拓展字段7
     */
    private String saleOrderMaterialExtendFieldSeven;
    /**
     * 销售订单物料拓展字段8
     */
    private String saleOrderMaterialExtendFieldEight;
    /**
     * 销售订单物料拓展字段9
     */
    private String saleOrderMaterialExtendFieldNine;
    /**
     * 销售订单物料拓展字段10
     */
    private String saleOrderMaterialExtendFieldTen;

    /**
     * 组装销售订单拓展字段实体，用于字段映射下推
     */
    public static SaleOrderExtendDTO getSaleOrderExtendDTO(SaleOrderVO saleOrderEntity, SaleOrderMaterialEntity saleOrderMaterial) {
        return SaleOrderExtendDTO.builder()
                .saleOrderExtendFieldOne(saleOrderEntity.getSaleOrderExtendFieldOne())
                .saleOrderExtendFieldTwo(saleOrderEntity.getSaleOrderExtendFieldTwo())
                .saleOrderExtendFieldThree(saleOrderEntity.getSaleOrderExtendFieldThree())
                .saleOrderExtendFieldFour(saleOrderEntity.getSaleOrderExtendFieldFour())
                .saleOrderExtendFieldFive(saleOrderEntity.getSaleOrderExtendFieldFive())
                .saleOrderExtendFieldSix(saleOrderEntity.getSaleOrderExtendFieldSix())
                .saleOrderExtendFieldSeven(saleOrderEntity.getSaleOrderExtendFieldSeven())
                .saleOrderExtendFieldEight(saleOrderEntity.getSaleOrderExtendFieldEight())
                .saleOrderExtendFieldNine(saleOrderEntity.getSaleOrderExtendFieldNine())
                .saleOrderExtendFieldTen(saleOrderEntity.getSaleOrderExtendFieldTen())
                .saleOrderMaterialExtendFieldOne(saleOrderMaterial.getSaleOrderMaterialExtendFieldOne())
                .saleOrderMaterialExtendFieldTwo(saleOrderMaterial.getSaleOrderMaterialExtendFieldTwo())
                .saleOrderMaterialExtendFieldThree(saleOrderMaterial.getSaleOrderMaterialExtendFieldThree())
                .saleOrderMaterialExtendFieldFour(saleOrderMaterial.getSaleOrderMaterialExtendFieldFour())
                .saleOrderMaterialExtendFieldFive(saleOrderMaterial.getSaleOrderMaterialExtendFieldFive())
                .saleOrderMaterialExtendFieldSix(saleOrderMaterial.getSaleOrderMaterialExtendFieldSix())
                .saleOrderMaterialExtendFieldSeven(saleOrderMaterial.getSaleOrderMaterialExtendFieldSeven())
                .saleOrderMaterialExtendFieldEight(saleOrderMaterial.getSaleOrderMaterialExtendFieldEight())
                .saleOrderMaterialExtendFieldNine(saleOrderMaterial.getSaleOrderMaterialExtendFieldNine())
                .saleOrderMaterialExtendFieldTen(saleOrderMaterial.getSaleOrderMaterialExtendFieldTen())
                .build();
    }

}
