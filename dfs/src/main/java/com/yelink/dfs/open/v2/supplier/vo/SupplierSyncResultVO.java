package com.yelink.dfs.open.v2.supplier.vo;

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
 * @description 供应商档案同步结果VO
 * @Date 2025-07-29
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class SupplierSyncResultVO extends BaseBatchOperationResultVO<SupplierSyncResultVO.SupplierSyncFailureVO> {

    /**
     * 新增的供应商编码列表
     */
    @Schema(description = "新增的供应商编码列表")
    private List<String> insertedCodes;

    /**
     * 更新的供应商编码列表
     */
    @Schema(description = "更新的供应商编码列表")
    private List<String> updatedCodes;

    @Data
    @ToString
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SupplierSyncFailureVO implements BaseBatchOperationResultVO.BatchOperationFailureItem {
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
         * 错误类型（如：数据重复, 参数校验错误, 业务逻辑错误等）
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
