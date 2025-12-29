package com.yelink.dfscommon.dto.screen;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author Chensn
 * @Date 2021-08-25 22:04
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class LineModelTodayDataDTO implements Serializable {
    private static final long serialVersionUID = 1L;


    /**
     * 完成数
     */
    private Double finishCount;

    /**
     * 完成单数
     */
    private Long finishOrderCount;

    /**
     * 待生产数
     */
    private Double planCount;

    /**
     * 待生产单数
     */
    private Long planOrderCount;

    /**
     * 待排产数
     */
    private Double toBePlanCount;

    /**
     * 待排产单数
     */
    private Long toBePlanOrderCount;

    /**
     * 空闲时长
     */
    private Double totalDuration;

    /**
     * 总时长
     */
    private Double freeDuration;


}


