package com.yelink.dfscommon.dto.ams.subcontract;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author
 * @Date 2021-12-20 20:01
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SubcontractMaterialEntityDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Integer id;

    /**
     * 物料清单号
     */
    private String materialOrderNumber;

    /**
     * 关联类型
     */
    private String relateType;

    /**
     * 关联单据
     */
    private String relateNumber;

    /**
     * 计划数量
     */
    private Double planQuantity;

    /**
     * 状态
     */
    private Integer state;

    /**
     * 审批状态
     */
    private Integer approvalStatus;

    /**
     * 审批人
     */
    private String approver;

    /**
     * 实际审批人
     */
    private String actualApprover;

    /**
     * 审批意见
     */
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

    /**
     * 创建人
     */
    private String createBy;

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
     * 状态
     */
    private String stateName;

    /**
     * 审批状态
     */
    private String approvalStatusName;


    /**
     * 关联类型
     */
    private String relateTypeName;


    /**
     * 创建人
     */
    private String createByName;

    /**
     * 审批人
     */
    private String approverName;

    /**
     * 实际审批人
     */
    private String actualApproverName;



}
