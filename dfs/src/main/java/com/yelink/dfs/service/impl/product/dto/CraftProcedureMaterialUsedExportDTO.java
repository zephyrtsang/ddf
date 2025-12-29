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
public class CraftProcedureMaterialUsedExportDTO {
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
     * 用量
     */
    @ExcelProperty(value = "用量*")
    private Double number;
    /**
     * 单位
     */
    @ExcelProperty(value = "单位")
    private String unit;

    /**
     * 物料规格
     */
    @ExcelProperty("物料规格")
    private String materialStandard;
    /**
     * 物料类型
     */
    @ExcelProperty("物料类型")
    private String materialTypeName;
    /**
     * 物料备注
     */
    @ExcelProperty("物料备注")
    private String materialRemark;
    /**
     * 物料等级
     */
    @ExcelProperty("物料等级")
    private String materialLevel;

    @ExcelProperty(value = "扩展字段1")
    private String extend;

    @ExcelProperty(value = "扩展字段2")
    private String extend2;

    @ExcelProperty(value = "扩展字段3")
    private String extend3;

    @ExcelProperty(value = "扩展字段4")
    private String extend4;

    @ExcelProperty(value = "扩展字段5")
    private String extend5;

}
