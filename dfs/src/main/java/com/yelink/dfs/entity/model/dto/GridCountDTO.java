package com.yelink.dfs.entity.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.LinkedHashMap;

/**
 * @Description: 车间产量数据汇总
 * @Author: Chensn
 * @Date: 2021/9/11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GridCountDTO {
    /**
     * 当天总数
     */
    private Double daySumCount;

    /**
     * 当月累计数
     */
    private Double monthSumCount;

    /**
     * 当月平均数
     */
    private Double monthAvgCount;

    /**
     * 近七天每日产量汇总Map
     */
    private LinkedHashMap<String,Double> dayMap;
}
