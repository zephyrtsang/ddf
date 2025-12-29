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
 * @author AI Assistant
 * @description 物料类型同步结果VO
 * @Date 2025-07-24
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class MaterialTypeSyncResultVO extends BaseBatchOperationResultVO<MaterialTypeSyncResultVO.MaterialTypeSyncFailureVO> {

    /**
     * 新增的物料类型编码列表
     */
    @Schema(description = "新增的物料类型编码列表")
    private List<String> insertedCodes;

    /**
     * 更新的物料类型编码列表
     */
    @Schema(description = "更新的物料类型编码列表")
    private List<String> updatedCodes;

    @Data
    @ToString
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MaterialTypeSyncFailureVO implements BaseBatchOperationResultVO.BatchOperationFailureItem {
        /**
         * 物料类型编码
         */
        @Schema(description = "物料类型编码")
        private String materialTypeCode;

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
            return materialTypeCode;
        }

        @Override
        public String getFailureReason() {
            return failureReason;
        }
    }

}
