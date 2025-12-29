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
public class MetricsStaffDailyExportDTO {

    @ExcelProperty("人员姓名")
    private String usernameNick;
    /**
     * 记录日期
     */
    @ExcelProperty("记录日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    /**
     * 投入工时
     */
    @ExcelProperty("投入工时")
    private Double inputWorkingHour;
    /**
     * 有效工时
     */
    @ExcelProperty("有效工时")
    private Double validWorkingHour;
    /**
     * 生产数
     */
    @ExcelProperty("生产数")
    private Double produceQuantity;

}
