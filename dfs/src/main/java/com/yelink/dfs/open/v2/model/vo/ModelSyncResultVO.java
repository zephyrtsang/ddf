package com.yelink.dfs.open.v2.model.vo;

import com.yelink.dfs.open.v2.common.vo.BaseBatchOperationResultVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 工厂模型类型同步结果VO
 */
@Data
@ToString
@NoArgsConstructor
public class ModelSyncResultVO extends BaseBatchOperationResultVO<ModelSyncResultVO.ModelSyncFailureVO> {

    // 添加构造函数
    public ModelSyncResultVO(List<String> insertedCodes,
                             List<String> updatedCodes,
                             List<ModelSyncFailureVO> failedItems,
                             Integer totalCount,
                             Integer successCount,
                             Integer failedCount) {
        // 调用父类构造函数
        super(new ArrayList<>(), failedItems, totalCount, successCount, failedCount);
        this.insertedCodes = insertedCodes;
        this.updatedCodes = updatedCodes;
    }


    /**
     * 新增的模型编码列表
     */
    @Schema(description = "新增的模型编码列表")
    private List<String> insertedCodes;

    /**
     * 更新的模型编码列表
     */
    @Schema(description = "更新的模型编码列表")
    private List<String> updatedCodes;

    @Data
    @ToString
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ModelSyncFailureVO implements BaseBatchOperationResultVO.BatchOperationFailureItem {
        /**
         * 模型编码
         */
        @Schema(description = "模型编码")
        private String modelCode;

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
            return modelCode;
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