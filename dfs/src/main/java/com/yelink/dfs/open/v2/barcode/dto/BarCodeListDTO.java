package com.yelink.dfs.open.v2.barcode.dto;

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
 * @description 批次批量操作包装类
 * @Date 2025-08-27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "批次批量操作请求")
public class BarCodeListDTO {

    /**
     * 批次列表
     */
    @Schema(description = "批次列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @Valid
    @NotEmpty(message = "批次列表不能为空")
    private List<BarCodeInsertOrUpdateDTO> barCodes;
}
