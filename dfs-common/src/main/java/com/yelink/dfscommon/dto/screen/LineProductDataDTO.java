package com.yelink.dfscommon.dto.screen;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author 
 * @Date 2021-08-25 22:04
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class LineProductDataDTO implements Serializable {
    private static final long serialVersionUID = 1L;


    /**
     * 产线id
     */
    private Integer lineId;

    /**
     * 产线名称
     */
    private String lineName;

    /**
     * 产线名称
     */
    private Double oee;

    /**
     * 总完成数
     */
    private Double totalFinishCount;

    /**
     * 完成数
     */
    private Double todayFinishCount;

    /**
     * 完成单数
     */
    private Long todayFinishOrderCount;

    /**
     * 总计划数
     */
    private Double totalPlanCount;

    /**
     * 待生产单数
     */
    //private Long planOrderCount;

    /**
     * 待排产数
     */
    private Double toBePlanCount;

    /**
     * 待排产单数
     */
    private Long toBePlanOrderCount;

    /**
     * 总时长
     */
    private Double totalDuration;

    /**
     * 已生产时长
     */
    private Double workDuration;
    
    /**
     * 已生产时长占比
     */
    private Double workDurationRate;

    /**
     * 预计剩余时长
     */
    private Double remainingDuration;
    
    /**
     * 预计剩余时长占比
     */
    private Double remainingDurationRate;

    /**
     * 待生产时长
     */
    private Double planDuration;
    
    /**
     * 待生产时长占比
     */
    private Double planDurationRate;

    /**
     * 空闲时长
     */
    private Double freeDuration;
    
    /**
     * 空闲时长占比
     */
    private Double freeDurationRate;

    /**
     * 是否延迟
     */
    private Boolean isDelay;

    /**
     * 产线状态
     */
    private Integer state;


}


