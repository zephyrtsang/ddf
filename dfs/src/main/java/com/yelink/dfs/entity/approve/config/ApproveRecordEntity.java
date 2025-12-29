package com.yelink.dfs.entity.approve.config;

import com.alibaba.fastjson.annotation.JSONField;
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
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-11-16 15:49
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_approve_record")
public class ApproveRecordEntity extends Model<ApproveRecordEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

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
     * 外部审批编号
     */
    @Schema(description = "外部审批编号")
    @TableField("outer_approve_number")
    private String outerApproveNumber;

    /**
     * 审批类型，0：关闭，1：系统审批，2：企微审批
     */
    @Schema(description = "审批类型，0：关闭，1：系统审批，2：企微审批")
    @TableField("approve_type")
    private Integer approveType;

    /**
     * 审批类型名称
     */
    @Schema(description = "审批类型名称")
    @TableField(exist = false)
    private String approveTypeName;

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
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField("update_by")
    private String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField("create_by")
    private String createBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField("update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 审批流程节点
     */
    @Schema(description = "审批流程节点")
    @TableField("process_node")
    private String processNode;

    /**
     * uuid，标识一次审批流程
     */
    @Schema(description = "uuid，标识一次审批流程")
    @TableField("uuid")
    private String uuid;

    /**
     * 节点审批方式：1-或签；2-会签
     */
    @Schema(description = "节点审批方式：1-或签；2-会签")
    @TableField("node_approve_type")
    private Integer nodeApproveType;

    @Schema(description = "节点审批方式名称：1-或签；2-会签")
    @TableField(exist = false)
    private String nodeApproveTypeName;

    /**
     * 子节点
     */
    @Schema(description = "子节点")
    @TableField(exist = false)
    private List<ApproveRecordEntity> children;

    /**
     * 审批人列表
     */
    @Schema(description = "审批人列表")
    @TableField(exist = false)
    private List<ApproveRecordUserEntity> recordUserEntities;

    /**
     * 是否高亮显示
     */
    @Schema(description = "是否高亮显示")
    @TableField(exist = false)
    private Boolean isHighlight;

    /**
     * 获取根编码（即单据类型）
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

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
