package com.yelink.dfs.service.impl.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 工艺参数excel导入dto
 * @author
 * @Date 2021/11/3 21:51
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureParameterExcelDTO {

    /**
     * 工序名称
     */
    @ExcelProperty(value = "工序名称*")
    private String procedureName;
    @ExcelIgnore
    private String procedureCode;

    /**
     * 参数编码
     */
    @ExcelProperty(value = "参数编码*")
    private String parameterCoding;

    /**
     * 参数名称
     */
    @ExcelProperty(value = "参数名称*")
    private String parameterName;

    /**
     * 类
     */
    @ExcelIgnore
    private String type;

    /**
     * 类型(字符/数值/布尔/列表)
     */
    @ExcelProperty(value = "类型*")
    private String typeName;

    /**
     * 单位
     */
    @ExcelProperty(value = "单位")
    private String unit;

    /**
     * 输入方式
     */
    @ExcelIgnore
    private String inputMode;

    /**
     * 输入方式(下拉单选/下拉多选/输入)
     */
    @ExcelProperty(value = "输入方式*")
    private String inputModeName;

    /**
     * 可选值(英文逗号隔开)
     */
    @ExcelProperty(value = "可选值")
    private String optionalValue;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 计算方法
     */
    @ExcelProperty(value = "计算方法")
    private String computingMethod;

    /**
     * 校验是否通过
     */
    @ExcelIgnore
    private Boolean verifyPass;

    @ExcelProperty(value = "导入结果")
    private String importResult;
}
