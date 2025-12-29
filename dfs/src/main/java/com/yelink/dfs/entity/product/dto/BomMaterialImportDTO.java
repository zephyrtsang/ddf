package com.yelink.dfs.entity.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author xiong
 * @Date 2022/3/2 14:50
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomMaterialImportDTO {
    /**
     * 子物料编码*
     */
    @ExcelProperty(value = "子物料编码*")
    private String code;

    /**
     * 子物料特征参数
     */
    @ExcelProperty(value = "子物料特征参数")
    private String valueNames;

    /**
     * 子物料特征参数
     */
    @ExcelIgnore
    private String valueIds;


    @ExcelIgnore
    private Integer skuId;

    /**
     * 子物料BOM子项类型
     */
    @ExcelProperty(value = "子物料BOM子项类型")
    private String bomTypeName;

    /**
     * 被替代的普通件物料编码
     */
    @ExcelProperty(value = "被替代的普通件物料编码")
    private String replaceMaterialCode;

    /**
     * 被替代的普通件特征参数
     */
    @ExcelProperty(value = "被替代的普通件特征参数")
    private String replaceMaterialSkuNames;

    /**
     * 子物料BOM子项类型*
     */
    @ExcelIgnore
    private String bomType;

    /**
     * 子物料用量：分子
     */
    @ExcelProperty(value = "子物料用量：分子")
    private Double num;

    /**
     * 子物料用量：分母
     */
    @ExcelProperty(value = "子物料用量：分母")
    private Double number;


    /**
     * 子物料固定损耗
     */
    @ExcelProperty(value = "子物料固定损耗")
    private Double fixedDamage;

    /**
     * 子物料损耗率
     */
    @ExcelProperty(value = "子物料损耗率")
    private Double lossRate;

    /**
     * 替代方案编码
     */
    @ExcelProperty(value = "替代方案编码")
    private String replaceSchemeCodes;

    /**
     * 替代方案编码id
     */
    @ExcelIgnore
    private String replaceMaterialIds;

    /**
     * 子物料行备注
     */
    @ExcelProperty(value = "子物料行备注")
    private String remark;

    /**
     * 子物料拓展字段
     */
    @ExcelProperty(value = "子物料拓展字段")
    private String extendOne;

    /**
     * 子物料特征参数
     */
    @ExcelProperty(value = "子物料特征参数")
    private String auxiliaryAttrValues;

    /**
     * 子物料行备注
     */
    @ExcelIgnore
    private String unit;

    @ExcelIgnore
    private String importResult1;
}
