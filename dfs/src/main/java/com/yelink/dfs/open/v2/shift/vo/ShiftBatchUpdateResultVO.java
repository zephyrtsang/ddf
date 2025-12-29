package com.yelink.dfs.open.v2.shift.vo;

import com.yelink.dfs.open.v2.common.vo.BaseBatchOperationResultVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author AI Assistant
 * @description 班次批量更新结果VO
 * @Date 2025-08-18
 */
@Data
@ToString
@NoArgsConstructor
public class ShiftBatchUpdateResultVO extends BaseBatchOperationResultVO<ShiftBatchUpdateResultVO.ShiftBatchUpdateFailureVO> {

    @Data
    @ToString
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShiftBatchUpdateFailureVO implements BaseBatchOperationResultVO.BatchOperationFailureItem {
        /**
         * 班次类型
         */
        @Schema(description = "班次类型")
        private String shiftType;

        /**
         * 班次ID
         */
        @Schema(description = "班次ID")
        private Integer shiftId;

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

        /**
         * 错误码
         */
        @Schema(description = "错误码")
        private String errorCode;

        @Override
        public String getIdentifier() {
            return shiftType != null ? shiftType : (shiftId != null ? shiftId.toString() : "未知");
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
