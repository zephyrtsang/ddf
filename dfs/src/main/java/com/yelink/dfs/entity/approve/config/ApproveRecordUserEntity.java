package com.yelink.dfs.entity.approve.config;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.constant.approve.config.WechatApprovalStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zhuangweiqin
 * @Date 2021-11-16 15:49
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_approve_record_user")
public class ApproveRecordUserEntity extends Model<ApproveRecordUserEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 记录ID
     */
    @Schema(description = "记录ID")
    @TableField("record_id")
    private Integer recordId;

    /**
     * 节点的全路径编码，父级编码.子级编码
     */
    @Schema(description = "节点的全路径编码，父级编码.子级编码")
    @TableField("full_path_code")
    private String fullPathCode;

    /**
     * 单据编号
     */
    @Schema(description = "单据编号")
    @TableField("order_number")
    private String orderNumber;

    /**
     * 审批流程节点
     */
    @Schema(description = "审批流程节点")
    @TableField("process_node")
    private String processNode;

    /**
     * 审批人账号
     */
    @Schema(description = "审批人账号")
    @TableField("approver_id")
    private String approverId;

    /**
     * 审批人名称
     */
    @Schema(description = "审批人名称")
    @TableField("approver")
    private String approver;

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
    @TableField("approval_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

    /**
     * 审批时间戳
     */
    @Schema(description = "审批时间戳")
    @TableField("approval_timestamp")
    private String approvalTimestamp;

    /**
     * 是否高亮显示
     */
    @Schema(description = "是否高亮显示")
    @TableField(exist = false)
    private Boolean isHighlight;

    /**
     * 获取根编码（即单据类型）
     *
     * @return
     */
    @JSONField(serialize = false)
    public String getRootFullPathCode() {
        String[] model = fullPathCode.split("\\.");
        if (model.length > 0) {
            return model[0];
        }
        return null;
    }

    public String getApprovalStatusName() {
        return WechatApprovalStatusEnum.getNameByCode(approvalStatus);
    }

    public Boolean getIsHighlight() {
        return WechatApprovalStatusEnum.getUserIsHighlight(approvalStatus);
    }

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
