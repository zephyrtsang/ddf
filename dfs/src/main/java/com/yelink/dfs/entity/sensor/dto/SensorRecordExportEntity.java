package com.yelink.dfs.entity.sensor.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:16
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SensorRecordExportEntity{

    private static final long serialVersionUID = 1L;


    /**
     * 生产信息
     */
    @ExcelProperty(value = "生产信息")
    private String information;

    /**
     * 设备名
     */
    @ExcelProperty(value = "设备编号")
    private String deviceCodes;

    /**
     * 设备名
     */
    @ExcelProperty(value = "设备名称")
    private String deviceNames;

    /**
     * 传感器eui
     */
    @ExcelProperty(value = "采集设备编号")
    private String eui;

    /**
     * 传感器eui名字
     */
    @ExcelProperty(value = "采集设备名称")
    private String euiName;

    /**
     * 接收时间
     */
    @ExcelProperty(value = "时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;


    /**
     * 数据 json格式
     */
    @ExcelProperty(value = "设备数据")
    private String sensorValue;

}
