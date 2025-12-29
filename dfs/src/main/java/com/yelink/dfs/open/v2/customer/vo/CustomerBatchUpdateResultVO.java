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
 * @description 客户档案批量更新结果VO
 * @Date 2025-07-25
 */
@Data
@ToString
@NoArgsConstructor
//@AllArgsConstructor
public class CustomerBatchUpdateResultVO extends BaseBatchOperationResultVO<CustomerBatchUpdateResultVO.CustomerBatchUpdateFailureVO> {

    @Data
    @ToString
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomerBatchUpdateFailureVO implements BaseBatchOperationResultVO.BatchOperationFailureItem {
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
         * 错误类型（如：数据不存在, 参数校验错误, 业务逻辑错误等）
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
