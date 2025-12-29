package com.yelink.dfs.open.v2.barcode.vo;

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
 * @description 批次同步结果VO
 * @Date 2025-08-15
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class BarCodeSyncResultVO extends BaseBatchOperationResultVO<BarCodeSyncResultVO.BarCodeSyncFailureVO> {

    /**
     * 新增的批次号列表
     */
    @Schema(description = "新增的批次号列表")
    private List<String> insertedCodes;

    /**
     * 更新的批次号列表
     */
    @Schema(description = "更新的批次号列表")
    private List<String> updatedCodes;

    @Data
    @ToString
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BarCodeSyncFailureVO implements BaseBatchOperationResultVO.BatchOperationFailureItem {
        /**
         * 条码号/标签号
         */
        @Schema(description = "条码号/标签号")
        private String barCode;

        /**
         * 失败原因
         */
        @Schema(description = "失败原因")
        private String failureReason;

        /**
         * 错误类型（如：数据重复, 参数校验错误, 业务逻辑错误等）
         */
        @Schema(description = "错误类型")
        private String errorType;

        /**
         * 错误码
         */
        @Schema(description = "错误码")
        private String errorCode;

        @Override
        public String getIdentifier() {
            return barCode;
        }

        @Override
        public String getFailureReason() {
            return failureReason;
        }

        @Override
        public String getErrorCode() {
            return errorCode;
        }

        @Override
        public void setFailureReason(String failureReason) {
            this.failureReason = failureReason;
        }

        @Override
        public void setErrorCode(String errorCode) {
            this.errorCode = errorCode;
        }
    }

}
