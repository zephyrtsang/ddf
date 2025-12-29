package com.yelink.dfs.entity.model.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import lombok.ToString;

/**
 * 模型导入导出
 * @author idea
 */
@Data
@ToString
public class ExportFacModelVO {

    @ExcelProperty("*制造单元类型名称")
    private String pname;

    @ExcelProperty("工位类型编码")
    private String code;

    @ExcelProperty("*工位类型名称")
    private String name;

    @ExcelProperty("工位类型序号")
    private String seq;
}
