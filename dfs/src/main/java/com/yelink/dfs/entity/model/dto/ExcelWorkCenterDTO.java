package com.yelink.dfs.entity.model.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfs.service.excel.excel.BaseExcelImportDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 工作中心导入导出
 *
 * @author idea
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ExcelWorkCenterDTO extends BaseExcelImportDTO {

    @ExcelProperty("*厂区名称")
    private String aname;

    @ExcelProperty("*工作中心名称")
    private String name;

    @ExcelProperty(value = {"*工作中心编号", "工作中心编号"})
    private String code;

    @ExcelProperty("负责人姓名")
    private String magNickname;

    @ExcelProperty("*生产基本单元类型：制造单元、设备、班组")
    private String basicUnitTypeName;

    @ExcelProperty("*生产基本单元：多个,分隔")
    private String basicUnitStr;

    @ExcelProperty("关联资源类型：制造单元、设备、班组")
    private String relevanceTypeName;

    @ExcelProperty("关联资源：多个,分隔")
    private String relevanceStr;

}
