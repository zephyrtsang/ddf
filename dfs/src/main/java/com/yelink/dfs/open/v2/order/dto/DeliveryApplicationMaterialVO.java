package com.yelink.dfs.open.v2.order.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.product.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2021-05-10 10:31
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeliveryApplicationMaterialVO {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Schema(description = "id")
    private Integer id;

    /**
     * 销售出货单id
     */
    @Schema(description = "销售出货单id")
    private Integer deliveryApplicationId;

    /**
     * 销售出货单号
     */
    @Schema(description = "销售出货单号")
    private String deliveryApplicationNum;

    /**
     * 关联的销售订单物料行ID，用于数量相关字段回显
     */
    @Schema(description = "关联的销售订单物料行ID，用于数量相关字段回显")
    private Integer relateOrderMaterialId;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "material_code")
    private String materialCode;



    /**
     * ERP关联物料行id
     */
    @Schema(description = "ERP关联物料行id")
    private String externalMaterialId;

    /**
     * 是否赠品,0非赠品、1赠品
     */
    @Schema(description = "是否赠品")
    private Boolean isGift;

    /**
     * 是否赠品,0非赠品、1赠品
     */
    @Schema(description = "是否赠品")
    private String isGiftName;

    /**
     * 物料数量
     */
    @Schema(description = "物料数量")
    private Double amount;


    /**
     * 销售数量
     */
    @Schema(description = "销售数量")
    private Double salesQuantity;

    /**
     * 已出库数:关联的销售出库单(完成)的实际数量之和
     */
    @Schema(description = "已出库数")
    private Double outStockQuantity;
    /**
     * 已退货数、退货入库数:关联的退货入库单(完成)的实际数量之和
     */
    @Schema(description = "已退货数、退货入库数")
    private Double returnInQuantity;

    @Schema(description = "客户物料编码")
    private String customerMaterialCode;

    @Schema(description = "客户物料名称")
    private String customerMaterialName;
    /**
     * 要货日期
     */
    @Schema(description = "要货日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date requireGoodsDate;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private MaterialEntity materialFields;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    private Integer skuId;


    /**
     * 业务主体编码
     */
    @Schema(description = "业务主体编码")
    private String businessUnitCode;
    /**
     * 业务主体名称
     */
    @Schema(description = "业务主体名称")
    private String businessUnitName;

    /**
     * 销售出货单物料扩展字段1
     */
    @Schema(description = "销售出货单物料扩展字段1")
    private String deliveryApplicationMaterialExtendFieldOne;
    /**
     * 销售出货单物料扩展字段2
     */
    @Schema(description = "销售出货单物料扩展字段2")
    private String deliveryApplicationMaterialExtendFieldTwo;
    /**
     * 销售出货单物料扩展字段3
     */
    @Schema(description = "销售出货单物料扩展字段3")
    private String deliveryApplicationMaterialExtendFieldThree;
    /**
     * 销售出货单物料扩展字段4
     */
    @Schema(description = "销售出货单物料扩展字段4")
    private String deliveryApplicationMaterialExtendFieldFour;
    /**
     * 销售出货单物料扩展字段5
     */
    @Schema(description = "销售出货单物料扩展字段5")
    private String deliveryApplicationMaterialExtendFieldFive;
    /**
     * 销售出货单物料扩展字段6
     */
    @Schema(description = "销售出货单物料扩展字段6")
    private String deliveryApplicationMaterialExtendFieldSix;
    /**
     * 销售出货单物料扩展字段7
     */
    @Schema(description = "销售出货单物料扩展字段7")
    private String deliveryApplicationMaterialExtendFieldSeven;
    /**
     * 销售出货单物料扩展字段8
     */
    @Schema(description = "销售出货单物料扩展字段8")
    private String deliveryApplicationMaterialExtendFieldEight;
    /**
     * 销售出货单物料扩展字段9
     */
    @Schema(description = "销售出货单物料扩展字段9")
    private String deliveryApplicationMaterialExtendFieldNine;
    /**
     * 销售出货单物料扩展字段10
     */
    @Schema(description = "销售出货单物料扩展字段10")
    private String deliveryApplicationMaterialExtendFieldTen;


    /**
     * 销售出货单物料扩展字段10
     */
    @Schema(description = "销售出货单物料扩展字段10")
    private DeliveryApplicationVO deliveryApplicationVO;


}
