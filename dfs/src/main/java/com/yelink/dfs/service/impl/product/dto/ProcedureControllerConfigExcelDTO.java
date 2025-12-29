package com.yelink.dfs.service.impl.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 工艺控制excel导入dto
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureControllerConfigExcelDTO {

    /**
     * 工序名称
     */
    @ExcelProperty(value = "工序名称*")
    private String procedureName;
    @ExcelIgnore
    private String procedureCode;

    /**
     * 工序流转条件类型
     */
    @ExcelProperty(value = "工序流转条件类型")
    private String standardCirculationDurationTypeName;
    @ExcelIgnore
    private String standardCirculationDurationType;

    /**
     * 工序流转条件
     */
    @ExcelProperty(value = "工序流转条件")
    private String standardCirculationDuration;

    /**
     * 工序检查项
     */
    @ExcelProperty(value = "工序检查项")
    private String checkItems;
    @ExcelIgnore
    private Boolean jumpStationCheck;
    @ExcelIgnore
    private Boolean reformCheck;
    @ExcelIgnore
    private Boolean materialCheck;
    @ExcelIgnore
    private Boolean productionCheck;
    @ExcelIgnore
    private Boolean lastValueCheck;
    @ExcelIgnore
    private Boolean signatureCheck;
    @ExcelIgnore
    private Boolean inputCheck;


    @ExcelProperty(value = "生产超时配置数值类型")
    private String productionTimeoutThresholdConfigurationUnitName;
    @ExcelIgnore
    private String productionTimeoutThresholdConfigurationUnit;

    @ExcelProperty(value = "生产超时配置数值")
    private String productionTimeoutThresholdConfiguration;


    @ExcelProperty(value = "流转超时阈值配置类型")
    private String flowTimeoutThresholdConfigurationUnitTypeName;
    @ExcelIgnore
    private String flowTimeoutThresholdConfigurationUnitType;

    @ExcelProperty(value = "流转超时阈值配置")
    private String flowTimeoutThresholdConfiguration;


    @ExcelProperty(value = "最大失败次数")
    private String maxFailCount;

    @ExcelProperty(value = "换算系数")
    private String conversionFactor;

    @ExcelProperty(value = "报工系数")
    private String coefficient;




    /**
     * 校验是否通过
     */
    @ExcelIgnore
    private Boolean verifyPass;

    @ExcelProperty(value = "导入结果")
    private String importResult;
}
