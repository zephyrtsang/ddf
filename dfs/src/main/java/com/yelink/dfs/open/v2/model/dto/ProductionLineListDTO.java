package com.yelink.dfs.open.v2.model.dto;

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
 * @description 制造单元批量操作包装类
 * @Date 2025-08-27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "制造单元批量操作请求")
public class ProductionLineListDTO {

    /**
     * 制造单元列表
     */
    @Schema(description = "制造单元列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @Valid
    @NotEmpty(message = "制造单元列表不能为空")
    private List<ProductionLineInsertOrUpdateDTO> productionLines;
}
