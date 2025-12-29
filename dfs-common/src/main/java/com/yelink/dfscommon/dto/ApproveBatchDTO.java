package com.yelink.dfscommon.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author yangyang
 * @Date 2021/11/2 14:14
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ApproveBatchDTO {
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
     * 要审批模块的id
     */
    @Schema(description = "要审批模块的id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "要审批模块的id不能为空")
    @Size(min = 1)
    private List<Integer> ids;

}