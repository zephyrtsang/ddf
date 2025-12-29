package com.yelink.dfs.entity.datax;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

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
@TableName(value = "v_ams_product_order", schema = "dfs_metrics")
public class DataxProductOrderEntity extends Model<DataxProductOrderEntity> {


    /**
     * 生产订单id
     */
    @Schema(description = "生产订单id")
    @TableId(value = "product_order_id", type = IdType.AUTO)
    private Integer productOrderId;

    /**
     * 生产订单编号
     */
    @Schema(description = "生产订单编号")
    @TableField(value = "product_order_number")
    private String productOrderNumber;


    /**
     * 订单状态 1-创建，2-生效，3- 完成 4-关闭 5-取消'
     */
    @Schema(description = "订单状态 1-创建，2-生效，3- 完成 4-关闭 5-取消")
    @TableField(value = "state")
    private Integer state;

    /**
     * 客户代号（客户编号）
     */
    @Schema(description = "客户代号（客户编号）")
    @TableField(value = "customer_code")
    private String customerCode;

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


    @TableField(value = "customer_name")
    private String customerName;



    /**
     * 关联的上级生产订单号
     */
    @Schema(description = "关联的上级生产订单号")
    @TableField(value = "related_order_num")
    private String relatedOrderNum;

    /**
     * 关联的根订单
     */
    @Schema(description = "关联的根订单")
    @TableField(value = "related_root_order_num")
    private String relatedRootOrderNum;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

    /**
     * 指定审批人
     */
    @Schema(description = "指定审批人")
    @TableField(value = "approver")
    // @LogTag(name = "批准人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "批准人")
    private String approver;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    @TableField(value = "actual_approver")
    // @LogTag(name = "审核人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "审核人")
    private String actualApprover;


    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    @TableField(value = "approval_status")
    // @LogTag(name = "审批状态")
    @OpLogField(name = "审批状态")
    private Integer approvalStatus;


    /**
     * 审批建议
     */
    @Schema(description = "审批建议")
    @TableField(value = "approval_suggestion")
    // @LogTag(name = "审批建议")
    @OpLogField(name = "审批建议")
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @TableField(value = "approval_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;


    /**
     * 导入时间
     */
    @Schema(description = "导入时间")
    @TableField(value = "import_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date importTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    // @LogTag(name = "创建人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "创建人")
    private String createBy;

    @TableField(exist = false)
    private DataxProductOrderMaterialEntity productOrderMaterial;
}
