package com.yelink.dfs.service.impl.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.*;


/**
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftProcedureMaterialExportDTO {
    @ExcelProperty(value = "工艺编码*")
    private String originCode;
    @ExcelIgnore
    private String craftCode;

    @ExcelProperty(value = "工序名称*")
    private String craftProcedureName;

    /**
     * 物料编码
     */
    @ExcelProperty(value = "物料编码*")
    private String materialCode;

    /**
     * 物料名称
     */
    @ExcelProperty(value = "物料名称")
    private String materialName;

    /**
     * 工序物料扩展字段
     */
    @ExcelProperty("工序物料扩展字段1")
    private String extend;

    @ExcelProperty("工序物料扩展字段2")
    private String extend2;

    @ExcelProperty("工序物料扩展字段3")
    private String extend3;

    @ExcelProperty("工序物料扩展字段4")
    private String extend4;

    @ExcelProperty("工序物料扩展字段5")
    private String extend5;

}
