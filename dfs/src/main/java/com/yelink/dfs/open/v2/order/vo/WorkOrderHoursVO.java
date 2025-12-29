package com.yelink.dfs.open.v2.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 工单相关工时信息
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class WorkOrderHoursVO {

    @Schema(description = "有效工时")
    private Double effectiveHours;

    @Schema(description = "有效工时(报工数量/标准产能)")
    private Double effectiveWorkingHour;

    @Schema(description = "计划工时")
    private Double plannedWorkingHours;

    @Schema(description = "实际工时")
    private Double actualWorkingHours;

    @Schema(description = "单件理论工时")
    private Double theoryHour;

    @Schema(description = "产出理论工时")
    private Double produceTheoryHour;

    @Schema(description = "计划理论工时")
    private Double planTheoryHour;
}
