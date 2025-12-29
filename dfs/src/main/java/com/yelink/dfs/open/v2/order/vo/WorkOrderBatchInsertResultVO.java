package com.yelink.dfs.open.v2.order.vo;

import com.yelink.dfs.open.v2.common.vo.BaseBatchOperationResultVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author AI Assistant
 * @description 生产工单批量新增结果VO
 * @Date 2025-08-15
 */
@Data
@ToString
@NoArgsConstructor
public class WorkOrderBatchInsertResultVO extends BaseBatchOperationResultVO<WorkOrderBatchInsertResultVO.WorkOrderBatchInsertFailureVO> {

    @Data
    @ToString
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WorkOrderBatchInsertFailureVO implements BaseBatchOperationResultVO.BatchOperationFailureItem {
        /**
         * 工单号
         */
        @Schema(description = "工单号")
        private String workOrderNumber;

        /**
         * 失败原因
         */
        @Schema(description = "失败原因")
        private String failureReason;

        /**
         * 错误类型（如：数据已存在, 参数校验错误, 业务逻辑错误等）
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
            return workOrderNumber;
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
