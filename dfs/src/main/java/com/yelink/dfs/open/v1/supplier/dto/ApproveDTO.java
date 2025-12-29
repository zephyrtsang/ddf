package com.yelink.dfs.open.v1.supplier.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/9/23
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ApproveDTO {

    /**
     * 供应商档案ID
     */
    @Schema(description = "供应商档案ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer id;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer approvalStatus;

    /**
     * 审批建议
     */
    @Schema(description = "审批建议")
    private String approvalSuggestion;

    /**
     * 审批人
     */
    @Schema(description = "审批人")
    private String approver;


}
