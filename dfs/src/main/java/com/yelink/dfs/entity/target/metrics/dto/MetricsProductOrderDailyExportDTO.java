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
 * @Date 2023/8/15 16:45
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MetricsProductOrderDailyExportDTO {
    // 记录日期	生产订单号	成品计划数	成品不合格数	成品产出数	成品合格率	计划数	不合格数	产出数	合格率

    @ExcelProperty("记录日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;
    /**
     * 订单号
     */
    @ExcelProperty("生产订单号")
    private String productOrderNumber;
    /**
     * 成品计划数量: 订单对应工单的
     */
    @ExcelProperty("成品计划数")
    private Double endPlanQuantity;
    /**
     * 成品不良数量
     */
    @ExcelProperty("成品不合格数")
    private Double endUnqualifiedQuantity;
    /**
     * 成品产出数量: 订单对应工单的
     */
    @ExcelProperty("成品产出数")
    private Double endProduceQuantity;
    /**
     * 成品合格率: 成品产出数/（成品产出数+成品不良数）*100%
     */
    @ExcelProperty(value = "成品合格率", converter = DoubleToPercentConverter.class)
    private Double endQualifiedRate;
    /**
     * 计划数量: 订单对应工单的
     */
    @ExcelProperty("计划数")
    private Double planQuantity;
    /**
     * 不良数量: 订单对应工单的
     */
    @ExcelProperty("不合格数")
    private Double unqualifiedQuantity;
    /**
     * 产出数量: 订单对应工单的
     */
    @ExcelProperty("产出数")
    private Double produceQuantity;
    /**
     * 合格率: 订单产出数/（订单产出数+订单不良数）*100%
     */
    @ExcelProperty(value = "合格率", converter = DoubleToPercentConverter.class)
    private Double qualifiedRate;

    /**
     * 不良品记录数量: 流水码去重
     */
    @ExcelProperty("不良品记录数量")
    private Double unqualifiedRecordQuantity;
    /**
     * 不良项记录数量: 流水码不去重
     */
    @ExcelProperty("不良项记录数量")
    private Double unqualifiedRecordItemQuantity;
    /**
     * 成品不良品记录数量: 流水码去重
     */
    @ExcelProperty("成品不良品记录数量")
    private Double endUnqualifiedRecordQuantity;
    /**
     * 成品不良项记录数量: 流水码不去重
     */
    @ExcelProperty("成品不良项记录数量")
    private Double endUnqualifiedRecordItemQuantity;

}
