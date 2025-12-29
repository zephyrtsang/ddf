package com.yelink.dfs.entity.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description: 总产量数据汇总
 * @Author: Chensn
 * @Date: 2021/9/11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AllCountDTO {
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

}
