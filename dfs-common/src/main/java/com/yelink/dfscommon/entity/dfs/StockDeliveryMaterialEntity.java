package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author zengzhengfu
 * @Date 2021-05-07 17:43
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_stock_delivery_material")
public class StockDeliveryMaterialEntity extends Model<StockDeliveryMaterialEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 发货单id
     */
    @Schema(description = "发货单id")
    @TableField(value = "delivery_id")
    private Integer deliveryId;

    /**
     * 物料编号
     */
    @Schema(description = "物料编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "materiel_code")
    private String materielCode;


    /**
     * ERP关联物料行id
     */
    @Schema(description = "ERP关联物料行id")
    @TableField(value = "external_material_id")
    private String externalMaterialId;



    /**
     * 数量
     */
    @Schema(description = "数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "amount")
    private Double amount;



    /**
     * 业务主体编码
     */
    @Schema(description = "业务主体编码")
    @TableField(value = "business_unit_code")
    private String businessUnitCode;
    /**
     * 业务主体名称
     */
    @Schema(description = "业务主体名称")
    @TableField(value = "business_unit_name")
    private String businessUnitName;


    /**
     * 单价
     */
    @Schema(description = "单价")
    @TableField(exist = false)
    private Double price;

    /**
     * 总价
     */
    @Schema(description = "总价")
    @TableField(exist = false)
    private Double totalPrice;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    @TableField(exist = false)
    private MaterialEntity materialFields;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
