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
public class MetricsSaleOrderMaterialDailyExportDTO {
    // 记录日期	销售订单号	销售订单物料行id	物料编码	物料名称	计划数量	产出数量	不合格数	合格率

    @ExcelProperty("记录日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;
    /**
     * 订单号
     */
    @ExcelProperty("销售订单号")
    private String saleOrderNumber;
    /**
     * 销售订单物料行
     */
    @ExcelProperty("销售订单物料行id")
    private Integer saleOrderMaterialId;
    /**
     * 物料编码
     */
    @ExcelProperty("物料编码")
    private String materialCode;
    /**
     * 物料名称
     */
    @ExcelProperty("物料名称")
    private String materialName;
    /**
     * 计划数量
     */
    @ExcelProperty("计划数量")
    private Double planQuantity;
    /**
     * 产出数量
     */
    @ExcelProperty("产出数量")
    private Double produceQuantity;
    /**
     * 不良数量
     */
    @ExcelProperty("不合格数量")
    private Double unqualifiedQuantity;
    /**
     * 合格率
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
}
