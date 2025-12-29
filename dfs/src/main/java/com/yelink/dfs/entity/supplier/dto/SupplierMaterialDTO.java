package com.yelink.dfs.entity.supplier.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.yelink.dfs.entity.product.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuangweiqin
 * @Date 2021-04-07 15:26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SupplierMaterialDTO {

    /**
     * 主键
     */
    @Schema(description = "主键")
    @ExcelIgnore
    private Integer id;

    /**
     * 供应商ID
     */
    @Schema(description = "供应商ID")
    @ExcelIgnore
    private Integer supplierId;

    /**
     * 供应商类型名称
     */
    @Schema(description = "供应商类型名称")
    @ExcelProperty(value = "供应商类型名称")
    private String type;

    /**
     * 供应商编号
     */
    @Schema(description = "供应商编号")
    @ExcelProperty(value = "供应商编号")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称")
    @ExcelProperty(value = "供应商名称")
    private String supplierName;

    /**
     * 原料ID
     */
    @Schema(description = "原料ID")
    @ExcelIgnore
    private Integer materialId;

    /**
     * 物料编号
     */
    @Schema(description = "物料编号")
    @ExcelProperty(value = "物料编号")
    private String materialCode;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    @ExcelProperty(value = "物料名称")
    private String materialName;

    /**
     * 物料规格
     */
    @Schema(description = "物料规格")
    @ExcelIgnore
    private String materialStandard;

    /**
     * 供应商物料编码
     */
    @ExcelProperty(value = "供应商物料编码")
    private String supplierMaterialCode;

    /**
     * 供应商物料名称
     */
    @ExcelProperty(value = "供应商物料名称")
    private String supplierMaterialName;

    /**
     * 供应商物料规格
     */
    @ExcelProperty(value = "供应商物料规格")
    private String supplierMaterialStandard;

    @ExcelIgnore
    private Integer state;

    @ExcelProperty(value = "状态")
    private String stateName;

    /**
     * 物料相关字段
     */
    @ExcelIgnore
    private MaterialEntity materialFields;

    @ExcelProperty(value = "扩展字段1")
    private String supplierMaterialExtendFieldOne;
    @ExcelProperty(value = "扩展字段2")
    private String supplierMaterialExtendFieldTwo;
    @ExcelProperty(value = "扩展字段3")
    private String supplierMaterialExtendFieldThree;
    @ExcelProperty(value = "扩展字段4")
    private String supplierMaterialExtendFieldFour;
    @ExcelProperty(value = "扩展字段5")
    private String supplierMaterialExtendFieldFive;
    @ExcelProperty(value = "扩展字段6")
    private String supplierMaterialExtendFieldSix;
    @ExcelProperty(value = "扩展字段7")
    private String supplierMaterialExtendFieldSeven;
    @ExcelProperty(value = "扩展字段8")
    private String supplierMaterialExtendFieldEight;
    @ExcelProperty(value = "扩展字段9")
    private String supplierMaterialExtendFieldNine;
    @ExcelProperty(value = "扩展字段10")
    private String supplierMaterialExtendFieldTen;
}
