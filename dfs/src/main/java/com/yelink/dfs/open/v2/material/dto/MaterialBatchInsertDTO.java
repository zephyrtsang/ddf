package com.yelink.dfs.open.v2.material.dto;

import com.yelink.dfs.open.v1.material.dto.UpdateInsertMaterialDTO;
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
 * @description 物料批量新增DTO
 * @Date 2025-07-23
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialBatchInsertDTO {

    /**
     * 物料列表
     */
    @Schema(description = "物料列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "物料列表不能为空")
    @Valid
    private List<UpdateInsertMaterialDTO> materials;

}
