package com.yelink.dfs.open.v2.customer.vo;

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
 * @description 客户档案同步结果VO
 * @Date 2025-07-25
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CustomerSyncResultVO extends BaseBatchOperationResultVO<CustomerSyncResultVO.CustomerSyncFailureVO> {

    /**
     * 新增的客户编码列表
     */
    @Schema(description = "新增的客户编码列表")
    private List<String> insertedCodes;

    /**
     * 更新的客户编码列表
     */
    @Schema(description = "更新的客户编码列表")
    private List<String> updatedCodes;

    @Data
    @ToString
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomerSyncFailureVO implements BaseBatchOperationResultVO.BatchOperationFailureItem {
        /**
         * 客户编码
         */
        @Schema(description = "客户编码")
        private String customerCode;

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
            return customerCode;
        }

        @Override
        public String getFailureReason() {
            return failureReason;
        }
    }

}
