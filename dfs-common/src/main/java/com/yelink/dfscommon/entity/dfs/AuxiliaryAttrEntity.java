package com.yelink.dfscommon.entity.dfs;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.dfscommon.constant.dfs.AuxiliaryAttrStateEnum;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.oplog.formatter.DateFormatter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2021-03-08 09:32
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_auxiliary_attr")
public class AuxiliaryAttrEntity extends Model<AuxiliaryAttrEntity> {

    @Schema(hidden = true)
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 特征参数编号
     */
    @Schema(description = "特征参数编号")
    @TableField(value = "auxiliary_attr_code")
    @OpLogField(name = "特征参数编号", isKey = true)
    private String auxiliaryAttrCode;

    /**
     * 特征参数名称
     */
    @Schema(description = "特征参数名称")
    @TableField(value = "auxiliary_attr_name")
    @OpLogField(name = "特征参数名称")
    private String auxiliaryAttrName;

    /**
     * 状态（1-创建 2-启用 3-停用 4-废弃）
     */
    @Schema(description = "状态（1-创建 2-启用 3-停用 4-废弃）")
    @TableField(value = "state")
    @OpLogField(name = "状态", enumClass = AuxiliaryAttrStateEnum.class)
    private Integer state;

    /**
     * 审核人
     */
    @Schema(description = "审核人")
    @TableField(value = "approver")
    @LogTag(name = "批准人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "审核人")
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
    @OpLogField(name = "实际审批人")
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
    @OpLogField(name = "审批状态", enumClass = ApprovalStatusEnum.class)
    private Integer approvalStatus;

    /**
     * 审批状态名称
     */
    @Schema(description = "审批状态名称")
    @TableField(exist = false)
    private String approvalStatusName;

    /**
     * 审批建议
     */
    @Schema(description = "审批建议")
    @TableField(value = "approval_suggestion")
    @LogTag(name = "审批建议")
    @OpLogField(name = "审批建议")
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @TableField(value = "approval_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @OpLogField(name = "审批时间", formatter = DateFormatter.class)
    private Date approvalTime;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    protected String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    protected String createBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    protected Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    protected Date createTime;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    @OpLogField(name = "备注")
    protected String remark;

    /**
     * 创建人姓名
     */
    @Schema(description = "创建人姓名")
    @TableField(exist = false)
    protected String createByNickname;

    /**
     * 修改人姓名
     */
    @Schema(description = "修改人姓名")
    @TableField(exist = false)
    protected String updateByNickName;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    @TableField(exist = false)
    @LogTag(name = "状态")
    protected String stateName;

    /**
     * 关联的特征值列表
     */
    @Schema(description = "关联的特征值列表")
    @TableField(exist = false)
    @OpLogField(name = "绑定的特征值")
    protected List<AuxiliaryAttrValueEntity> valueEntities;

    /**
     * 使用到的编码规则id
     *
     * @param
     * @return
     */
    @TableField(exist = false)
    @ExcelIgnore
    private Integer numberRuleId;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
