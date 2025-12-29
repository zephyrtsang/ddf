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
public class LineOutputDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 产线名
     */
    private String lineName;

    /**
     * 完成数
     */
    private Double completed;

    /**
     * 小时完成数
     */
    private Integer completedPerHour;

    /**
     * 小时完成数环比
     */
    private Double hourChain;

    /**
     * 产线良率
     */
    private Double yield;

    /**
     * 产线良率环比
     */
    private Double yieldChain;


    /**
     * 产线oee
     */
    private Double oee;

    /**
     * 产线oee环比
     */
    private Double oeeChain;



}
