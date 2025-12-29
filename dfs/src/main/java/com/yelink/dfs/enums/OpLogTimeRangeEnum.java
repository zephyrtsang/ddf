package com.yelink.dfs.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 操作日志时间范围枚举
 * 
 * @author yelink
 * @version 2.0.0
 */
@Getter
@AllArgsConstructor
public enum OpLogTimeRangeEnum {

    /**
     * 今天
     */
    TODAY("today", "今天"),

    /**
     * 昨天
     */
    YESTERDAY("yesterday", "昨天"),

    /**
     * 本周
     */
    THIS_WEEK("thisWeek", "本周"),

    /**
     * 上周
     */
    LAST_WEEK("lastWeek", "上周"),

    /**
     * 本月
     */
    THIS_MONTH("thisMonth", "本月"),

    /**
     * 上月
     */
    LAST_MONTH("lastMonth", "上月"),

    /**
     * 近三月
     */
    LAST_THREE_MONTHS("lastThreeMonths", "近三月"),

    /**
     * 近6月
     */
    LAST_SIX_MONTHS("lastSixMonths", "近6月"),

    /**
     * 半年以上
     */
    MORE_THAN_HALF_YEAR("moreThanHalfYear", "半年以上");

    /**
     * 枚举代码
     */
    private final String code;

    /**
     * 枚举名称
     */
    private final String name;
}

