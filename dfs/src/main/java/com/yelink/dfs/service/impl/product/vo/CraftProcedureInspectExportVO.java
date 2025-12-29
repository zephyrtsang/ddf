package com.yelink.dfs.service.impl.product.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.product.InspectComparatorEnum;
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
public class CraftProcedureInspectExportVO {
    /**
     * 工艺编码/模板编码
     */
    @ExcelProperty(value = "工艺编码*")
    private String originCode;
    @ExcelIgnore
    private String craftCode;

    /**
     * 工序名称(此字段为工艺工序名称，饶燕生的需求写着工序名称)
     */
    @ExcelProperty(value = "工序名称*")
    private String craftProcedureName;

    /**
     * 检验代号
     */
    @ExcelProperty(value = "检验代号*")
    private String inspectCode;
    /**
     * 检验项目
     */
    @ExcelProperty(value = "检验项目*")
    private String inspectionName;

    /**
     * 检验标准，仅在不进行工序检验项定义校验时有效
     */
    @ExcelProperty(value = "检验标准")
    private String inspectionStandard;

    /**
     * 检验仪器，仅在不进行工序检验项定义校验时有效
     */
    @ExcelProperty(value = "检验仪器")
    private String inspectionInstrument;

    /**
     * 数据类型，仅在不进行工序检验项定义校验时有效
     */
    @ExcelProperty(value = "数据类型")
    private String dataType;

    @ExcelProperty(value = "检测说明")
    private String description;


    /**
     * 比较符
     * {@link InspectComparatorEnum}
     */
    @ExcelProperty("比较符*")
    private String comparatorName;
    /**
     * 标准值
     */
    @ExcelProperty("标准值*")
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
    @ExcelProperty("默认值")
    private String defaultValue;
    /**
     * 检验类型
     */
    @ExcelProperty("检验类型")
    private String inspectTypeNames;

    /**
     * NG控制项(是/否)
     */
    @ExcelProperty(value = "NG配置项")
    private String ngControllerStr;
    /**
     * 判断规则
     */
    @ExcelProperty(value = "判断规则")
    private String resultUpdateStr;
    /**
     * 是否关联不良
     */
    @ExcelProperty(value = "是否关联不良")
    private String isDefectStr;
    /**
     * 不良判断类型
     */
    @ExcelProperty(value = "不良判断类型")
    private String defectJudgeTypeStr;

    /**
     * 工序间互检(是/否)
     */
    @ExcelProperty(value = "工序间互检")
    private String valueCheckStr;


    /**
     * 单位
     */
    @ExcelProperty(value = "单位")
    private String unit;

}
