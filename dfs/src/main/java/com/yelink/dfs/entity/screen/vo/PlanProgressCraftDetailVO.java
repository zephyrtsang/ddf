package com.yelink.dfs.entity.screen.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 生产计划与进度 生产订单-工序详情
 *
 * @author sunwu
 * @Date 2022/6/28 8:43
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PlanProgressCraftDetailVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 工序名称
     */
    private String procedureName;

    /**
     * 工序工单完成数量
     */
    private Double finishCountSum;

    /**
     * 工序工单计划数量
     */
    private Double planQuantitySum;

    /**
     * 工序工单实际工时
     */
    private Double actualWorkingHour;

    /**
     * 不合格量
     */
    private Double unqualified;


    /**
     * 流转数
     */
    private Double inStockCount;

    /**
     * 流转时长
     */
    private Double circulationDuration;

    /**
     * 工序进度
     */
    private Double procedureProcess;


    /**
     * 工艺工序换算系数
     */
    private Double conversionFactor;

    // ----新增

    /**
     * 工序流转状态
     */
    private Integer flowStatus;

    /**
     * 工序生产状态
     */
    private String productStatus;

    /**
     * 工序完成数量
     */
    private Double sumFinishCount;


    /**
     * 工序中的工单的生产时长(求和)
     */
    private Double productionTotalTime;

    /**
     * 工序中的工单的计划工时(求和)
     */
    private Double productionPlanTotalTime;

    /**
     * 工序中的工单的流转时长(求和)
     */
    private Double sumCirculationDuration;

    /**
     * (标准流转时长+阈值)(求和)
     */
    private Double flowTimeoutThresholdConfiguration;


}
