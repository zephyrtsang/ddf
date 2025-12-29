package com.yelink.dfscommon.entity.ams;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import com.yelink.dfscommon.entity.dfs.NodeSequenceEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2022-08-22 14:55
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_sale_order_material")
public class SaleOrderMaterialEntity extends Model<SaleOrderMaterialEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 销售订单物料行号
     */
    @Schema(description = "销售订单物料行号")
    @TableField(value = "line_number")
    private Integer lineNumber;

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

    /**
     * 产品行标识（ERP产品唯一标识符）
     */
    @Schema(description = "产品行标识（ERP产品唯一标识符）")
    @TableField(value = "product_row_id")
    private String productRowId;

    /**
     * 物料 id
     */
    @Schema(description = "物料 id")
    @TableField(value = "material_id")
    private Integer materialId;
    /**
     * ERP关联物料行id
     */
    @Schema(description = "ERP关联物料行id")
    @TableField(value = "external_material_id")
    private String externalMaterialId;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 优先级（1-正常、2-优先、3-加急、4-特急）
     */
    @Schema(description = "优先级（1-正常、2-优先、3-加急、4-特急）")
    @TableField(value = "priority")
    @LogTag(name = "优先级")
    private String priority;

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
     * 订单物料备注--由客户自定义填写
     */
    @Schema(description = "订单物料备注--由客户自定义填写")
    @TableField(value = "material_remark")
    private String materialRemark;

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

    @TableField(exist = false)
    private String customerCode;
    /**
     * 客户名称
     */
    @Schema(description = "客户名称")
    @TableField(exist = false)
    private String customerName;

    /**
     * 客户订单编号
     */
    @Schema(description = "客户订单编号")
    @TableField(value = "customer_order_number")
    private String customerOrderNumber;

    /**
     * 客户物料编码
     */
    @Schema(description = "客户物料编码")
    @TableField(value = "customer_material_code")
    private String customerMaterialCode;

    /**
     * 客户物料名称
     */
    @Schema(description = "客户物料名称")
    @TableField(value = "customer_material_name")
    private String customerMaterialName;

    /**
     * 客户物料规格
     */
    @Schema(description = "客户物料规格")
    @TableField(value = "customer_specification")
    private String customerSpecification;

    /**
     * 销售数量
     */
    @Schema(description = "销售数量")
    @TableField(value = "sales_quantity")
    private Double salesQuantity;

    /**
     * 计划生产数量(关联的非取消状态的生产订单下的计划数量之和)
     */
    @Schema(description = "计划生产数量(关联的非取消状态的生产订单下的计划数量之和)")
    @TableField(value = "planned_production_quantity")
    private Double plannedProductionQuantity;

    /**
     * 物料库存数量(2.10版本)
     */
    @Schema(description = "物料库存数量")
    @TableField(exist = false)
    private Double inventoryQuantity;

    /**
     * 排产数量(关联的非取消状态的生产工单的计划数量之和)
     */
    @Schema(description = "排产数量(关联的非取消状态的生产工单的计划数量之和)")
    @TableField(value = "scheduled_production_quantity")
    private Double scheduledProductionQuantity;

    /**
     * 生产数量(关联的非取消状态的生产工单的完成数量之和)
     * 最后一个工序的工单
     */
    @Schema(description = "生产数量(关联的非取消状态的生产工单的完成数量之和)")
    @TableField(value = "production_quantity")
    private Double productionQuantity;

    /**
     * 不合格数(关联的非取消状态的生产工单的不合格数之和)
     * 最后一个工序的工单
     */
    @Schema(description = "不合格数量(关联的非取消状态的生产工单的不合格数之和)")
    @TableField(value = "unqualified_quantity")
    private Double unqualifiedQuantity;

    /**
     * 出货申请数量(关联的非取消状态的出货申请单的数量之和)
     */
    @Schema(description = "出货申请数量(关联的非取消状态的出货申请单的数量之和)")
    @TableField(value = "applied_shipment_quantity")
    private Double appliedShipmentQuantity;

    /**
     * 发货数量、出货数量(关联的非取消状态的发货单的数量之和)
     */
    @Schema(description = "发货数量、出货数量(关联的非取消状态的发货单的数量之和)")
    @TableField(value = "applied_quantity")
    private Double appliedQuantity;

    /**
     * 出库数量
     *  关联的销售出库单(完成状态)的实际数量之和
     */
    @Schema(description = "出库数量")
    @TableField(value = "out_stock_quantity")
    private Double outStockQuantity;

    /**
     * 退货数量
     *  关联的销售退货入库单(完成状态)的实际数量之和
     */
    @Schema(description = "退货数量")
    @TableField(value = "return_quantity")
    private Double returnQuantity;

    /**
     * 未发货数量
     * 未发货数量=销售数量-出库数量+退库数量
     */
    @Schema(description = "未发货数量")
    @TableField(exist = false)
    private Double notDeliveredQuantity;

    /**
     * 合单状态(0-否 1-被合 2-合)
     */
    @Schema(description = "合单状态(0-否 1-被合 2-合)")
    @TableField(value = "merged_state")
    private Integer mergedState;

    /**
     * 关联的合单号
     */
    @Schema(description = "关联的合单号")
    @TableField(value = "merge_order_number")
    private String mergeOrderNumber;

    /**
     * 发货状态（0-未发货  1-已发货 2-部分发货）
     */
    @Schema(description = "发货状态（0-未发货  1-已发货 2-部分发货）")
    @TableField(value = "shipment_status")
    private Integer shipmentStatus;

    /**
     * 发货状态名称
     */
    @Schema(description = "发货状态名称")
    @TableField(exist = false)
    private String shipmentStatusName;

    /**
     * 是否赠品,0非赠品、1赠品
     */
    @Schema(description = "是否赠品")
    @TableField(value = "is_gift")
    private Boolean isGift;

    /**
     * 包装方式
     */
    @Schema(description = "包装方式")
    @TableField(value = "packing_method")
    private String packingMethod;

    /**
     * 辅材型号
     */
    @Schema(description = "辅材型号")
    @TableField(value = "auxiliary_material_model")
    private String auxiliaryMaterialModel;

    /**
     * 下单日期/接单日期
     */
    @Schema(description = "下单日期/接单日期")
    @TableField(value = "order_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date orderDate;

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
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    @LogTag(name = "创建人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    private String createBy;

    /**
     * 创建人名字
     */
    @Schema(description = "创建人名字")
    @TableField(exist = false)
    private String createName;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    @TableField(value = "update_by")
    @LogTag(name = "修改人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    private String updateBy;

    /**
     * 同步时间
     */
    @Schema(description = "同步时间")
    @TableField(value = "synchronization_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date synchronizationTime;

    /**
     * 订单物料是否变更
     * @param
     * @return
     */
    @Schema(description = "订单物料是否变更")
    @TableField(value = "material_is_change")
    private Boolean materialIsChange;

    /**
     * 订单物料变更时间
     * @param
     * @return
     */
    @Schema(description = "订单物料变更时间")
    @TableField(value = "material_change_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date materialChangeTime;

     /**
     * 状态名
     */
    @Schema(description = "状态名")
    @TableField(exist = false)
    private String stateName;

    /**
     * 销售订单物料关联的上报节点信息
     */
    @Schema(description = "销售订单物料关联的上报节点信息")
    @TableField(exist = false)
    private List<NodeSequenceEntity> nodeSequenceJson;

    /**
     * 物料 当前库存数量
     */
    @Schema(description = "物料 当前库存数量")
    @TableField(exist = false)
    private Double stockQuantity;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    @TableField(exist = false)
    private MaterialEntity materialFields;

    /**
     * 订单来源（国内、国外）
     */
    @Schema(description = "订单来源（国内、国外）")
    @TableField(exist = false)
    private String saleOrderSource;

    @Schema(description = "")
    @TableField(exist = false)
    private Integer state;

    /**
     * 完成率
     */
    @Schema(description = "完成率")
    @TableField(exist = false)
    private Double completionRate;

    /**
     * 合格率
     */
    @Schema(description = "合格率")
    @TableField(exist = false)
    private Double passRate;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    @TableField(value = "sku_id")
    private Integer skuId;

    /**
     * 销售订单物料拓展字段1
     */
    @Schema(description = "销售订单物料拓展字段1")
    @TableField(value = "sale_order_material_extend_field_one")
    private String saleOrderMaterialExtendFieldOne;
    /**
     * 销售订单物料拓展字段2
     */
    @Schema(description = "销售订单物料拓展字段2")
    @TableField(value = "sale_order_material_extend_field_two")
    private String saleOrderMaterialExtendFieldTwo;
    /**
     * 销售订单物料拓展字段3
     */
    @Schema(description = "销售订单物料拓展字段3")
    @TableField(value = "sale_order_material_extend_field_three")
    private String saleOrderMaterialExtendFieldThree;
    /**
     * 销售订单物料拓展字段4
     */
    @Schema(description = "销售订单物料拓展字段4")
    @TableField(value = "sale_order_material_extend_field_four")
    private String saleOrderMaterialExtendFieldFour;
    /**
     * 销售订单物料拓展字段5
     */
    @Schema(description = "销售订单物料拓展字段5")
    @TableField(value = "sale_order_material_extend_field_five")
    private String saleOrderMaterialExtendFieldFive;

    /**
     * 销售订单物料拓展字段6
     */
    @Schema(description = "销售订单物料拓展字段6")
    @TableField(value = "sale_order_material_extend_field_six")
    private String saleOrderMaterialExtendFieldSix;
    /**
     * 销售订单物料拓展字段7
     */
    @Schema(description = "销售订单物料拓展字段7")
    @TableField(value = "sale_order_material_extend_field_seven")
    private String saleOrderMaterialExtendFieldSeven;
    /**
     * 销售订单物料拓展字段8
     */
    @Schema(description = "销售订单物料拓展字段8")
    @TableField(value = "sale_order_material_extend_field_eight")
    private String saleOrderMaterialExtendFieldEight;
    /**
     * 销售订单物料拓展字段9
     */
    @Schema(description = "销售订单物料拓展字段9")
    @TableField(value = "sale_order_material_extend_field_nine")
    private String saleOrderMaterialExtendFieldNine;
    /**
     * 销售订单物料拓展字段10
     */
    @Schema(description = "销售订单物料拓展字段10")
    @TableField(value = "sale_order_material_extend_field_ten")
    private String saleOrderMaterialExtendFieldTen;

    /**
     * 业务单元编码
     */
    @Schema(description = "业务单元编码")
    @TableField(value = "business_unit_code")
    private String businessUnitCode;
    /**
     * 业务单元名称
     */
    @Schema(description = "业务单元名称")
    @TableField(value = "business_unit_name")
    private String businessUnitName;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
