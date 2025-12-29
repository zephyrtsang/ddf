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
public class ExcelLineDTO extends BaseExcelImportDTO {

    @ExcelProperty("*制造单元类型名称")
    private String modelName;
    @ExcelProperty("*制造单元模型名称")
    private String modelNameTemp;

    @ExcelProperty("车间名称")
    private String gname;

    @ExcelProperty(value = {"*制造单元编号", "制造单元编号"})
    private String productionLineCode;

    @ExcelProperty("*制造单元名称")
    private String productionLineName;

    @ExcelProperty("*负责人姓名")
    private String magNickname;

    @ExcelProperty("控制校验级别：强、弱")
    private String networkStatusName;

    @ExcelProperty("位置")
    private String place;

    @ExcelProperty("计算oee: 是、否")
    private String isCalOeeStr;

    @ExcelProperty("计算节拍: 是、否")
    private String isCalBeatStr;

    public String getModelName() {
        return Optional.ofNullable(modelName).orElse(modelNameTemp);
    }
}
