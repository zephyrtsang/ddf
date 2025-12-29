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
 * @Date 2023/8/15 16:43
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MetricsQualityLineMaterialDefectDailyExportDTO {
    //产线编码	产线名称	物料编码	物料名称	不良类型	不良项	不良数量	记录日期	最新统计日期

    @ExcelIgnore
    private Integer lineId;
    @ExcelProperty("产线编码")
    private String lineCode;
    @ExcelProperty("产线名称")
    private String lineName;

    /**
     * 物料编码
     */
    @ExcelProperty("物料编码")
    private String materialCode;
    @ExcelProperty("物料名称")
    private String materialName;

    /**
     * 不良类型编号
     */
    @ExcelIgnore
    private String defectTypeCode;
    /**
     * 不良类型名称
     */
    @ExcelProperty("不良类型")
    private String defectTypeName;

    /**
     * 不良项id
     */
    @ExcelIgnore
    private Integer defectId;
    /**
     * 不良项名称
     */
    @ExcelProperty("不良项")
    private String defectName;

    /**
     * 不良数量
     */
    @ExcelProperty("不良数量")
    private Double unqualifiedQuantity;

    /**
     * 记录日期
     */
    @ExcelProperty("记录日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    /**
     * 最新统计时间
     */
    @ExcelProperty("最新统计时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

}
