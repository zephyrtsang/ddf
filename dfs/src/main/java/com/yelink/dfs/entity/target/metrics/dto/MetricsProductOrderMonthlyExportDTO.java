package com.yelink.dfs.entity.target.metrics.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author sunwu
 * @Date 2023/8/15 16:45
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MetricsProductOrderMonthlyExportDTO {
    // 月份	生产订单号	成品计划数	成品产出数
    /**
     * 记录月份： yyyy-MM
     */
    @ExcelProperty("月份")
    private String recordMonth;
    /**
     * 生产订单号
     */
    @ExcelProperty("生产订单号")
    private String productOrderNumber;
    /**
     * 成品计划数量
     */
    @ExcelProperty("成品计划数量")
    private Double endPlanQuantity;
    /**
     * 成品产出数量
     */
    @ExcelProperty("成品产出数量")
    private Double endProduceQuantity;

}
