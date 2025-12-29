package com.yelink.dfs.open.v2.material.vo;

import com.yelink.dfs.open.v2.common.vo.BaseBatchOperationResultVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuang
 * @description 物料同步结果VO
 * @Date 2025-07-23
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class MaterialSyncResultVO extends BaseBatchOperationResultVO<MaterialSyncResultVO.MaterialSyncFailureVO> {

    /**
     * 新增的物料编码列表
     */
    @Schema(description = "新增的物料编码列表")
    private List<String> insertedCodes;

    /**
     * 更新的物料编码列表
     */
    @Schema(description = "更新的物料编码列表")
    private List<String> updatedCodes;

    @Data
    @ToString
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MaterialSyncFailureVO implements BaseBatchOperationResultVO.BatchOperationFailureItem {
        /**
         * 物料编码
         */
        @Schema(description = "物料编码")
        private String materialCode;

        /**
         * 失败原因
         */
        @Schema(description = "失败原因")
        private String failureReason;

        /**
         * 错误类型（如：参数校验错误, 业务逻辑错误等）
         */
        @Schema(description = "错误类型")
        private String errorType;

        @Override
        public String getIdentifier() {
            return materialCode;
        }

        @Override
        public String getFailureReason() {
            return failureReason;
        }
    }

}
