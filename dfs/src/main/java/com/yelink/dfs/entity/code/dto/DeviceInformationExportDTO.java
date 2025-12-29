package com.yelink.dfs.entity.code.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2022/8/23 16:16
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DeviceInformationExportDTO {

    /**
     * 工序名称
     */
    @ExcelProperty(value = "关联工序")
    private String produreName;

    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "开始时间")
    private Date startTime;

    /**
     * 产线名称
     */
    @ExcelProperty(value = "产线")
    private String lineName;

    /**
     * 设备编号
     */
    @ExcelProperty(value = "设备编号")
    private String deviceCode;
    
    /**
     * 设施名称
     */
    @ExcelProperty(value = "设备名称")
    private String deviceName;
    
    /**
     * 设备参数名
     */
    @ExcelProperty(value = "设备参数名")
    private String targetName;

    /**
     * 平均值
     */
    @ExcelProperty(value = "平均值")
    private Double averageValue;

    /**
     * 最大值
     */
    @ExcelProperty(value = "最大值")
    private Double maxValue;

    /**
     * 最小值
     */
    @ExcelProperty(value = "最小值")
    private Double minValue;




}
