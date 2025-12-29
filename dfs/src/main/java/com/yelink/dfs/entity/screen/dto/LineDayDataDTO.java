package com.yelink.dfs.entity.screen.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author huangxiaocheng
 * @description: 产线当天数据dto
 * @time 2021/7/20 10:05
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class LineDayDataDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 当日达成率
     */
    private String lineName;

    /**
     * 当日达成率
     */
    private Double completionRate;

    /**
     * 已完成数
     */
    private Integer completed;

    /**
     * 计划数
     */
    private Integer planned;

    /**
     * 产线oee
     */
    private Double oee;

    /**
     * 产线良率
     */
    private Double yield;

    /**
     * 产线良率
     */
    private Double unqualified;

    /**
     * 产线良率
     */
    private Double stopTime;

    /**
     * 产线良率
     */
    private Integer stopCount;


}
