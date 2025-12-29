package com.yelink.dfs.entity.target.metrics.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2023/8/15 11:13
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MetricsProductOrderProcedureExportDTO {
    //生产订单号	销售订单号	产线编码	产线名称	工序编码	工序名称	物料编码	物料名称	计划数量	产出数量	不良数量	直通数量	统计时间

    @ExcelProperty("生产订单号")
    private String productOrderNumber;

    @ExcelProperty("销售订单号")
    private String saleOrderNumber;

    @ExcelIgnore
    private Integer lineId;
    @ExcelProperty("产线编码")
    private String lineCode;
    @ExcelProperty("产线名称")
    private String lineName;

    /**
     * 工序id
     */
    @ExcelIgnore
    private Integer procedureId;
    @ExcelProperty("工序编码")
    private String procedureCode;
    @ExcelProperty("工序名称")
    private String procedureName;

    /**
     * 物料编码
     */
    @ExcelProperty("物料编码")
    private String materialCode;
    @ExcelProperty("物料名称")
    private String materialName;

    @ExcelProperty("计划数量")
    private Double planQuantity;

    @ExcelProperty("产出数量")
    private Double produceQuantity;

    @ExcelProperty("不良数量")
    private Double unqualifiedQuantity;

    @ExcelProperty("直通数量")
    private Double directAccessQuantity;

    @ExcelProperty("统计时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

}
