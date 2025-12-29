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
 * @description 客户物料同步结果VO
 * @Date 2025-07-28
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CustomerMaterialSyncResultVO extends BaseBatchOperationResultVO<CustomerMaterialSyncResultVO.CustomerMaterialSyncFailureVO> {

    /**
     * 新增的客户物料标识列表（客户编码-物料编码）
     */
    @Schema(description = "新增的客户物料标识列表")
    private List<String> insertedIdentifiers;

    /**
     * 更新的客户物料标识列表（客户编码-物料编码）
     */
    @Schema(description = "更新的客户物料标识列表")
    private List<String> updatedIdentifiers;

    @Data
    @ToString
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomerMaterialSyncFailureVO implements BaseBatchOperationResultVO.BatchOperationFailureItem {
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
         * 错误类型（如：参数校验错误, 业务逻辑错误等）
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
