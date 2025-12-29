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
 * 厂区导入导出
 * @author idea
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ExcelAreaDTO extends BaseExcelImportDTO {

    @ExcelProperty("*厂区名称")
    private String aname;

//    @ExcelProperty("*厂区编码")
    @ExcelProperty(value = {"*厂区编码", "厂区编码"})
    private String acode;

    @ExcelProperty("位置")
    private String addr;

    @ExcelProperty("*负责人姓名")
    private String magNickname;
    @ExcelProperty("负责人姓名")
    private String magNicknameTemp;

    @ExcelProperty("控制校验级别：强、弱")
    private String networkStatusName;

    public String getMagNickname() {
        return Optional.ofNullable(magNickname).orElse(magNicknameTemp);
    }
}
