package com.yelink.dfs.open.v2.supplier.dto;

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
 * @description 供应商物料批量删除DTO
 * @Date 2025-07-29
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SupplierMaterialBatchDeleteDTO {

    /**
     * 供应商物料删除列表
     */
    @Schema(description = "供应商物料删除列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "供应商物料删除列表不能为空")
    @Valid
    private List<SupplierMaterialDeleteItemDTO> materials;

    @Data
    @Builder
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SupplierMaterialDeleteItemDTO {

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
    }
}
