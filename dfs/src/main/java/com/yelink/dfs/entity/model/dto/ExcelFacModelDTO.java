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
public class ExcelFacModelDTO extends BaseExcelImportDTO implements ExcelModelDTO {
    @Override
    public String modelDesc() {
        return "工位";
    }

    @ExcelProperty("*制造单元类型名称")
    private String pname;
    @ExcelProperty("*制造单元模型名称")
    private String pnameTemp;


//    @ExcelProperty("*工位类型编码")
    @ExcelProperty(value = {"*工位类型编码", "工位类型编码"})
    private String code;
//    @ExcelProperty("*工位模型编码")
    @ExcelProperty(value = {"*工位模型编码", "工位模型编码"})
    private String codeTemp;


    @ExcelProperty("*工位类型名称")
    private String name;
    @ExcelProperty("*工位模型名称")
    private String nameTemp;


    @ExcelProperty("工位类型序号")
    private String seq;
    @ExcelProperty("工位模型序号")
    private String seqTemp;


    public String getPname() {
        return Optional.ofNullable(pname).orElse(pnameTemp);
    }
    @Override
    public String getCode() {
        return Optional.ofNullable(code).orElse(codeTemp);
    }
    @Override
    public String getName() {
        return Optional.ofNullable(name).orElse(nameTemp);
    }
    public String getSeq() {
        return Optional.ofNullable(seq).orElse(seqTemp);
    }
}
