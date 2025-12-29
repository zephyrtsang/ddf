package com.yelink.dfs.service.impl.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;


/**
 * 工序校验项定义excel导入dto
 * @author
 * @Date 2021/11/3 21:51
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureInspectDefineExcelDTO {
    /**
     * 检验代号
     */
    @ExcelProperty(value = "检验代号")
    private String inspectionCode;

    /**
     * 检验项目
     */
    @ExcelProperty(value = "检验项目")
    private String inspectionName;

    /**
     * 检验标准
     */
    @ExcelProperty(value = "检验标准")
    private String inspectionStandard;

    /**
     * 检验仪器
     */
    @ExcelProperty(value = "检验仪器")
    private String inspectionInstrument;

    /**
     * 数据类型(数值型/字符型/布尔型)
     */
    @ExcelProperty(value = "数据类型")
    private String dateTypeName;

    /**
     * 检验类型（自检,互检,专检）
     */
    @ExcelProperty(value = "检验类型")
    private String inspectTypeStr;
    @ExcelIgnore
    private String inspectType;

    /**
     * 工序间互检:是/否
     * 不填默认为否；
     */
    @ExcelProperty(value = "工序间互检")
    private String valueCheckName;
    @ExcelIgnore
    private Boolean valueCheck;

    /**
     * NG控制项:是/否
     * 不填默认为否；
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

    @ExcelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 检验项目组名称
     */
    @ExcelProperty(value = "检验项目组名称")
    private String groupName;
    @ExcelIgnore
    private String groupCode;

    /**
     * 校验是否通过
     */
    @ExcelIgnore
    private Boolean verifyPass;

    @ExcelProperty(value = "导入结果")
    private String importResult;
}
