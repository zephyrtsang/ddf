package com.yelink.dfscommon.dto.ams.open.purchase;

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
 * @author zhuangweiqin
 * @Date 2021-08-06 16:11
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseReceiptUpdateDTO {

    /**
     * 主键
     */
    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "主键不能为空")
    private Integer receiptId;

    /**
     * 发货单号
     */
    @Schema(description = "发货单号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "发货单号不能为空")
    private String receiptCode;

    /**
     * 采购单号
     */
    @Schema(description = "采购单号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "采购单号不能为空")
    private String purchaseCode;

    /**
     * 发货单名称
     */
    @Schema(description = "发货单名称")
    private String receiptName;

    /**
     * 收货类型，purchase：采购订单，other：其他批量收货
     */
    @Schema(description = "收货类型，purchase：采购订单，other：其他批量收货")
    private String receiptType;

    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称")
    private String supplierName;

    /**
     * 供应商编码
     */
    @Schema(description = "供应商编码")
    private String supplierCode;

    /**
     * 供应商联系方式
     */
    @Schema(description = "供应商联系方式")
    private String supplierPhone;

    /**
     * 收货时间
     */
    @Schema(description = "收货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date receiptTime;

    /**
     * 收货单状态
     */
    @Schema(description = "收货单状态")
    private Integer state;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 物料列表
     */
    @Schema(description = "物料列表")
    private List<PurchaseReceiptMaterialDTO> materials;

    /**
     * 审核人
     */
    @Schema(description = "审核人", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "审核人不能为空")
    private String approver;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    private String actualApprover;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    private Integer approvalStatus;

    /**
     * 审批建议
     */
    @Schema(description = "审批建议")
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

}