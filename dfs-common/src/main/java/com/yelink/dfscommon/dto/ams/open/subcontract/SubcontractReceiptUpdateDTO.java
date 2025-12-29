package com.yelink.dfscommon.dto.ams.open.subcontract;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class SubcontractReceiptUpdateDTO {

    /**
     * 主键
     */
    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "主键不能为空")
    private Integer id;

    /**
     * 收货单号
     */
    @Schema(description = "收货单号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "收货单号不能为空")
    private String receiptNumber;

    /**
     * 委外订单号（多个用/分割）
     */
    @Schema(description = "委外订单号（多个用/分割）")
    @NotBlank(message = "委外订单号不能为空")
    private String subcontractOrder;

    /**
     * 优先级
     */
    @Schema(description = "优先级")
    private String priority;

    /**
     * 供应商
     */
    @Schema(description = "供应商")
    private String supplier;

    /**
     * 供应商联系方式
     */
    @Schema(description = "供应商联系方式")
    private String supplierContact;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * 收货时间
     */
    @Schema(description = "收货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date receiptTime;

    /**
     * 收货数量
     */
    @Schema(description = "收货数量")
    private Double receiptQuantity;

    /**
     * 入库数量
     */
    @Schema(description = "入库数量")
    private Double inputQuantity;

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
     * 委外收货单明细
     */
    @Schema(description = "委外收货单明细")
    private List<SubcontractReceiptDetailDTO> subcontractReceiptDetailEntities;

}
