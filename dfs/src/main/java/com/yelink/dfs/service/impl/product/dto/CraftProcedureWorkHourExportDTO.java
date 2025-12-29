package com.yelink.dfs.service.impl.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.*;


/**
 * @author
 * @Date 2021/11/3 21:51
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftProcedureWorkHourExportDTO {
    @ExcelProperty(value = "工艺编码*")
    private String originCode;
    @ExcelIgnore
    private String craftCode;

    @ExcelProperty(value = "工序名称*")
    private String craftProcedureName;

    @ExcelProperty(value = "标准调试工时")
    private Double preparationTime;

    @ExcelProperty(value = "标准调试工时单位")
    private String preparationTimeUnit;

    @ExcelProperty(value = "加工工时")
    private Double processingHours;

    @ExcelProperty(value = "加工工时单位")
    private String processingHoursUnit;

    @ExcelProperty(value = "缺省工时")
    private Double defaultTime;

    @ExcelProperty(value = "缺省工时单位")
    private String defaultTimeUnit;

    @ExcelProperty(value = "难度系数")
    private Double degreeOfDifficulty;

    /**
     * 是否按工时计算
     */
    @ExcelProperty(value = "是否按工时计算")
    private String isCalculateStr;

    /**
     * 投入人数
     */
    @ExcelProperty(value = "投入人数")
    private Integer inputNum;

}
