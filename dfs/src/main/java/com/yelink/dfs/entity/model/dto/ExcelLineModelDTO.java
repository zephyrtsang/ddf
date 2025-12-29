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
public class ExcelLineModelDTO extends BaseExcelImportDTO implements ExcelModelDTO {

//    @ExcelProperty("*制造单元类型编码")
    @ExcelProperty(value = {"*制造单元类型编码", "制造单元类型编码"})
    private String code;
//    @ExcelProperty("*制造单元模型编码")
    @ExcelProperty(value = {"*制造单元模型编码", "制造单元模型编码"})
    private String codeTemp;


    @ExcelProperty("*制造单元类型名称")
    private String name;
    @ExcelProperty("*制造单元模型名称")
    private String nameTemp;

    @Override
    public String getCode() {
        return Optional.ofNullable(code).orElse(codeTemp);
    }
    @Override
    public String getName() {
        return Optional.ofNullable(name).orElse(nameTemp);
    }

    @Override
    public String modelDesc() {
        return "制造单元";
    }

}
