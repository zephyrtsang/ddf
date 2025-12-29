package com.yelink.dfs.entity.target.record.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 销售指标插入值 / 查询参数
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RecordSaleTargetDTO {

    /**
     * 指标值
     */
    private Double targetValue;

    /**
     * 指标方法
     */
    private String targetMethod;

    /**
     * 时间区间, 如 '2023-01'.
     */
    private String timeRange;
    /**
     * 时间单位： 用于表的拼接，如month, year
     */
    private String timeUnit;

    /**
     * 当前时间
     */
    private Date now;
}
