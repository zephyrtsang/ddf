package com.yelink.dfs.entity.screen.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 设备能耗
 *
 * @author sunwu
 * @Date 2022/6/9 18:39
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DeviceEnergyConsumptionVO implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer deviceId;
    private String deviceCode;
    private String deviceName;

    /**
     * 上一日
     */
    private Double lastValue;
    /**
     * 今日
     */
    private Double todayValue;

    /**
     * 时段累加
     */
    private Double sumValue;

    /**
     * 目标
     */
    private Double standardValue;

}
