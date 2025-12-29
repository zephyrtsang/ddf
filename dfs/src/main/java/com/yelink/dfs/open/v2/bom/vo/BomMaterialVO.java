package com.yelink.dfs.open.v2.bom.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.yelink.dfs.entity.product.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author zhuangweiqin
 * @Date 2021-04-10 13:16
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomMaterialVO {

    /**
     * id
     */
    @Schema(description = "id")
    private Integer id;

    /**
     * bomId
     */
    @Schema(description = "bomId")
    private Integer bomId;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String code;

    /**
     * 描述
     */
    @Schema(description = "描述")
    private String bomDescribe;

    /**
     * 用量：分子
     */
    @Schema(description = "用量：分子")
    private BigDecimal num;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private MaterialEntity materialFields;

    /**
     * bom子项类型
     */
    @Schema(description = "bom子项类型")
    private String bomType;

    /**
     * bom子项类型名称
     */
    @Schema(description = "bom子项类型名称")
    private String bomTypeName;

    /**
     * 工序编号
     */
    @Schema(description = "工序编号")
    private String procedureCode;

    /**
     * bom单号
     */
    @Schema(description = "bom单号")
    private String bomNum;

    /**
     * bom版本
     */
    @Schema(description = "bom版本")
    private String version;

    /**
     * 固定损耗
     */
    @Schema(description = "固定损耗")
    private Double fixedDamage;

    /**
     * 预估损耗率
     */
    @Schema(description = "预估损耗率")
    private Double lossRate;

    /**
     * 用量：分母
     */
    @Schema(description = "用量：分母")
    private BigDecimal number;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    private Integer skuId;

    /**
     * 扩展字段1
     */
    @Schema(description = "扩展字段1")
    private Object extendOne;

    /**
     * BOM物料行扩展字段1
     */
    @Schema(description = "BOM物料行扩展字段1")
    @TableField(value = "extend_one")
    private String bomMaterialExtendOne;


    public void setBomMaterialExtendOne(String bomMaterialExtendOne) {
        this.bomMaterialExtendOne = bomMaterialExtendOne;
        this.extendOne = bomMaterialExtendOne;
    }

    public void setExtendOne(String extendOne) {
        this.bomMaterialExtendOne = extendOne;
        this.extendOne = extendOne;
    }

    /**
     * BOM物料行扩展字段2
     */
    @Schema(description = "BOM物料行扩展字段2")
    @TableField(value = "bom_material_extend_two")
    private String bomMaterialExtendTwo;

    /**
     * BOM物料行扩展字段3
     */
    @Schema(description = "BOM物料行扩展字段3")
    @TableField(value = "bom_material_extend_three")
    private String bomMaterialExtendThree;

    /**
     * BOM物料行扩展字段4
     */
    @Schema(description = "BOM物料行扩展字段4")
    @TableField(value = "bom_material_extend_four")
    private String bomMaterialExtendFour;

    /**
     * BOM物料行扩展字段5
     */
    @Schema(description = "BOM物料行扩展字段5")
    @TableField(value = "bom_material_extend_five")
    private String bomMaterialExtendFive;

    /**
     * BOM物料行扩展字段6
     */
    @Schema(description = "BOM物料行扩展字段6")
    @TableField(value = "bom_material_extend_six")
    private String bomMaterialExtendSix;

    /**
     * BOM物料行扩展字段7
     */
    @Schema(description = "BOM物料行扩展字段7")
    @TableField(value = "bom_material_extend_seven")
    private String bomMaterialExtendSeven;

    /**
     * BOM物料行扩展字段8
     */
    @Schema(description = "BOM物料行扩展字段8")
    @TableField(value = "bom_material_extend_eight")
    private String bomMaterialExtendEight;

    /**
     * BOM物料行扩展字段9
     */
    @Schema(description = "BOM物料行扩展字段9")
    @TableField(value = "bom_material_extend_nine")
    private String bomMaterialExtendNine;

    /**
     * BOM物料行扩展字段10
     */
    @Schema(description = "BOM物料行扩展字段10")
    @TableField(value = "bom_material_extend_ten")
    private String bomMaterialExtendTen;

}
