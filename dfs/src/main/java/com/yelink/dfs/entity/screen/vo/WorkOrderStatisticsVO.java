package com.yelink.dfs.entity.screen.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author sunwu
 * @Date 2022/9/23 15:21
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class WorkOrderStatisticsVO {
    private Double monthPlan;

    private Double monthComplete;

    private Double monthCompletionRate;

    private Double monthPassRate;

    private Double todayPlan;

    private Double todayComplete;

    private Double todayCompletionRate;

    private Double todayPassRate;
}
