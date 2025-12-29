package com.yelink.dfscommon.entity.dfs.supplier;


import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yejiarun
 * @date 2021/8/4 19:26
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SupplierMaterialSelectDTO extends BaseSortPageDTO {

    /**
     * 供应商物料编号
     */
    private String supplierMaterialCode;

    /**
     * 供应商物料名称
     */
    private String supplierMaterialName;

    /**
     * 状态
     */
    private String states;

    /**
     * 物料id
     */
    private Integer materialId;

    /**
     * 物料编码
     */
    private String materialCode;

    /**
     * 供应商id
     */
    private Integer supplierId;

    /**
     * 供应商id
     */
    private String supplierIdOfName;

    /**
     * 供应商id
     */
    private String supplierIdOfCode;

    /**
     * 供应商code
     */
    private String supplierCode;

    /**
     * 供应类别
     */
    private String supplierCategory;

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
