package com.yelink.dfs.open.v2.shift.vo;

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
 * @description 班次同步结果VO
 * @Date 2025-08-18
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ShiftSyncResultVO extends BaseBatchOperationResultVO<ShiftSyncResultVO.ShiftSyncFailureVO> {

    /**
     * 新增的班次类型列表
     */
    @Schema(description = "新增的班次类型列表")
    private List<String> insertedShiftTypes;

    /**
     * 更新的班次类型列表
     */
    @Schema(description = "更新的班次类型列表")
    private List<String> updatedShiftTypes;

    @Data
    @ToString
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShiftSyncFailureVO implements BaseBatchOperationResultVO.BatchOperationFailureItem {
        /**
         * 班次类型
         */
        @Schema(description = "班次类型")
        private String shiftType;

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

        /**
         * 错误码
         */
        @Schema(description = "错误码")
        private String errorCode;

        @Override
        public String getIdentifier() {
            return shiftType;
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
