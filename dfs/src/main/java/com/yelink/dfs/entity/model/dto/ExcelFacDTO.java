package com.yelink.dfs.entity.model.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfs.service.excel.excel.BaseExcelImportDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.Optional;

/**
 * 模型导入导出
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class ExcelFacDTO extends BaseExcelImportDTO {

    @ExcelProperty("*工位名称")
    private String fname;

    @ExcelProperty("*制造单元名称")
    private String productName;

    @ExcelProperty("*工位类型名称")
    private String modelName;
    @ExcelProperty("*工位模型名称")
    private String modelNameTemp;

    @ExcelProperty("*负责人")
    private String magNickname;

    @ExcelProperty("*员工: 多个,分隔")
    private String employeeNames;

    @ExcelProperty("备注")
    private String remark;

    @ExcelProperty("控制校验级别：强、弱")
    private String networkStatusName;

    @ExcelProperty("阻止不合格品过站: 是,否")
    private String codeStateCheckName;

    @ExcelProperty("采集产量: 否,采集器 * 1,采集器 * 包装系数")
    private String isCheckName;

    @ExcelProperty("为主计数工位: 是,否")
    private String isMainName;

    @ExcelProperty("支持同时采集多个工单: 是,否")
    private String isCalConcurrentlyName;

    @ExcelProperty("计算产线投入量: 是,否")
    private String isInputName;

    @ExcelProperty("质检方案名称")
    private String defectSchemeName;

    @ExcelProperty("维修方案名称")
    private String maintainSchemeName;

    @ExcelProperty("位置")
    private String place;

    public String getModelName() {
        return Optional.ofNullable(modelName).orElse(modelNameTemp);
    }
}
