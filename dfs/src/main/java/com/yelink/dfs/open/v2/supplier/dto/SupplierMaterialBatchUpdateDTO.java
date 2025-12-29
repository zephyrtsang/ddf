package com.yelink.dfs.open.v2.supplier.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author AI Assistant
 * @description 供应商物料批量更新DTO
 * @Date 2025-07-29
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SupplierMaterialBatchUpdateDTO {

    /**
     * 供应商物料更新列表
     */
    @Schema(description = "供应商物料更新列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "供应商物料更新列表不能为空")
    @Valid
    private List<SupplierMaterialUpdateItemDTO> materials;

    @Data
    @Builder
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SupplierMaterialUpdateItemDTO {

        /**
         * Id
         */
        @Schema(description = "供应商物料行id", hidden = true)
        private Integer id;

        /**
         * 供应商编码
         */
        @Schema(description = "供应商编码", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "供应商编码不能为空")
        private String supplierCode;

        /**
         * 物料编码
         */
        @Schema(description = "物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "物料编码不能为空")
        private String materialCode;

        /**
         * 状态(1-创建 2-生效 3-停用 4-废弃)
         */
        @Schema(description = "状态(1-创建 2-生效 3-停用 4-废弃)")
        private Integer state;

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
}
