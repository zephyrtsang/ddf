package com.yelink.dfs.entity.device.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * 单品的设备加工参数
 * @author idea
 */
@Data
@ToString
public class DeviceProgressParamDetailExcelVO {

    @ExcelProperty(value = "参数编码")
    private String targetName;
    @ExcelProperty(value = "参数名称")
    private String targetCname;

    @ExcelProperty(value = "参数值")
    private String value;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "上报时间")
    private Date recordTime;
}
