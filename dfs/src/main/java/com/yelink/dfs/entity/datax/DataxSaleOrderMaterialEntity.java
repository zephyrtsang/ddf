package com.yelink.dfs.entity.datax;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author idea
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "v_ams_sale_order_material",schema = "dfs_metrics")
public class DataxSaleOrderMaterialEntity extends Model<DataxSaleOrderMaterialEntity> {

    /**
     * 主键
     */
    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 销售订单id
     */
    @Schema(description = "销售订单id")
    @TableField(value = "sale_order_id")
    private Integer saleOrderId;

    /**
     * 销售订单号
     */
    @Schema(description = "销售订单号")
    @TableField(value = "sale_order_number")
    private String saleOrderNumber;

    @Schema(description = "行号")
    @TableField(value = "line_number")
    private String lineNumber;

    /**
     * 物料 id
     */
    @Schema(description = "物料 id")
    @TableField(value = "material_id")
    private Integer materialId;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 销售数量
     */
    @Schema(description = "销售数量")
    @TableField(value = "sales_quantity")
    private Double salesQuantity;

    /**
     * 出货数量
     */
    @Schema(description = "出货数量")
    @TableField(value = "applied_quantity")
    private Double appliedQuantity;

    /**
     * 排产数量
     */
    @Schema(description = "排产数量")
    @TableField(value = "scheduled_production_quantity")
    private Double scheduledProductionQuantity;

    /**
     * 生产数量
     */
    @Schema(description = "生产数量")
    @TableField(value = "production_quantity")
    private Double productionQuantity;

    /**
     * 不合格数
     */
    @Schema(description = "不合格数")
    @TableField(value = "unqualified_quantity")
    private Double unqualifiedQuantity;

    /**
     * 出货申请数量
     */
    @Schema(description = "出货申请数量")
    @TableField(value = "applied_shipment_quantity")
    private Double appliedShipmentQuantity;

    /**
     * 出库数量
     */
    @Schema(description = "出库数量")
    @TableField(value = "out_stock_quantity")
    private Double outStockQuantity;

    /**
     * 计划生产数量
     */
    @Schema(description = "计划生产数量")
    @TableField(value = "planned_production_quantity")
    private Double plannedProductionQuantity;

    /**
     * 下单日期/接单日期
     */
    @Schema(description = "下单日期/接单日期")
    @TableField(value = "order_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date orderDate;

    /**
     * 要货日期
     */
    @Schema(description = "要货日期")
    @TableField(value = "require_goods_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date requireGoodsDate;

    /**
     * 发货日期
     */
    @Schema(description = "发货日期")
    @TableField(value = "delivery_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date deliveryDate;

    /**
     * 发货状态（0-未发货  1-已发货 2-部分发货）
     */
    @Schema(description = "发货状态（0-未发货  1-已发货 2-部分发货）")
    @TableField(value = "shipment_status")
    private Integer shipmentStatus;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 单价
     */
    @Schema(description = "单价")
    @TableField(value = "price")
    private Double price;

    /**
     * 总价
     */
    @Schema(description = "总价")
    @TableField(value = "total_price")
    private Double totalPrice;

    /**
     * 业务单元名称
     */
    @Schema(description = "业务单元名称")
    @TableField(value = "business_unit_name")
    private String businessUnitName;

}
