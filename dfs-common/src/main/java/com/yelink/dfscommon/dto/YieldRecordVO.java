package com.yelink.dfscommon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author xiong
 * @Date 2021/10/19 17:10
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class YieldRecordVO implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 日期
     */
    private String time;
    /**
     * 投入数
     */
    private Double input;
    /**
     * 产量
     */
    private Double yield;
    /**
     * 实际合格数（产量-（当前产线下所有质检工位上报的不良品数量））
     */
    private Double qualified;
    /**
     * 当前产线下所有质检工位上报的不良品数量
     */
    private Double numOfBad;
    /**
     * 直通率
     */
    private Double directRate;
    /**
     * oee
     */
    private Double avgOee;


}
