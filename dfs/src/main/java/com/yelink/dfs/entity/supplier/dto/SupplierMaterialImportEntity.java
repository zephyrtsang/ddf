package com.yelink.dfs.entity.supplier.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description:  供应商物料导入数据实体
 * @author: shenzm
 * @time: 2022/12/16
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SupplierMaterialImportEntity {

    @Schema(description = "供应商编码")
    @ExcelProperty("供应商编码*")
    private String supplierCode;

    @Schema(description = "物料编码")
    @ExcelProperty("物料编码*")
    private String materialCode;

    @Schema(description = "物料状态")
    @ExcelProperty("物料状态")
    private String stateName;

    @Schema(description = "供应商物料编码")
    @ExcelProperty("供应商物料编码")
    private String supplierMaterialCode;

    @Schema(description = "供应商物料名称")
    @ExcelProperty("供应商物料名称")
    private String supplierMaterialName;

    @Schema(description = "供应商物料规格")
    @ExcelProperty("供应商物料规格")
    private String supplierMaterialStandard;

    @ExcelProperty("导入结果")
    private String importResult;

    @ExcelProperty("扩展字段1")
    private String supplierMaterialExtendFieldOne;

    @ExcelProperty("扩展字段2")
    private String supplierMaterialExtendFieldTwo;

    @ExcelProperty("扩展字段3")
    private String supplierMaterialExtendFieldThree;

    @ExcelProperty("扩展字段4")
    private String supplierMaterialExtendFieldFour;

    @ExcelProperty("扩展字段5")
    private String supplierMaterialExtendFieldFive;

    @ExcelProperty("扩展字段6")
    private String supplierMaterialExtendFieldSix;

    @ExcelProperty("扩展字段7")
    private String supplierMaterialExtendFieldSeven;

    @ExcelProperty("扩展字段8")
    private String supplierMaterialExtendFieldEight;

    @ExcelProperty("扩展字段9")
    private String supplierMaterialExtendFieldNine;

    @ExcelProperty("扩展字段10")
    private String supplierMaterialExtendFieldTen;


}
