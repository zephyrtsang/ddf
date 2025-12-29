package com.yelink.dfs.entity.target.record.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author yejairun
 * @date 2021/9/13 19:40
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class LineOeeDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer lineId;
    private String lineName;
    private Double count;
    private Double unqualified;
    private Double convertCount;
    private Double oee;
    private Double capacity;
    private Double ratedCapacity;
    private Double planQuantity;
    private Double convertPlanQuantity;
    /**
     * 产线开工时间（小时）
     */
    private Double productLineWorkTime;
    private Date time;
}
