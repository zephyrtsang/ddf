package com.yelink.dfs.entity.barcode.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuang
 * @date 2022/6/21 15:26
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SplitBatchDTO {

    /**
     * 批次号
     */
    @Schema(description = "批次号")
    private String barCode;

    /**
     * 数量
     */
    @Schema(description = "数量")
    private Double count;

    /**
     * 批次所处位置（库内/库外）
     */
    @Schema(description = "批次所处位置（库内/库外）")
    private String position;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;
}
