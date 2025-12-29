package com.yelink.dfs.open.v2.supplier.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author AI Assistant
 * @description 供应商档案详情查询DTO
 * @Date 2025-07-29
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class SupplierDetailQueryDTO {

    /**
     * 供应商编码
     */
    @Schema(description = "供应商编码(优先级比供应商id高)")
    private String supplierCode;

    /**
     * 供应商id
     */
    @Schema(description = "供应商id")
    private Integer supplierId;

}
