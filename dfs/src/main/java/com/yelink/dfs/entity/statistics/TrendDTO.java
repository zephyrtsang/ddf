package com.yelink.dfs.entity.statistics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @description: 告警趋势图
 * @author: zengfu
 * @create: 2020-06-17 11:29
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrendDTO {

    /**
     * 及时交付率
     */
    private List finishRate;
    /**
     * 合格率
     */
    private List qualifiedRate;
    /**
     * 平均加工时长
     */
    private List averageProcessDuration;
    /**
     * 成品产量
     */
    private List lineCount;

}

