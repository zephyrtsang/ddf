package com.yelink.dfscommon.dto.ams.open.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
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
 * @author zhuangweiqin
 * @Date 2022-08-22 14:55
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SaleOrderMaterialUpdateDTO {

    /**
     * 主键
     */
    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 物料 id
     */
    @Schema(description = "物料 id", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "material_id")
    private Integer materialId;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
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
    @Schema(description = "要货日期", requiredMode = Schema.RequiredMode.REQUIRED)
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
     * 客户订单编号
     */
    @Schema(description = "客户订单编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "customer_order_number")
    private String customerOrderNumber;

    /**
     * 客户物料名称
     */
    @Schema(description = "客户物料名称")
    @TableField(value = "customer_material_name")
    private String customerMaterialName;

    /**
     * 客户规格
     */
    @Schema(description = "客户规格")
    @TableField(value = "customer_specification")
    private String customerSpecification;

    /**
     * 销售数量
     */
    @Schema(description = "销售数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "sales_quantity")
    private Double salesQuantity;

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
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    @LogTag(name = "创建人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    private String createBy;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    @TableField(value = "update_by")
    @LogTag(name = "修改人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    private String updateBy;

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

}
