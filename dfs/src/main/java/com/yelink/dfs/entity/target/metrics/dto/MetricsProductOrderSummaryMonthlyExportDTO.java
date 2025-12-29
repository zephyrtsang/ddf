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
public class MetricsProductOrderSummaryMonthlyExportDTO {
    // 月份	本月新增订单数	本月已完成订单数	本月延期完成订单数	本月未完成订单数
    /**
     * 记录月份： yyyy-MM
     */
    @ExcelProperty("月份")
    private String recordMonth;
    /**
     * 本月新增订单数
     */
    @ExcelProperty("本月新增订单数")
    private Integer newCount;
    /**
     * 本月已完成订单数
     */
    @ExcelProperty("本月已完成订单数")
    private Integer finishCount;
    /**
     * 本月延期完成订单数
     */
    @ExcelProperty("本月延期完成订单数")
    private Integer finishDelayCount;
    /**
     * 本月延期未完成订单数
     */
    @ExcelProperty("本月未完成订单数")
    private Integer noFinishDelayCount;

}
