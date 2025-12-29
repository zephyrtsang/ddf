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
 * @description 供应商物料同步结果VO
 * @Date 2025-07-29
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class SupplierMaterialSyncResultVO extends BaseBatchOperationResultVO<SupplierMaterialSyncResultVO.SupplierMaterialSyncFailureVO> {

    /**
     * 新增的供应商物料标识列表（供应商编码-物料编码）
     */
    @Schema(description = "新增的供应商物料标识列表")
    private List<String> insertedIdentifiers;

    /**
     * 更新的供应商物料标识列表（供应商编码-物料编码）
     */
    @Schema(description = "更新的供应商物料标识列表")
    private List<String> updatedIdentifiers;

    @Data
    @ToString
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SupplierMaterialSyncFailureVO implements BaseBatchOperationResultVO.BatchOperationFailureItem {

        /**
         * 供应商编码
         */
        @Schema(description = "供应商编码")
        private String supplierCode;

        /**
         * 物料编码
         */
        @Schema(description = "物料编码")
        private String materialCode;

        /**
         * 供应商物料编码
         */
        @Schema(description = "供应商物料编码")
        private String supplierMaterialCode;

        /**
         * 供应商物料名称
         */
        @Schema(description = "供应商物料名称")
        private String supplierMaterialName;

        /**
         * 失败原因
         */
        @Schema(description = "失败原因")
        private String failureReason;

        /**
         * 错误码
         */
        @Schema(description = "错误码")
        private String errorCode;

        @Override
        public String getIdentifier() {
            return supplierCode + "-" + materialCode;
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
