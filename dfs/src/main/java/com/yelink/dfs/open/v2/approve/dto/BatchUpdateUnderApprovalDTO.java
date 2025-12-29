package com.yelink.dfs.open.v2.approve.dto;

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

/**
 * @author sunwu
 * @Date 2022/11/1 15:12
 */
@Builder
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BatchUpdateUnderApprovalDTO {

    /**
     * 配置的全路径编码
     */
    @Schema(description = "配置的全路径编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "配置的全路径编码不能为空")
    private String fullPathCode;

    @Schema(description = "单据编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "单据编码不能为空")
    private String orderNumber;

    /**
     * 审批状态，2:审批通过，3:审批驳回
     */
    @Schema(description = "审批状态，2:审批通过，3:审批驳回", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "审批状态不能为空")
    private Integer approvalStatus;

    /**
     * 审批人账号
     */
    @Schema(description = "审批人账号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "审批人账号不能为空")
    private String approverId;

    /**
     * 审批人名称
     */
    @Schema(description = "审批人名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "审批人名称不能为空")
    private String approver;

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

}
