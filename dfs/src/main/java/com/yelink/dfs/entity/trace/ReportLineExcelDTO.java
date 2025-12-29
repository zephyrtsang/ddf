package com.yelink.dfs.entity.trace;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author
 * @Date 2021/11/3 21:51
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ReportLineExcelDTO {

    /**
     * 批次
     */
    @ExcelProperty(value = "批次")
    private String batch;

    /**
     * 班次
     */
    @ExcelProperty(value = "班次")
    private String shiftType;

    /**
     * 完成数量
     */
    @ExcelProperty(value = "完成数量")
    private Double finishCount;

    /**
     * 不合格数量
     */
    @ExcelProperty(value = "不良数量")
    private Double unqualified;

    /**
     * 有效工时
     */
    @ExcelProperty(value = "有效工时")
    private Double effectiveHours;

    /**
     * 报工时间
     */
    @ExcelProperty(value = "上报时间")
    private Date reportTime;


    /**
     * 上报人姓名
     */
    @ExcelProperty(value = "上报人")
    private String userNickname;

}
