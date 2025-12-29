package com.yelink.dfscommon.entity.qms;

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
 * 来料检验单
 *
 * @author sunwu
 * @Date 2023/5/30 12:28
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class IncomingInspectionEntity {

    @Schema(description = "incomingInspectionId")
    @TableId(value = "incoming_inspection_id", type = IdType.AUTO)
    private Integer incomingInspectionId;
    /**
     * 来料检验单号
     */
    @Schema(description = "来料检验单号")
    @TableField("order_number")
    private String orderNumber;
    /**
     * 状态，创建、生效、完成、关闭
     */
    @Schema(description = "状态")
    @TableField("state")
    private Integer state;

    @Schema(description = "状态名称")
    @TableField(exist = false)
    private String stateName;
    /**
     * 完成时间,状态变成完成状态的时间
     */
    @Schema(description = "完成时间,状态变成完成状态的时间")
    @TableField("finish_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date finishTime;
    /**
     * 关联采购收货单单号
     */
    @Schema(description = "关联采购收货单单号")
    @TableField("purchase_receipt_number")
    private String purchaseReceiptNumber;
    /**
     * 关联采购订单单号
     */
    @Schema(description = "关联采购订单单号")
    @TableField("purchase_order_number")
    private String purchaseOrderNumber;
    /**
     * 供应商编码
     */
    @Schema(description = "供应商编码")
    @TableField("supplier_code")
    private String supplierCode;
    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称")
    @TableField("supplier_name")
    private String supplierName;
    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField("remark")
    private String remark;
    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    @TableField("approval_status")
    private Integer approvalStatus;

    @Schema(description = "审批状态名称")
    @TableField(exist = false)
    private String approvalStatusName;
    /**
     * 审批建议
     */
    @Schema(description = "审批建议")
    @TableField("approval_suggestion")
    private String approvalSuggestion;
    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("approval_time")
    private Date approvalTime;
    /**
     * 指定审批人
     */
    @Schema(description = "指定审批人")
    @TableField("approver")
    private String approver;

    @Schema(description = "指定审批人姓名")
    @TableField(exist = false)
    private String approverName;
    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    @TableField("actual_approver")
    private String actualApprover;

    @Schema(description = "实际审批人姓名")
    @TableField(exist = false)
    private String actualApproverName;
    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField("update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField("create_by")
    private String createBy;

    @Schema(description = "创建人姓名")
    @TableField(exist = false)
    private String createByName;
    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField("update_by")
    private String updateBy;

    @Schema(description = "更新人姓名")
    @TableField(exist = false)
    private String updateByName;

}
