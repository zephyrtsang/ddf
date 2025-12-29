package com.yelink.dfs.entity.device.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 设备履历出参
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceResumeExcelVO {


    @ExcelProperty(value = "设备编码")
    private String deviceCode;

    @ExcelProperty(value = "设备名称")
    private String deviceName;


    @ExcelProperty(value = "设备状态")
    private String deviceStateName;

    /**
     * 工单号
     */
    @ExcelProperty(value = "工单号")
    private String workOrderNumber;

    /**
     * 工单状态
     */
    @ExcelProperty(value = "工单状态")
    private String workOrderStateName;

    /**
     * 物料
     */
    @ExcelProperty(value = "物料编码")
    private String materialCode;
    @ExcelProperty(value = "物料名称")
    private String materialName;

    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "开始时间")
    private Date startTime;

    /**
     * 结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "结束时间")
    private Date endTime;

    /**
     * 持续时长(小时)
     */
    @ExcelProperty(value = "持续时长(小时)")
    private BigDecimal durationH;

    /**
     * 原因
     */
    @ExcelProperty(value = "原因")
    private String reason;


}
