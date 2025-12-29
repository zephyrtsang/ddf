package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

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
public class NodeDefinitionEntity extends Model<NodeDefinitionEntity> {


    /**
     * Id
     */
    private Integer id;

    /**
     * 节点编号
     */
    private String nodeDefinitionCode;

    /**
     * 节点名称
     */
    private String nodeDefinitionName;

    /**
     * 上报类型
     */
    private String reportType;
    /**
     * 上报类型
     */
    private String reportTypeName;

    /**
     * 上报子类型
     */
    private String reportSubType;

    /**
     * 上报子类型
     */
    private String reportSubTypeName;

    /**
     * 上报单据
     */
    private String reportBill;
    /**
     * 上报单据
     */
    private String reportBillName;

    /**
     * 部门名称
     */
    private String departmentName;

    /**
     * 状态 1-创建 2-生效 3-作废
     */
    private Integer state;
    /**
     * 状态名称
     */
    private String stateName;

    /**
     * 审批人
     */
    private String approver;
    /**
     * 审批人
     */
    private String approverName;


    /**
     * 审批时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

    /**
     * 实际审批人
     */
    private String actualApprover;

    /**
     * 实际审批人
     */
    private String actualApproverName;

    /**
     * 审批状态(1-已审核 2-已批准 3-驳回)
     */
    private Integer approvalStatus;
    /**
     * 实际审批人
     */
    private String approvalStatusName;

    /**
     * 审批建议
     */
    private String approvalSuggestion;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建人
     */
    private String createBy;
    /**
     * 创建人
     */
    private String createByName;

    /**
     * 修改人
     */
    private String updateBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 节点异常ids
     */
    private List<Integer> nodeExceptionIds;

    /**
     * 大屏节点最新记录
     */
    @TableField(exist = false)
    private String screenState;


}
