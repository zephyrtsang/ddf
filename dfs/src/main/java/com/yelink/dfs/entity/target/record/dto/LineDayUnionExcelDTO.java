package com.yelink.dfs.entity.target.record.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2021-03-26 10:56
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class LineDayUnionExcelDTO {

    private static final long serialVersionUID = 1L;


    /**
     * 日期
     */
    @ExcelProperty(value = "日期", order = 1)
    private Date time;

    /**
     * 产线名称
     */
    @ExcelProperty(value = "产线名称", order = 2)
    private String lineName;

    /**
     * 数量
     */
    @ExcelProperty(value = "产线产量", order = 3)
    private Integer count;

    /**
     * 换算数量
     */
    @ExcelProperty(value = "换算产量", order = 4)
    private Double convertCount;


    /**
     * 良品率
     */
    @ExcelProperty(value = "产线良品率", order = 5)
    private Double yield;

    /**
     * OEE
     */
    @ExcelProperty(value = "产线OEE", order = 6)
    private Double oee;

    /**
     * 交付率
     */
    @ExcelProperty(value = "工单达成率", order = 7)
    private Double finishRate;

    /**
     * 产量完成率
     */
    @ExcelProperty(value = "产量完成率", order = 8)
    private Double outputCompletionRate;


    /**
     * oee目标值
     */
    @ExcelProperty(value = "OEE目标", order = 9)
    private Double goalOee;

    /**
     * 良品率目标值
     */
    @ExcelProperty(value = "良品率目标", order = 10)
    private Double goalYield;

    /**
     * 交付率目标值
     */
    @ExcelProperty(value = "达成率目标", order = 11)
    private Double goalFinishRate;

    /**
     * 产量完成率目标值
     */
    @ExcelProperty(value = "完成率目标", order = 12)
    private Double goalOutputCompletionRate;


}
