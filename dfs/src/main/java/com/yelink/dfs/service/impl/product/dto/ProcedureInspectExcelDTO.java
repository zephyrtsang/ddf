package com.yelink.dfs.service.impl.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfs.constant.product.InspectComparatorEnum;
import lombok.Data;
import lombok.ToString;


/**
 * @author
 * @Date 2021/11/3 21:51
 */
@Data
@ToString
public class ProcedureInspectExcelDTO {

    /**
     * 工序名称
     */
    @ExcelProperty(value = "工序名称")
    private String procedureName;
    @ExcelIgnore
    private String procedureCode;

    /**
     * 检验项目
     */
    @ExcelProperty(value = "检验项目")
    private String inspectItem;

    /**
     * 检验代号
     */
    @ExcelProperty(value = "检验代号")
    private String inspectCode;

    /**
     * 检验代号
     */
    @ExcelProperty(value = "检测说明")
    private String description;

    /**
     * 检验项id
     */
    @ExcelIgnore
    private Integer inspectId;

    /**
     * 比较符
     * {@link InspectComparatorEnum}
     */
    @ExcelProperty("比较符")
    private String comparatorName;

    /**
     * 标准值
     */
    @ExcelProperty("标准值")
    private String standardValue;

    /**
     * 上限值
     */
    @ExcelProperty("上限值")
    private String upperLimit;

    /**
     * 下限值
     */
    @ExcelProperty("下限值")
    private String downLimit;

    /**
     * 检验类型（自检,互检,专检）
     */
    @ExcelProperty("检验类型")
    private String inspectTypeStr;
    @ExcelIgnore
    private String inspectType;


    /**
     * NG控制项(是/否)
     * 默认为否；
     */
    @ExcelProperty(value = "NG控制项")
    private String ngControllerName;
    @ExcelIgnore
    private Boolean ngController;

    /**
     * 单位
     */
    @ExcelProperty(value = "单位")
    private String unit;

    /**
     * 校验是否通过
     */
    @ExcelIgnore
    private Boolean verifyPass;

    @ExcelProperty(value = "导入结果")
    private String importResult;
}
