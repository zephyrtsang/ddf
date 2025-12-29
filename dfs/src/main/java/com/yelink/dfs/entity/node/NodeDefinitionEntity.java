package com.yelink.dfs.entity.node;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author xiong
 * @Date 2022-04-22 10:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_node_definition")
public class NodeDefinitionEntity extends Model<NodeDefinitionEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 节点编号
     */
    @TableField(value = "node_definition_code")
    private String nodeDefinitionCode;

    /**
     * 节点名称
     */
    @TableField(value = "node_definition_name")
    private String nodeDefinitionName;

    /**
     * 上报类型
     */
    @TableField(value = "report_type")
    private String reportType;
    /**
     * 上报类型
     */
    @TableField(value = "false")
    private String reportTypeName;

    /**
     * 上报子类型
     */
    @TableField(value = "report_sub_type")
    private String reportSubType;

    /**
     * 上报子类型
     */
    @TableField(value = "false")
    private String reportSubTypeName;

    /**
     * 上报单据
     */
    @TableField(value = "report_bill")
    private String reportBill;
    /**
     * 上报单据
     */
    @TableField(value = "false")
    private String reportBillName;

    /**
     * 部门名称
     */
    @TableField(value = "department_name")
    private String departmentName;

    /**
     * 状态 1-创建 2-生效 3-作废
     */
    @TableField(value = "state")
    private Integer state;
    /**
     * 状态名称
     */
    @TableField(value = "false")
    private String stateName;

    /**
     * 审批人
     */
    @TableField(value = "approver")
    private String approver;
    /**
     * 审批人
     */
    @TableField(value = "false")
    private String approverName;


    /**
     * 审批时间
     */
    @TableField(value = "approval_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

    /**
     * 实际审批人
     */
    @TableField(value = "actual_approver")
    private String actualApprover;

    /**
     * 实际审批人签名地址
     */
    @TableField(exist = false)
    private String actualApproverSignatureUrl;

    /**
     * 实际审批人
     */
    @TableField(value = "false")
    private String actualApproverName;

    /**
     * 审批状态(1-已审核 2-已批准 3-驳回)
     */
    @TableField(value = "approval_status")
    private Integer approvalStatus;
    /**
     * 实际审批人
     */
    @TableField(value = "false")
    private String approvalStatusName;

    /**
     * 审批建议
     */
    @TableField(value = "approval_suggestion")
    private String approvalSuggestion;

    /**
     * 备注
     */
    @TableField(value = "remark")
    private String remark;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;
    /**
     * 创建人
     */
    @TableField(value = "false")
    private String createByName;

    /**
     * 修改人
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 节点异常ids
     */
    @TableField(exist = false)
    private List<Integer> nodeExceptionIds;
    /**
     * 节点异常信息
     */
    @TableField(exist = false)
    private List<NodeExceptionEntity> nodeExceptionEntities;

    /**
     * 节点最新记录
     */
    @TableField(exist = false)
    private NodeProcessReportRecordEntity lastRecord;

    /**
     * 大屏节点最新记录
     */
    @TableField(exist = false)
    private String screenState;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
