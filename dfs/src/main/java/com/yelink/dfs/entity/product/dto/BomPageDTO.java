package com.yelink.dfs.entity.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * BOM页面统计DTO
 * @author xuxinyu
 * @date 2025/10/13
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BomPageDTO {

    @Schema(description = "BOM总数")
    private Double totalCount;

    @Schema(description = "启用状态BOM数量")
    private Double enabledCount;

    @Schema(description = "停用状态BOM数量")
    private Double disabledCount;

    @Schema(description = "模板BOM数量")
    private Double templateCount;

    @Schema(description = "已审批BOM数量")
    private Double approvedCount;

    @Schema(description = "待审批BOM数量")
    private Double pendingApprovalCount;
}