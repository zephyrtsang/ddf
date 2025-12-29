package com.yelink.dfs.open.v2.supplier.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author AI Assistant
 * @description 供应商档案批量删除DTO
 * @Date 2025-07-29
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SupplierDeleteDTO {

    /**
     * 供应商编码列表
     */
    @Schema(description = "供应商编码列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "供应商编码列表不能为空")
    private List<String> supplierCodes;

}
