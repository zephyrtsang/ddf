package com.yelink.dfs.entity.target.metrics.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.utils.converter.DoubleToPercentConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2023/8/15 16:43
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MetricsProcedureHourlyExportDTO {
    /**
     * 工序名称
     */
    @ExcelProperty("工序名称")
    private String procedureName;
    /**
     * 记录时间，每整点
     */
    @ExcelProperty("记录时间(小时)")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date recordTime;

    /**
     * 投入数
     */
    @ExcelProperty("投入数")
    private Double inputQuantity;

    /**
     * 产出数
     */
    @ExcelProperty("产出数")
    private Double produceQuantity;
    /**
     * 不良数
     */
    @ExcelProperty("不良数")
    private Double unqualifiedQuantity;
    /**
     * 合格率
     */
    @ExcelProperty(value = "合格率", converter = DoubleToPercentConverter.class)
    private Double qualifiedRate;

}
