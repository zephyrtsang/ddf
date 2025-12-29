package com.yelink.dfs.open.v2.customer.vo;

import com.yelink.dfs.open.v2.common.vo.BaseBatchOperationResultVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author AI Assistant
 * @description 客户物料批量操作结果VO
 * @Date 2025-07-25
 */
@Data
@ToString
@NoArgsConstructor
public class CustomerMaterialBatchOperationResultVO extends BaseBatchOperationResultVO<CustomerMaterialBatchOperationResultVO.CustomerMaterialBatchOperationFailureVO> {

    @Data
    @ToString
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomerMaterialBatchOperationFailureVO implements BaseBatchOperationResultVO.BatchOperationFailureItem {

        /**
         * 客户编码
         */
        @Schema(description = "客户编码")
        private String customerCode;

        /**
         * 物料编码
         */
        @Schema(description = "物料编码")
        private String materialCode;

        /**
         * 客户物料编码
         */
        @Schema(description = "客户物料编码")
        private String customerMaterialCode;

        /**
         * 客户物料名称
         */
        @Schema(description = "客户物料名称")
        private String customerMaterialName;

        /**
         * 失败原因
         */
        @Schema(description = "失败原因")
        private String failureReason;

        /**
         * 错误类型
         */
        @Schema(description = "错误类型")
        private String errorType;

        @Override
        public String getIdentifier() {
            return customerCode + "-" + materialCode;
        }

        @Override
        public String getFailureReason() {
            return failureReason;
        }
    }
}
