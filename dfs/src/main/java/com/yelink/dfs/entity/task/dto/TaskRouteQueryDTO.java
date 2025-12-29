package com.yelink.dfs.entity.task.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 任务路由查询DTO
 * @author dfs-system
 * @date 2025-01-08
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TaskRouteQueryDTO {

    /**
     * 单据类型(如：workOrder-工单, workOrderMaterialList-工单用料清单)
     */
    @Schema(description = "单据类型", required = true)
    @NotBlank(message = "单据类型不能为空")
    private String orderCategory;

    /**
     * 单据编号
     */
    @Schema(description = "单据编号")
    private String orderNumber;

    /**
     * 单据ID
     */
    @Schema(description = "单据ID")
    private String orderId;

    /**
     * 是否只返回默认路由
     */
    @Schema(description = "是否只返回默认路由")
    private Boolean onlyDefault;

}
