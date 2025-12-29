package com.yelink.dfs.open.v2.supplier.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author AI Assistant
 * @description 供应商物料详情VO
 * @Date 2025-07-29
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SupplierMaterialDetailVO {

    /**
     * id
     */
    @Schema(description = "id")
    private Integer id;

    /**
     * 供应商编码
     */
    @Schema(description = "供应商编码")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称")
    private String supplierName;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;

    /**
     * 物料规格
     */
    @Schema(description = "物料规格")
    private String materialStandard;

    /**
     * 状态(1-创建 2-生效 3-停用 4-废弃)
     */
    @Schema(description = "状态(1-创建 2-生效 3-停用 4-废弃)")
    private Integer state;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    private String stateName;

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
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 扩展字段1
     */
    @Schema(description = "扩展字段1")
    private String supplierMaterialExtendFieldOne;

    /**
     * 扩展字段2
     */
    @Schema(description = "扩展字段2")
    private String supplierMaterialExtendFieldTwo;

    /**
     * 扩展字段3
     */
    @Schema(description = "扩展字段3")
    private String supplierMaterialExtendFieldThree;

    /**
     * 扩展字段4
     */
    @Schema(description = "扩展字段4")
    private String supplierMaterialExtendFieldFour;

    /**
     * 扩展字段5
     */
    @Schema(description = "扩展字段5")
    private String supplierMaterialExtendFieldFive;

    /**
     * 扩展字段6
     */
    @Schema(description = "扩展字段6")
    private String supplierMaterialExtendFieldSix;

    /**
     * 扩展字段7
     */
    @Schema(description = "扩展字段7")
    private String supplierMaterialExtendFieldSeven;

    /**
     * 扩展字段8
     */
    @Schema(description = "扩展字段8")
    private String supplierMaterialExtendFieldEight;

    /**
     * 扩展字段9
     */
    @Schema(description = "扩展字段9")
    private String supplierMaterialExtendFieldNine;

    /**
     * 扩展字段10
     */
    @Schema(description = "扩展字段10")
    private String supplierMaterialExtendFieldTen;
}
