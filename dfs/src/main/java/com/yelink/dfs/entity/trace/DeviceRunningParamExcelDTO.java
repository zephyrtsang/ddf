package com.yelink.dfs.entity.trace;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author
 * @Date 2021/11/3 21:51
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceRunningParamExcelDTO {


    /**
     * 指标中文名
     */
    @ExcelProperty(value = "指标名称")
    private String targetCnname;


    /**
     * 方法中文名
     */
    @ExcelProperty(value = "方法名")
    private String methodCname;


    /**
     * 采集频率
     */
    @ExcelProperty(value = "采集周期")
    private Integer frequency;

    /**
     * 指标采集类型（manual-手动采集   auto-自动采集）
     */
    @ExcelProperty(value = "指标类型")
    private String targetCollectionType;


    /**
     * 告警条件
     */
    @ExcelProperty(value = "告警条件")
    private String alarmCondition;

}
