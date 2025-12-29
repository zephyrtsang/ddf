package com.yelink.dfscommon.entity.ams;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author
 * @Date 2021-12-20 20:01
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SubcontractOrderDetailEntity {

    /**
     * 主键
     */
    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 关联委外订单id
     */
    @Schema(description = "关联委外订单id")
    @TableField(value = "order_id")
    private Integer orderId;

    /**
     * 委外订单号
     */
    @Schema(description = "委外订单号")
    @TableField(value = "subcontract_order_number")
    private String subcontractOrderNumber;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    @TableField(value = "sku_id")
    private Integer skuId;

    /**
     * 数量
     */
    @Schema(description = "数量")
    @TableField(value = "quantity")
    private Double quantity;

    /**
     * 计划开始时间
     */
    @Schema(description = "计划开始时间")
    @TableField(value = "plan_start_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planStartTime;

    /**
     * 计划完成时间
     */
    @Schema(description = "计划完成时间")
    @TableField(value = "plan_end_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planEndTime;

    /**
     * 优先级
     */
    @Schema(description = "优先级")
    @TableField(value = "priority")
    private String priority;

    /**
     * 供应商
     */
    @Schema(description = "供应商")
    @TableField(value = "supplier")
    private String supplier;

    /**
     * 物料行备注
     */
    @Schema(description = "物料行备注")
    @TableField(value = "material_remark")
    private String materialRemark;

    /**
     * 工艺id
     */
    @Schema(description = "工艺id")
    @TableField(value = "craft_id")
    private Integer craftId;
    /**
     * 工序id
     */
    @Schema(description = "工序id")
    @TableField(value = "procedure_id")
    private Integer procedureId;
    /**
     * 工序名称
     */
    @Schema(description = "工序名称")
    @TableField(value = "procedure_name")
    private String procedureName;
    /**
     * 工作中心id
     */
    @Schema(description = "工作中心id")
    @TableField(value = "work_center_id")
    private Integer workCenterId;
    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称")
    @TableField(value = "work_center_name")
    private String workCenterName;

    /**
     * 实际数量（完成数量）
     */
    @Schema(description = "实际数量（完成数量）")
    @TableField(value = "finish_count")
    private Double finishCount;
    /**
     * 计量单位
     */
    @Schema(description = "计量单位")
    @TableField(value = "measure_unit")
    private String measureUnit;
    /**
     * 实际数量（计量单位）
     */
    @Schema(description = "实际数量（计量单位）")
    @TableField(value = "measure_finish_count")
    private Double measureFinishCount;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;
    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(exist = false)
    private String createByName;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    @TableField(value = "update_by")
    private String updateBy;
    @Schema(description = "修改人")
    @TableField(exist = false)
    private String updateByName;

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
     * 物料字段
     */
    @Schema(description = "物料字段")
    @TableField(exist = false)
    private MaterialEntity materialFields;

    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称")
    @TableField(exist = false)
    private String supplierName;

    /**
     * 联系方式
     */
    @Schema(description = "联系方式")
    @TableField(exist = false)
    private String supplierPhone;

    /**
     * 地址
     */
    @Schema(description = "地址")
    @TableField(exist = false)
    private String supplierAddr;

    /**
     * 审批人
     */
    @Schema(description = "审批人")
    @TableField(exist = false)
    private String approverName;

    /**
     * 库存数量
     */
    @Schema(description = "库存数量")
    @TableField(exist = false)
    private Double stockQuantity;

    /**
     * 已领料数
     */
    @Schema(description = "已领料数")
    @TableField(value = "picking_quantity")
    private Double pickingQuantity;

    /**
     * 已入库数
     */
    @Schema(description = "已入库数")
    @TableField(value = "inventory_quantity")
    private Double inventoryQuantity;

    /**
     * 采购数量：采购需求对应的采购订单，对应数量求和，除创建和取消状态的单据。
     */
    @Schema(description = "采购数量：关联采购订单对应物料数量求和，除创建和取消状态的单据。")
    @TableField(exist = false)
    private Double purchaseQuantity;

    /**
     * 收货数量: 取生效、完成委外收货单收货数量
     */
    @Schema(description = "收货数量")
    @TableField(value = "receipt_quantity")
    private Double receiptQuantity;

}
