package com.yelink.dfs.service.impl.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @author
 * @Date 2021/11/3 21:51
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftProcedureWorkDurationExcelDTO {
    @ExcelProperty(value = "工艺编码*")
    private String originCode;

    @ExcelProperty(value = "版本*")
    private String version;

    @ExcelIgnore
    private String craftCode;
    @ExcelIgnore
    private Integer craftId;

    @ExcelProperty(value = "工序名称*")
    private String craftProcedureName;
    /**
     * 工艺工序id
     */
    @ExcelIgnore
    private Integer craftProcedureId;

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
    @ExcelIgnore
    private Boolean isCalculate;

    /**
     * 投入人数
     */
    @ExcelProperty(value = "投入人数")
    private Integer inputNum;

    /**
     * 理论工时
     */
    @ExcelIgnore
    private Double theoryHours;

    /**
     * 理论工时单位
     */
    @ExcelIgnore
    private String theoryHoursUnit;

    @ExcelProperty(value = "唯一标识符")
    private String uniCode;

    /**
     * 校验是否通过
     */
    @ExcelIgnore
    private Boolean verifyPass;

    @ExcelProperty(value = "导入结果")
    private String importResult;

}
