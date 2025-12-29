package com.yelink.dfs.entity.screen.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;


/**
 * @author yijx
 * @description: 产线设备故障dto
 * @time 2021/9/25
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class LineDeviceFaultDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 设备名称
     */
    private String deviceCode;
    
    /**
     * 设备编号
     */
    private String deviceName;

    /**
     * 故障次数
     */
    private Integer faultCount;
    
    /**
     * 故障次数环比
     */
    private Double faultCountChain;
    
    /**
     * 故障率占比
     */
    private Double faultRatio;
    
    /**
     * 故障率环比
     */
    private Double faultRatioChain;
    
    /**
     * 故障次数
     */
    private Double repairDuration;
}


