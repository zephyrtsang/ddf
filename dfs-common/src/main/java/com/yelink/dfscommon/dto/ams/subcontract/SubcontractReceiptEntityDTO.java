package com.yelink.dfscommon.dto.ams.subcontract;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author
 * @Date 2021-12-20 20:01
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SubcontractReceiptEntityDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Integer id;

    /**
     * 收货单号
     */
    private String receiptNumber;

    /**
     * 委外订单号（多个用/分割）
     */
    private String subcontractOrder;

    /**
     * 优先级
     */
    private String priority;

    /**
     * 供应商
     */
    private String supplier;

    /**
     * 供应商联系方式
     */
    private String supplierContact;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 联系方式
     */
    private String supplierPhone;

    /**
     * 地址
     */
    private String supplierAddr;

    /**
     * 物料编码(2.7版本取消该字段，下版本删除)
     */
    private String materialCode;

    /**
     * 收货时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date receiptTime;

    /**
     * 收货数量
     */
    private Double receiptQuantity;

    /**
     * 入库数量
     */
    private Double inputQuantity;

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
     * 物料字段
     */
    private MaterialEntity materialFields;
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

    /**
     * 委外订单号集合
     */
    private List<String> subcontractOrders;

}
