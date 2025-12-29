package com.yelink.dfs.entity.model.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfs.service.excel.excel.BaseExcelImportDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Optional;

/**
 * 车间导入导出
 * @author idea
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ExcelGridDTO extends BaseExcelImportDTO {

    @ExcelProperty("*厂区名称")
    private String aname;

    @ExcelProperty("*车间名称")
    private String gname;

//    @ExcelProperty("*车间编码")
    @ExcelProperty(value = {"*车间编码", "车间编码"})
    private String gcode;

    @ExcelProperty("位置")
    private String addr;

    @ExcelProperty("*负责人姓名")
    private String magNickname;

    @ExcelProperty("负责人姓名")
    private String magNicknameTemp;

    public String getMagNickname() {
        return Optional.ofNullable(magNickname).orElse(magNicknameTemp);
    }

}
