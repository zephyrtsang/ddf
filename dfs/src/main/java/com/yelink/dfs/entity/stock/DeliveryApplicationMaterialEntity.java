package com.yelink.dfs.entity.stock;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.product.MaterialEntity;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.oplog.formatter.DateFormatter;
import io.swagger.v3.oas.annotations.media.Schema;
import com.yelink.dfscommon.common.unit.config.UnitColumn;
import com.yelink.dfscommon.common.unit.config.UnitFormatColumn;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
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
@TableName("dfs_delivery_application_material")
public class DeliveryApplicationMaterialEntity extends Model<DeliveryApplicationMaterialEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    @OpLogField(name = "物料行id", isKey = true)
    private Integer id;

    /**
     * 销售出货单id
     */
    @Schema(description = "销售出货单id")
    @TableField(value = "delivery_application_id")
    private Integer deliveryApplicationId;

    /**
     * 销售出货单号
     */
    @Schema(description = "销售出货单号", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "delivery_application_num")
    private String deliveryApplicationNum;

    /**
     * 关联的销售订单物料行ID，用于数量相关字段回显
     */
    @Schema(description = "关联的销售订单物料行ID，用于数量相关字段回显")
    @TableField(value = "relate_order_material_id")
    private Integer relateOrderMaterialId;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "material_code")
    @UnitColumn
    @OpLogField(name = "物料编码", isKey = true)
    private String materialCode;

    /**
     * ERP关联物料行id
     */
    @Schema(description = "ERP关联物料行id")
    @TableField(value = "external_material_id")
    private String externalMaterialId;

    /**
     * 是否赠品,0非赠品、1赠品
     */
    @Schema(description = "是否赠品")
    @TableField(value = "is_gift")
    // @LogTag( name = "是否赠品")
    @OpLogField(name = "是否赠品")
    private Boolean isGift;

    /**
     * 是否赠品,0非赠品、1赠品
     */
    @TableField(exist = false)
    private String isGiftName;

    /**
     * 物料数量
     */
    @Schema(description = "物料数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "amount")
    @OpLogField(name = "物料数量")
    private Double amount;


    /**
     * 销售数量
     */
    @Schema(description = "销售数量")
    @TableField(value = "sales_quantity")
    @UnitFormatColumn
    @OpLogField(name = "销售数量")
    private Double salesQuantity;

    /**
     * 已出库数:关联的销售出库单(完成)的实际数量之和
     */
    @Schema(description = "已出库数")
    @TableField(value = "out_stock_quantity")
    @UnitFormatColumn
    @OpLogField(name = "已出库数")
    private Double outStockQuantity;
    /**
     * 已退货数、退货入库数:关联的退货入库单(完成)的实际数量之和
     */
    @Schema(description = "已退货数、退货入库数")
    @TableField(value = "return_in_quantity")
    @UnitFormatColumn
    @OpLogField(name = "已退货数、退货入库数")
    private Double returnInQuantity;

    @Schema(description = "客户物料编码")
    @TableField(value = "customer_material_code")
    @OpLogField(name = "客户物料编码")
    private String customerMaterialCode;

    @Schema(description = "客户物料名称")
    @TableField(value = "customer_material_name")
    @OpLogField(name = "客户物料名称")
    private String customerMaterialName;
    /**
     * 要货日期
     */
    @Schema(description = "要货日期")
    @TableField(value = "require_goods_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @OpLogField(name = "要货日期", formatter = DateFormatter.class)
    private Date requireGoodsDate;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    @TableField(exist = false)
    private MaterialEntity materialFields;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    @TableField(value = "sku_id")
    private Integer skuId;


    /**
     * 业务主体编码
     */
    @Schema(description = "业务主体编码")
    @TableField(value = "business_unit_code")
    @OpLogField(name = "业务主体编码")
    private String businessUnitCode;
    /**
     * 业务主体名称
     */
    @Schema(description = "业务主体名称")
    @TableField(value = "business_unit_name")
    @OpLogField(name = "业务主体名称")
    private String businessUnitName;

    /**
     * 销售出货单物料扩展字段1
     */
    @Schema(description = "销售出货单物料扩展字段1")
    @TableField(value = "delivery_application_material_extend_field_one")
    @OpLogField(name = "销售出货单物料扩展字段1")
    private String deliveryApplicationMaterialExtendFieldOne;
    /**
     * 销售出货单物料扩展字段2
     */
    @Schema(description = "销售出货单物料扩展字段2")
    @TableField(value = "delivery_application_material_extend_field_two")
    @OpLogField(name = "销售出货单物料扩展字段2")
    private String deliveryApplicationMaterialExtendFieldTwo;
    /**
     * 销售出货单物料扩展字段3
     */
    @Schema(description = "销售出货单物料扩展字段3")
    @TableField(value = "delivery_application_material_extend_field_three")
    @OpLogField(name = "销售出货单物料扩展字段3")
    private String deliveryApplicationMaterialExtendFieldThree;
    /**
     * 销售出货单物料扩展字段4
     */
    @Schema(description = "销售出货单物料扩展字段4")
    @TableField(value = "delivery_application_material_extend_field_four")
    @OpLogField(name = "销售出货单物料扩展字段5")
    private String deliveryApplicationMaterialExtendFieldFour;
    /**
     * 销售出货单物料扩展字段5
     */
    @Schema(description = "销售出货单物料扩展字段5")
    @TableField(value = "delivery_application_material_extend_field_five")
    @OpLogField(name = "销售出货单物料扩展字段5")
    private String deliveryApplicationMaterialExtendFieldFive;
    /**
     * 销售出货单物料扩展字段6
     */
    @Schema(description = "销售出货单物料扩展字段6")
    @TableField(value = "delivery_application_material_extend_field_six")
    @OpLogField(name = "销售出货单物料扩展字段6")
    private String deliveryApplicationMaterialExtendFieldSix;
    /**
     * 销售出货单物料扩展字段7
     */
    @Schema(description = "销售出货单物料扩展字段7")
    @TableField(value = "delivery_application_material_extend_field_seven")
    @OpLogField(name = "销售出货单物料扩展字段7")
    private String deliveryApplicationMaterialExtendFieldSeven;
    /**
     * 销售出货单物料扩展字段8
     */
    @Schema(description = "销售出货单物料扩展字段8")
    @TableField(value = "delivery_application_material_extend_field_eight")
    @OpLogField(name = "销售出货单物料扩展字段8")
    private String deliveryApplicationMaterialExtendFieldEight;
    /**
     * 销售出货单物料扩展字段9
     */
    @Schema(description = "销售出货单物料扩展字段9")
    @TableField(value = "delivery_application_material_extend_field_nine")
    @OpLogField(name = "销售出货单物料扩展字段9")
    private String deliveryApplicationMaterialExtendFieldNine;
    /**
     * 销售出货单物料扩展字段10
     */
    @Schema(description = "销售出货单物料扩展字段10")
    @TableField(value = "delivery_application_material_extend_field_ten")
    @OpLogField(name = "销售出货单物料扩展字段10")
    private String deliveryApplicationMaterialExtendFieldTen;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
