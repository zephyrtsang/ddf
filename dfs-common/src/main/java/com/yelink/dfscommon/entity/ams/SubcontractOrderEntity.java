package com.yelink.dfscommon.entity.ams;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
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
public class SubcontractOrderEntity {

    /**
     * 主键
     */
    @Schema(description = "主键")
    private Integer id;

    /**
     * 委外订单号
     */
    @Schema(description = "委外订单号")
    private String subcontractOrderNumber;

    /**
     * 销售订单号
     */
    @Schema(description = "销售订单号")
    private String saleOrderNumber;

    @Schema(description = "生产订单号")
    private String productOrderNumber;

    /**
     * 客户
     */
    @Schema(description = "客户")
    private String customer;

    /**
     * 客户联系方式
     */
    @Schema(description = "客户联系方式")
    private String customerContact;

    /**
     * 销售订单数量
     */
    @Schema(description = "销售订单数量")
    private Double salesQuantity;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private Integer state;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    private Integer approvalStatus;

    /**
     * 审批人
     */
    @Schema(description = "审批人")
    private String approver;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    private String actualApprover;

    /**
     * 审批意见
     */
    @Schema(description = "审批意见")
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    private String updateBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String orderRemark;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private String stateName;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    private String approvalStatusName;

    /**
     * 销售订单
     */
    @Schema(description = "销售订单")
    private SaleOrderEntity saleOrder;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createByName;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    private String updateByName;

    /**
     * 审批人
     */
    @Schema(description = "审批人")
    private String approverName;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    private String actualApproverName;

    /**
     * 委外订单关联物料
     */
    @Schema(description = "委外订单关联物料,单个对象,可用于列表按物料展示")
    private SubcontractOrderDetailEntity detailEntity;

}
