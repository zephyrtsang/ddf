package com.yelink.dfs.entity.screen.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author sunwu
 * @Date 2022/10/28 14:36
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleCompletionRateVO {
    /**
     * 计划数
     */
    private Double allPlanQuantity;
    /**
     * 完成数
     */
    private Integer allCompleted;
    /**
     * 计划完成率
     */
    private Double allCompletionRate;
    /**
     * 累计不良率数
     */
    private Integer allUnqualified;
    /**
     * 累计不良率
     */
    private Double allUnqualifiedRate;
    /**
     * 今日计划数
     */
    private Double todayPlanQuantity;
    /**
     * 今日完成数
     */
    private Integer todayCompleted;
    /**
     * 今日完成率
     */
    private Double todayCompletionRate;
    /**
     * 今日不良数
     */
    private Integer todayUnqualified;
    /**
     * 今日不良率
     */
    private Double todayUnqualifiedRate;
    /**
     * 订单入库数
     */
    private Integer allStockAmount;
    /**
     * 今日入库数
     */
    private Integer todayStockAmount;

}
