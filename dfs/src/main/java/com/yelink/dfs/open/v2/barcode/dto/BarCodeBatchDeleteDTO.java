package com.yelink.dfs.open.v2.barcode.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-08-05 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BarCodeBatchDeleteDTO {

    /**
     * 批次号
     */
    @Schema(description = "批次号", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> barCodes;

}
