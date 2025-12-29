package com.yelink.dfscommon.entity.ams;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 采购收货单
 * @author zhuangweiqin
 * @Date 2021-08-06 16:11
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("ams_purchase_receipt")
public class PurchaseReceiptEntity extends Model<PurchaseReceiptEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "主键")
    @TableId(value = "receipt_id", type = IdType.AUTO)
    private Integer receiptId;

    /**
     * 发货单号
     */
    @Schema(description = "发货单号")
    @TableField(value = "receipt_code")
    private String receiptCode;

    /**
     * 采购单号（
     */
    @Schema(description = "采购单号")
    @TableField(value = "purchase_code")
    private String purchaseCode;

    /**
     * 发货单名称
     */
    @Schema(description = "发货单名称")
    @TableField(value = "receipt_name")
    private String receiptName;

    /**
     * 收货类型
     */
    @Schema(description = "收货类型")
    @TableField(value = "receipt_type")
    private String receiptType;

    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称")
    @TableField(value = "supplier_name")
    private String supplierName;

    /**
     * 供应商编码
     */
    @Schema(description = "供应商编码")
    @TableField(value = "supplier_code")
    private String supplierCode;

    /**
     * 供应商联系方式
     */
    @Schema(description = "供应商联系方式")
    @TableField(value = "supplier_phone")
    private String supplierPhone;

    /**
     * 收货时间
     */
    @Schema(description = "收货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "receipt_time")
    private Date receiptTime;

    /**
     * 收货单状态
     */
    @Schema(description = "收货单状态")
    @TableField(value = "state")
    private Integer state;

    /**
     * 完成时间,状态变成完成状态的时间
     */
    @Schema(description = "完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "finish_time")
    private Date finishTime;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 收货类型
     */
    @Schema(description = "收货类型名称")
    @TableField(exist = false)
    private String receiptTypeName;

    /**
     * 收货单状态名称
     */
    @Schema(description = "收货单状态名称")
    @TableField(exist = false)
    private String stateName;

    /**
     * 物料列表
     */
    @Schema(description = "物料列表")
    @TableField(exist = false)
    private List<PurchaseReceiptMaterialEntity> materials;

    /**
     * 采购收货的行物料(只存在一个物料，用于下推使用)
     */
    @Schema(description = "采购收货的行物料(只存在一个物料，用于下推使用)")
    @TableField(exist = false)
    private PurchaseReceiptMaterialEntity lineMaterialEntities;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(exist = false)
    private String updateByNickName;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(exist = false)
    private String createByNickName;

    /**
     * 审核人
     */
    @Schema(description = "审核人")
    @TableField(value = "approver")
    @LogTag(name = "批准人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    private String approver;

    /**
     * 审核人名字
     */
    @Schema(description = "审核人名字")
    @TableField(exist = false)
    private String approverName;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    @TableField(value = "actual_approver")
    @LogTag(name = "审核人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    private String actualApprover;

    /**
     * 实际审批人签名地址
     */
    @Schema(description = "实际审批人签名地址")
    @TableField(exist = false)
    private String actualApproverSignatureUrl;

    /**
     * 实际审批人名字
     */
    @Schema(description = "实际审批人名字")
    @TableField(exist = false)
    private String actualApproverName;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    @TableField(value = "approval_status")
    @LogTag(name = "审批状态")
    private Integer approvalStatus;

    /**
     * 审批状态名称
     */
    @Schema(description = "审批状态名称")
    @TableField(exist = false)
    private String approvalStatusName;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

    /**
     * 审批建议
     */
    @Schema(description = "审批建议")
    @TableField(value = "approval_suggestion")
    @LogTag(name = "审批建议")
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @TableField(value = "approval_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

    @Schema(description = "")
    @TableField(exist = false)
    private MaterialEntity materialFields;

    /**
     * 供应商地址
     */
    @Schema(description = "供应商地址")
    @TableField(exist = false)
    private String supplierAdr;

    @Override
    public Serializable pkVal() {
        return this.receiptId;
    }

}
