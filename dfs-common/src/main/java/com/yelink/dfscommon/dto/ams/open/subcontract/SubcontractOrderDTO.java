package com.yelink.dfscommon.dto.ams.open.subcontract;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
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
public class SubcontractOrderDTO {

    /**
     * 主键
     */
    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 委外订单号
     */
    @Schema(description = "委外订单号")
    @TableField(value = "subcontract_order_number")
    private String subcontractOrderNumber;

    /**
     * 销售订单号
     */
    @Schema(description = "销售订单号")
    @TableField(value = "sale_order_number")
    private String saleOrderNumber;

    /**
     * 客户
     */
    @Schema(description = "客户")
    @TableField(value = "customer")
    private String customer;

    /**
     * 客户联系方式
     */
    @Schema(description = "客户联系方式")
    @TableField(value = "customer_contact")
    private String customerContact;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "material_code")
    private String materialCode;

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
     * 计划开始时间
     */
    @Schema(description = "计划开始时间")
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
     * 销售订单数量
     */
    @Schema(description = "销售订单数量")
    @TableField(value = "sales_quantity")
    private Double salesQuantity;

    /**
     * 交货期
     */
    @Schema(description = "交货期")
    @TableField(value = "delivery_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date deliveryTime;

    /**
     * 供应商
     */
    @Schema(description = "供应商")
    @TableField(value = "supplier")
    private String supplier;

    /**
     * 状态
     */
    @Schema(description = "状态，1-创建 2-生效 3-完成 4-关闭 5-取消")
    @TableField(value = "state")
    private Integer state;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态,1-待审批 2-已审批 3-驳回")
    @TableField(value = "approval_status")
    private Integer approvalStatus;

    /**
     * 审批人
     */
    @Schema(description = "审批人")
    @TableField(value = "approver")
    private String approver;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    @TableField(value = "actual_approver")
    private String actualApprover;

    /**
     * 审批意见
     */
    @Schema(description = "审批意见")
    @TableField(value = "approval_suggestion")
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @TableField(value = "approval_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    @TableField(value = "update_by")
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
