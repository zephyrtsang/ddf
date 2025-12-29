package com.yelink.dfs.entity.screen.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;


/**
 * @author yijx
 * @description: 产线故障统计分析dto
 * @time 2021/9/25
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class LineFaultDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 产线名称
     */
    private String lineName;

    /**
     * 统计时间
     */
    private String dateStr;

    /**
     * 日均产量
     */
    private Double countPerDay;

    /**
     * 小时产出数
     */
    private Double countPerHour;

    /**
     * 故障次数
     */
    private Integer faultCount;

    /**
     * 故障停机时长
     */
    private Double repairDuration;

    /**
     * 日均产量
     */
    private Double lastCountPerDay;

    /**
     * 小时产出数
     */
    private Double lastCountPerHour;

    /**
     * 故障次数
     */
    private Integer lastFaultCount;

    /**
     * 故障停机时长
     */
    private Double lastRepairDuration;

    /**
     * 故障次数
     */
    private List<LineDeviceFaultDTO> dtos;
}


