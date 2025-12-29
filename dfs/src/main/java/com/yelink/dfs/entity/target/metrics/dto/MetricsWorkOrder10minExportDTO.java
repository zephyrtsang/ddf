package com.yelink.dfs.entity.target.metrics.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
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
public class MetricsWorkOrder10minExportDTO {
    /**
     * 工单
     */
    @ExcelProperty("工单编号")
    private String workOrderNumber;
    /**
     * 产出数量
     */
    @ExcelProperty("产出数量")
    private Double produceQuantity;
    /**
     * 不良数量
     */
    @ExcelProperty("不良数量")
    private Double unqualifiedQuantity;
    /**
     * 投入数量
     */
    @ExcelProperty("投入数量")
    private Double inputQuantity;
    /**
     * 不良记录数量
     */
    @ExcelProperty("不良记录数量")
    private Double unqualifiedRecordQuantity;

    /**
     * 不良项记录数量: 流水码不去重
     */
    @ExcelProperty("不良项记录数量")
    private Double unqualifiedRecordItemQuantity;

    /**
     * 直通数
     */
    @ExcelProperty("直通数")
    private Double directAccessQuantity;

    /**
     * 记录时间(取整10分)
     */
    @ExcelProperty("记录时间(取整10分)")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date recordTime;
}
