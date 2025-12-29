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
public class ExportLineModelVO {

    @ExcelProperty("制造单元类型编码")
    private String code;

    @ExcelProperty("*制造单元类型名称")
    private String name;

}
