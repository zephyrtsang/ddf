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

import java.util.Date;

/**
 * @author lx
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "v_ams_sale_return", schema = "dfs_metrics")
public class DataxSaleReturnEntity extends Model<DataxSaleReturnEntity> {

    /**
     * 主键
     */
    @Schema(description = "主键")
    @TableId(value = "sale_return_id", type = IdType.AUTO)
    private Integer saleReturnId;

    /**
     * 销售退货单号
     */
    @Schema(description = "销售退货单号")
    @TableField(value = "sale_return_code")
    private String saleReturnCode;

    /**
     * 销售退货单名称
     */
    @Schema(description = "销售退货单名称")
    @TableField(value = "sale_return_name")
    private String saleReturnName;

    /**
     * 单据类型
     */
    @Schema(description = "单据类型")
    @TableField(value = "return_type")
    private String returnType;

    /**
     * 业务类型
     */
    @Schema(description = "业务类型")
    @TableField(value = "business_type")
    private String businessType;

    /**
     * 关联单据类型
     */
    @Schema(description = "关联单据类型")
    @TableField(value = "related_type")
    private String relatedType;

    /**
     * 关联单据
     */
    @Schema(description = "关联单据")
    @TableField(value = "related_code")
    private String relatedCode;


    /**
     * 客户名称
     */
    @Schema(description = "客户名称")
    @TableField(value = "customer_name")
    private String customerName;

    /**
     * 客户编码
     */
    @Schema(description = "客户编码")
    @TableField(value = "customer_code")
    private String customerCode;


    /**
     * 收货单状态
     */
    @Schema(description = "销售退货单状态")
    @TableField(value = "state")
    private Integer state;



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
     * 审核人
     */
    @Schema(description = "审核人")
    @TableField(value = "approval")
    private String approval;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    @TableField(value = "actual_approval")
    private String actualApproval;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    @TableField(value = "approval_status")
    private Integer approvalStatus;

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
    private String approvalSuggestion;


    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @TableField(value = "approval_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

}
