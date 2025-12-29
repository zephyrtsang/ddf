package com.yelink.dfscommon.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2022/7/13 11:19
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceTimePeriodEnergyConsumptionDTO {

    private Integer id;
    /**
     * 设备id
     */
    private Integer deviceId;
    /**
     * 设备编号
     */
    private String deviceCode;
    /**
     * 传感器eui
     */
    private String eui;
    /**
     * 能耗,kwh
     */
    private Double consumption;
    /**
     * 时段名称类型，尖0、峰1、平2、谷3
     */
    private Integer nameType;
    /**
     * 日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;
}
