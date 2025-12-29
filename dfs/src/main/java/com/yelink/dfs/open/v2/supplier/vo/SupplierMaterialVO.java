package com.yelink.dfs.open.v2.supplier.vo;

import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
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
public class SupplierMaterialVO {

    @Schema(description = "供应商id")
    private Integer id;

    @Schema(description = "供应商id")
    private Integer supplierId;

    @Schema(description = "供应商编号")
    private String supplierCode;

    @Schema(description = "物料id")
    private Integer materialId;

    @Schema(description = "供应商物料编码")
    private String supplierMaterialCode;

    @Schema(description = "供应商物料名称")
    private String supplierMaterialName;

    @Schema(description = "供应商物料规格")
    private String supplierMaterialStandard;

    @Schema(description = "供应商物料状态，1-创建 2-生效 3-停用 4-废弃")
    private Integer state;

    @Schema(description = "物料相关字段")
    private MaterialFieldVO materialFields;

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
