package com.yelink.dfs.entity.trace;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author
 * @Date 2021/11/3 21:51
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceRunningRecordExcelDTO {

    /**
     * 设备名称
     */
    @ExcelProperty(value = "设备")
    private String deviceName;

    /**
     * 状态
     */
    @ExcelProperty(value = "状态")
    private String stateName;

    /**
     * 日期
     */
    @ExcelProperty(value = "记录时间")
    private Date recordDate;

    /**
     * 开始时间
     */
    @ExcelProperty(value = "开始时间")
    private String startTime;

    /**
     * 结束时间
     */
    @ExcelProperty(value = "结束时间")
    private String endTime;

    /**
     * 持续时长
     */
    @ExcelProperty(value = "持续时长")
    private Double duration;


}
