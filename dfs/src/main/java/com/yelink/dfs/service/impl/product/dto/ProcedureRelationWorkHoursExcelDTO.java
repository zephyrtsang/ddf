package com.yelink.dfs.service.impl.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 工艺工时excel导入dto
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureRelationWorkHoursExcelDTO {

    /**
     * 工序名称
     */
    @ExcelProperty(value = "工序名称*")
    private String procedureName;
    @ExcelIgnore
    private String procedureCode;


    @ExcelProperty(value = "标准调试工时")
    private String preparationTime;

    /**
     * 单件加工工时
     */
    @ExcelProperty("加工工时")
    private String processingHours;


    /**
     * 缺省工時
     */
    @ExcelProperty("缺省工时")
    private String defaultTime;


    /**
     * 标准调试工时单位
     */
    @ExcelProperty("标准调试工时单位")
    private String preparationTimeUnit;

    /**
     * 加工工时单位
     */
    @ExcelProperty("加工工时单位")
    private String processingHoursUnit;

    /**
     * 缺省工时单位
     */
    @ExcelProperty("缺省工时单位")
    private String defaultTimeUnit;

    /**
     * 难度系数
     */
    @ExcelProperty("难度系数")
    private String degreeOfDifficulty;

    /**
     * 是否按工時計算0-否，1-是
     */
    @ExcelProperty("是否按工时计算")
    private String isByWorkName;
    @ExcelIgnore
    private Boolean isByWork;

    /**
     * 投入人数
     */
    @ExcelProperty(value = "投入人数")
    private String inputNum;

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

    /**
     * 校验是否通过
     */
    @ExcelIgnore
    private Boolean verifyPass;

    @ExcelProperty(value = "导入结果")
    private String importResult;
}
