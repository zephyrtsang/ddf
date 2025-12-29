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
public class MetricsMaterialDailyExportDTO {
    // 记录日期	物料编码	生产数	不合格数	直通数量	单件工时	合格率	直通率
    /**
     * 记录日期
     */
    @ExcelProperty("记录日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;
    /**
     * 物料编码
     */
    @ExcelProperty("物料编码")
    private String materialCode;


    /**
     * 产出数量
     */
    @ExcelProperty("生产数")
    private Double produceQuantity;

    /**
     * 不良数量
     */
    @ExcelProperty("不合格数")
    private Double unqualifiedQuantity;

    /**
     * 直通数量
     */
    @ExcelProperty("直通数量")
    private Double directAccessQuantity;

    /**
     * 单件工时: 涉及到所有工单的生产工时 / 生产数
     */
    @ExcelProperty("单件工时")
    private Double perWorkingHours;

    /**
     * 合格率: 产出数/（产出数+不良数）*100%
     */
    @ExcelProperty(value = "合格率", converter = DoubleToPercentConverter.class)
    private Double qualifiedRate;

    /**
     * 直通率: 直通数 / （产出数+不良数）*100%
     */
    @ExcelProperty(value = "直通率", converter = DoubleToPercentConverter.class)
    private Double directAccessRate;

}
