package com.yelink.dfs.entity.model.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfs.service.excel.excel.BaseExcelImportDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 模型导入导出
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class LogLineModelVO extends BaseExcelImportDTO {

    @ExcelProperty("*制造单元类型编码")
    private String code;

    @ExcelProperty("*制造单元类型名称")
    private String name;

}
