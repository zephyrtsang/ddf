package com.yelink.dfs.entity.energy.manage.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * @author idea
 */
@Data
@ToString
public class ConsumptionExportVO {

    @ExcelProperty(value = "设备名称")
    private String deviceName;
    @ExcelProperty(value = "设备编码")
    private String deviceCode;

    @ExcelProperty(value = "车间名称")
    private String gridName;

    @ExcelProperty(value = "日期")
    private String recordDateStr;

    @ExcelProperty(value = "起始时间")
    private Date startTime;

    @ExcelProperty(value = "截止时间")
    private Date endTime;
}
