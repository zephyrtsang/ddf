package com.yelink.dfs.entity.device.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * 数采数据导入导出DTO
 */
@Data
@ToString
public class IndicatorDataDTO {
    @ExcelProperty(value = "设备编码")
    private String deviceCode;
    @ExcelProperty(value = "指标名称")
    private String targetDescription;
    @ExcelProperty(value = "指标值")
    private String dataVal;
    @ExcelProperty(value = "上报时间")
    private Date time;
    @ExcelProperty(value = "生产工单号")
    private String workOrderNumber;

    @ExcelIgnore
    private String targetName;

    @ExcelIgnore
    private Integer deviceId;

    /**
     * 校验是否通过
     */
    @ExcelIgnore
    private Boolean verifyPass;
    @ExcelProperty(value = "导入结果")
    private String importResult;
}
