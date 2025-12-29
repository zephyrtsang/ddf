package com.yelink.dfs.open.v1.supplier.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/7/18
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialUpdateInsertDTO {

    /**
     * 供应商编号
     */
    @Schema(description = "供应商编号")
    private String supplierCode;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * ERP关联物料行id
     */
    @Schema(description = "ERP关联物料行id")
    private String externalMaterialId;

    /**
     * 供应商物料编码
     */
    @Schema(description = "供应商物料编码")
    private String supplierMaterialCode;

    /**
     * 供应商物料名称
     */
    @Schema(description = "供应商物料名称")
    private String supplierMaterialName;

    /**
     * 供应商物料规格
     */
    @Schema(description = "供应商物料规格")
    private String supplierMaterialStandard;

    /**
     * 状态
     */
    @Schema(description = "state")
    private Integer state;

    @Schema(description = "扩展字段1")
    private String supplierMaterialExtendFieldOne;
    @Schema(description = "扩展字段2")
    private String supplierMaterialExtendFieldTwo;
    @Schema(description = "扩展字段3")
    private String supplierMaterialExtendFieldThree;
    @Schema(description = "扩展字段4")
    private String supplierMaterialExtendFieldFour;
    @Schema(description = "扩展字段5")
    private String supplierMaterialExtendFieldFive;
    @Schema(description = "扩展字段6")
    private String supplierMaterialExtendFieldSix;
    @Schema(description = "扩展字段7")
    private String supplierMaterialExtendFieldSeven;
    @Schema(description = "扩展字段8")
    private String supplierMaterialExtendFieldEight;
    @Schema(description = "扩展字段9")
    private String supplierMaterialExtendFieldNine;
    @Schema(description = "扩展字段10")
    private String supplierMaterialExtendFieldTen;
}
