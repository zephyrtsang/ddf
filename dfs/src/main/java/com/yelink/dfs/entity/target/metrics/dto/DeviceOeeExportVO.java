package com.yelink.dfs.entity.target.metrics.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * @author shiqidi
 */
@Data
@ToString
public class DeviceOeeExportVO {


    /**
     * 设备名称
     */
    @ExcelProperty("设备名称")
    private String deviceName;

    /**
     * 生产日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @ExcelProperty("生产日期")
    private Date recordDate;

    /**
     * 设备OEE(%)
     */
    @ExcelProperty("设备OEE(%)")
    private Double oeeRate;

    /**
     * 时间开动率(%)
     */
    @ExcelProperty("时间开动率(%)")
    private Double timeEfficiencyRate;

    /**
     * 性能开动率(%)
     */
    @ExcelProperty("性能开动率(%)")
    private Double performanceRate;

    /**
     * 合格品率%
     */
    @ExcelProperty("合格品率(%)")
    private Double yieldRate;


    /**
     * 理论生产速度
     */
    @ExcelProperty("理论生产速度")
    private Double theoreticalSpeed;


    /**
     * 开动时长(小时)
     */
    @ExcelProperty("开动时长(小时)")
    private Double runTime;

    /**
     * 负荷时长(小时)
     */
    @ExcelProperty("负荷时长(小时)")
    private Double loadTime;


    /**
     * 当日生产总量
     */
    @ExcelProperty("当日生产总量")
    private Double totalAmount;

    /**
     * 当日不合格量
     */
    @ExcelProperty("当日不合格量")
    private Double unqualified;




}
