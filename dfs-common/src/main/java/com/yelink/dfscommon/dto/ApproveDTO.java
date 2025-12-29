package com.yelink.dfscommon.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Date 2021/11/2 14:14
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ApproveDTO {
    /**
     * 审批状态
     */
    @Schema(description = "审批状态", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "审批状态不能为空")
    private Integer approvalStatus;

    /**
     * 审批意见
     */
    @Schema(description = "审批意见")
    private String approvalSuggestion;

    /**
     * 审批人
     */
    @Schema(description = "审批人")
    private String actualApprover;

    /**
     * 要审批记录的id
     */
    @Schema(description = "要审批记录的id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "要审批记录的id不能为空")
    private Integer id;

}