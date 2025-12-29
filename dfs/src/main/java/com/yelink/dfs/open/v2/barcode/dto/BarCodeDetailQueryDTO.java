package com.yelink.dfs.open.v2.barcode.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author AI Assistant
 * @description 批次详情查询DTO
 * @Date 2025-08-15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BarCodeDetailQueryDTO {

    /**
     * 条码号/标签号（优先使用）
     */
    @Schema(description = "条码号/标签号（优先使用）")
    private String barCode;

    /**
     * 批次ID（条码号为空时使用）
     */
    @Schema(description = "批次ID（条码号为空时使用）")
    private Integer barCodeId;

}
