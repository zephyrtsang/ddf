package com.yelink.dfs.entity.valuation.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @author idea
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValuationReportWorkCenterVO {


    /**
     * 工作中心名称
     */
    @ExcelIgnore
    private Integer workCenterId;
    @ExcelIgnore
    private String workCenterName;

    /**
     * 人员计数
     */
    @ExcelProperty("人员数")
    private Integer manCount;
    /**
     * 算出的数量
     */
    @ExcelProperty("生产件数")
    private BigDecimal calCount;

    /**
     * 算出的时长: h
     */
    @ExcelProperty("生产时长")
    private BigDecimal calDurationH;

    /**
     * 审核的数量
     */
    @ExcelProperty("审核件数")
    private BigDecimal auditCount;

    /**
     * 审核的时长: h
     */
    @ExcelProperty("审核时长")
    private BigDecimal auditDurationH;

    /**
     * 工资： 审核后计算出来的
     */
    @ExcelProperty("工资总计")
    private BigDecimal valuation;

    /**
     * 统计月份
     */
    @ExcelProperty("时间")
    private String month;


}
