package com.yelink.dfscommon.entity.common;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: excel表格导入配置数据模板
 * @author: zm
 * @time: 2023/1/3
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExcelExportTemplateSetDTO {

    /**
     * 行数
     */
    @ExcelProperty(value = "条码类型")
    private String codeType;

    /**
     * 列数
     */
    @ExcelProperty(value = "条码位置X1")
    private Integer x1;

    /**
     * 模板版本号
     */
    @ExcelProperty(value = "条码位置Y1")
    private Integer y1;

    /**
     * 列数
     */
    @ExcelProperty(value = "条码位置X2")
    private Integer x2;

    /**
     * 模板版本号
     */
    @ExcelProperty(value = "条码位置Y2")
    private Integer y2;
    /**
     * 列数
     */
    @ExcelProperty(value = "条码长度")
    private Integer weight;

    /**
     * 模板版本号
     */
    @ExcelProperty(value = "条码高度")
    private Integer high;

    /**
     * 开始删除行
     */
    @ExcelProperty(value = "开始删除行")
    private Integer count;
}
