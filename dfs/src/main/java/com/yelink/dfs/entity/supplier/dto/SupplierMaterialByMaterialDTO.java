package com.yelink.dfs.entity.supplier.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-04-07 15:26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SupplierMaterialByMaterialDTO {

    /**
     * 物料id
     */
    private Integer materialId;

    /**
     * 供应商物料列表
     */
    private List<SupplierMaterialDTO> supplierMaterials;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SupplierMaterialDTO {
        /**
         * 供应商id
         */
        private Integer supplierId;
        /**
         * 供应商编号
         */
        private String supplierCode;

        /**
         * 供应商物料编码
         */
        private String supplierMaterialCode;

        /**
         * 供应商物料名称
         */
        private String supplierMaterialName;

        /**
         * 供应商物料规格
         */
        private String supplierMaterialStandard;

        /**
         * 供应商物料状态
         */
        private Integer state;
    }

}
