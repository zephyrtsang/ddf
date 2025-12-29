package com.yelink.dfs.open.v2.supplier.dto;

import com.yelink.dfs.open.v1.supplier.dto.MaterialUpdateInsertDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author AI Assistant
 * @description 供应商物料批量操作包装类
 * @Date 2025-08-27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "供应商物料批量操作请求")
public class SupplierMaterialListDTO {

    /**
     * 供应商物料列表
     */
    @Schema(description = "供应商物料列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @Valid
    @NotEmpty(message = "供应商物料列表不能为空")
    private List<MaterialUpdateInsertDTO> materials;
}
