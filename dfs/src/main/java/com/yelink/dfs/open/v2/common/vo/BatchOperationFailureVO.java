package com.yelink.dfs.open.v2.common.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author AI Assistant
 * @description 批量操作失败项通用VO
 * @Date 2025-07-23
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class BatchOperationFailureVO implements BaseBatchOperationResultVO.BatchOperationFailureItem {

    /**
     * 失败的标识（如编码、ID等）
     */
    @Schema(description = "失败的标识（如编码、ID等）")
    private String identifier;

    /**
     * 失败原因
     */
    @Schema(description = "失败原因")
    private String failureReason;

    /**
     * 额外的错误详情（可选）
     */
    @Schema(description = "额外的错误详情（可选）")
    private String errorDetail;

    @Override
    public String getIdentifier() {
        return identifier;
    }

    @Override
    public String getFailureReason() {
        return failureReason;
    }

}
