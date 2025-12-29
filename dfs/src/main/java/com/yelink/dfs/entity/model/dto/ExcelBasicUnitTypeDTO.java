package com.yelink.dfs.entity.model.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfs.service.excel.excel.BaseExcelImportDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 生产基本单元（生产资源）类型 导入
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class ExcelBasicUnitTypeDTO extends BaseExcelImportDTO {

    @ExcelProperty("*生产资源类型：制造单元、设备、班组")
    private String type;

    @ExcelProperty("*生产基本单元类型名称")
    private String name;

    @ExcelProperty("生产基本单元类型编码")
    private String code;
}
