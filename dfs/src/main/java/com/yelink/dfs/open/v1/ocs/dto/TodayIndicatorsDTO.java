package com.yelink.dfs.open.v1.ocs.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 * OCS今日组件：出勤率、计划达成率、直通率通用返回实体
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TodayIndicatorsDTO {


    /**
     * 分子
     */
    private Double numerator;

    /**
     * 分母
     */
    private Double denominator;

    /**
     * 百分比
     */
    private Double percentage;


    /**
     * 不良数量
     */
    private Double unqualifiedQuantity;



}
