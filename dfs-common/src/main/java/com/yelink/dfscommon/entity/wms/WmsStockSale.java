package com.yelink.dfscommon.entity.wms;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

@Data
@TableName("wms_stock_sale")
public class WmsStockSale extends Model<WmsStockSale> {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 销售出入库单号
     */
    @TableField(value = "order_no")
    private String orderNo;

    /**
     * 类型
     * stockSaleOut:销售出库单
     * salesReturnReceiptDoc:销售退货入库
     */
    @TableField(value = "type")
    private String type;

    /**
     * 关联单据类型
     */
    @TableField(value = "ref_type")
    private String refType;

    /**
     * 关联单据号
     */
    @TableField(value = "ref_order_no")
    private String refOrderNo;

    /**
     * 计划时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "plan_time")
    private Date planTime;

    /**
     * 实际时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "actual_time")
    private Date actualTime;


    /**
     * 申请人名称
     */
    @TableField(value = "apply_user_name")
    private String applyUserName;

    /**
     * 申请人昵称
     */
    @TableField(value = "apply_user_nick_name")
    private String applyUserNickName;

    /**
     * 申请人联系电话
     */
    @TableField(value = "apply_user_phone")
    private String applyUserPhone;

    /**
     * 仓库Code
     */
    @TableField(value = "warehouse_code")
    private String warehouseCode;

    /**
     * 仓库名称
     */
    @TableField(value = "warehouse_name")
    private String warehouseName;


    /**
     * 仓管员名字
     */
    @TableField(value = "warehouse_user_name")
    private String warehouseUserName;

    /**
     * 仓管员昵称
     */
    @TableField(value = "warehouse_user_nick_name")
    private String warehouseUserNickName;

    /**
     * 仓管员联系电话
     */
    @TableField(value = "warehouse_user_phone")
    private String warehouseUserPhone;


    /**
     * 审批人名称
     */
    @TableField(value = "approver_user_name")
    private String approverUserName;

    /**
     * 审批人名称
     */
    @TableField(value = "approver_user_nick_name")
    private String approverUserNickName;

    /**
     * 实际审批人名称
     */
    @TableField(value = "actual_approver_user_name")
    private String actualApproverUserName;

    /**
     * 实际审批人名称
     */
    @TableField(value = "actual_approver_user_nick_name")
    private String actualApproverUserNickName;

    /**
     * 状态 0-创建 1-生效 2-完成 3-关闭 4-取消
     */
    @TableField(value = "status")
    private Integer status;

    /**
     * 审批状态 1-待审批  2-已审批 3-已驳回
     */
    @TableField(value = "audit_status")
    private Integer auditStatus;


    /**
     * 审批时间
     */
    @TableField(value = "audit_time")
    private Date auditTime;

    /**
     * 是否已删除 0-否 1-是
     */
    @TableField(value = "deleted")
    private Integer deleted;

    /**
     * 创建者
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新者
     */
    @TableField(value = "modify_by")
    private String modifyBy;

    /**
     * 更新时间
     */
    @TableField(value = "modify_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date modifyTime;

    /**
     * 备注
     */
    @TableField(value = "remark")
    private String remark;

    /**
     * 审批原因
     */
    @TableField(value = "approval_reason")
    private String approvalReason;

    @TableField(value = "effect_by")
    private String effectBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "effect_time")
    private Date  effectTime;
    @TableField(value = "complete_by")
    private String completeBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "complete_time")
    private Date  completeTime;
    /**
     * 是否PDA新增
     */
    @Schema(description = "是否PDA新增")
    @TableField(value = "is_pda_add")
    private Integer isPdaAdd;

    @Schema(description = "货主编码")
    @TableField(value = "shipper_code")
    private String shipperCode;
    @Schema(description = "货主名称")
    @TableField(value = "shipper_name")
    private String shipperName;
}
