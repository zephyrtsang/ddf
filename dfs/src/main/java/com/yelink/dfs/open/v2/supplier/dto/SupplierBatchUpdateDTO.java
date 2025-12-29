package com.yelink.dfs.open.v2.supplier.dto;

import com.yelink.dfs.open.v1.supplier.dto.SupplierInsertOrUpdateDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author AI Assistant
 * @description 供应商档案批量更新DTO
 * @Date 2025-07-29
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SupplierBatchUpdateDTO {

    /**
     * 供应商档案列表
     */
    @Schema(description = "供应商档案列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "供应商档案列表不能为空")
    @Valid
    private List<SupplierInsertOrUpdateDTO> suppliers;

}
