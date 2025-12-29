package com.yelink.dfs.open.v2.bom.vo;

import com.yelink.dfs.open.v2.common.vo.BaseBatchOperationResultVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author AI Assistant
 * @description BOM批量删除结果VO
 * @Date 2025-08-26
 */
@Data
@ToString
@NoArgsConstructor
public class BomBatchDeleteResultVO extends BaseBatchOperationResultVO<BomBatchDeleteResultVO.BomBatchDeleteFailureVO> {

    /**
     * BOM批量删除失败信息VO
     */
    @Data
    @ToString
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BomBatchDeleteFailureVO implements BaseBatchOperationResultVO.BatchOperationFailureItem {

        /**
         * BOM编号
         */
        @Schema(description = "BOM编号")
        private String bomNum;

        /**
         * 失败原因
         */
        @Schema(description = "失败原因")
        private String failureReason;

        /**
         * 错误类型（如：数据不存在, 数据状态错误, 业务逻辑错误等）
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
            return bomNum;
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
