package com.yelink.dfs.entity.order.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * 【中山泛华】批量导出工单以及BOM信息  bom物料VO
 * @author liangyurong
 * @date 2022-9-28
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomMaterialVO {

    /**
     * BOM单号（dfs_bom表）
     */
    @ExcelProperty(value = "BOM单号")
    private String bomNum;
    /**
     * bom名称（dfs_bom表）
     */
    @ExcelProperty(value = "BOM名称")
    private String bomName;
    /**
     * bom状态（1-创建 2-生效 3-停用 4-废弃）（dfs_bom表）
     */
    @ExcelProperty(value = "BOM状态")
    private String stateName;
    /**
     * 物料编号（dfs_bom_raw_material表）
     */
    @ExcelProperty(value = "物料编号")
    private String code;
    /**
     * 物料名称（dfs_bom_raw_material表）
     */
    @ExcelProperty(value = "物料名称")
    private String name;
    /**
     * 物料规格（dfs_bom_raw_material表）
     */
    @ExcelProperty(value = "物料规格")
    private String standard;
    /**
     * 分子
     */
    @ExcelProperty(value = "分子")
    private BigDecimal num;
    /**
     * 分母
     */
    @ExcelProperty(value = "分母")
    private BigDecimal number;
    /**
     * 单位（dfs_bom_raw_material表）
     */
    @ExcelProperty(value = "单位")
    private String comp;
    /**
     * 单位（dfs_bom_raw_material表）
     */
    @ExcelProperty(value = "序号")
    private String seq;
    @ExcelProperty(value = "备注")
    private String remark;

    @ExcelProperty(value = "扩展字段1")
    private String customFieldOne;

    @ExcelProperty(value = "扩展字段2")
    private String customFieldTwo;

    @ExcelProperty(value = "扩展字段3")
    private String customFieldThree;

    @ExcelProperty(value = "扩展字段4")
    private String customFieldFour;

    @ExcelProperty(value = "扩展字段5")
    private String customFieldFive;

    @ExcelProperty(value = "扩展字段6")
    private String customFieldSix;

    @ExcelProperty(value = "扩展字段7")
    private String customFieldSeven;

    @ExcelProperty(value = "扩展字段8")
    private String customFieldEight;

    @ExcelProperty(value = "扩展字段9")
    private String customFieldNine;

    @ExcelProperty(value = "扩展字段10")
    private String customFieldTen;

    @ExcelProperty(value = "扩展字段11")
    private String customFieldEleven;


}
