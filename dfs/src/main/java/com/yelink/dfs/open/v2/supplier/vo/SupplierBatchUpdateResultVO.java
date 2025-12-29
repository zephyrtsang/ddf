package com.yelink.dfs.open.v2.supplier.vo;

import com.yelink.dfs.open.v2.common.vo.BaseBatchOperationResultVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author AI Assistant
 * @description 供应商档案批量更新结果VO
 * @Date 2025-07-29
 */
@Data
@ToString
@NoArgsConstructor
public class SupplierBatchUpdateResultVO extends BaseBatchOperationResultVO<SupplierBatchUpdateResultVO.SupplierBatchUpdateFailureVO> {

    @Data
    @ToString
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SupplierBatchUpdateFailureVO implements BaseBatchOperationResultVO.BatchOperationFailureItem {
        /**
         * 供应商编码
         */
        @Schema(description = "供应商编码")
        private String supplierCode;

        /**
         * 失败原因
         */
        @Schema(description = "失败原因")
        private String failureReason;

        /**
         * 错误类型（如：数据不存在, 参数校验错误, 业务逻辑错误等）
         */
        @Schema(description = "错误类型")
        private String errorType;

        @Override
        public String getIdentifier() {
            return supplierCode;
        }

        @Override
        public String getFailureReason() {
            return failureReason;
        }
    }

}
