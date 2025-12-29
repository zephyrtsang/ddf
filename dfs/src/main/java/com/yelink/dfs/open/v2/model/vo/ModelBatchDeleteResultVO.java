package com.yelink.dfs.open.v2.model.vo;

import com.yelink.dfs.open.v2.common.vo.BaseBatchOperationResultVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.List;

/**
 * 工厂模型批量删除结果VO
 */
@Data
@ToString
@NoArgsConstructor
public class ModelBatchDeleteResultVO extends BaseBatchOperationResultVO<ModelBatchDeleteResultVO.ModelBatchDeleteFailureVO> {

    // 添加构造函数调用父类
    public ModelBatchDeleteResultVO(List<String> successCodes,
                                    List<ModelBatchDeleteFailureVO> failedItems,
                                    Integer totalCount, Integer successCount, Integer failedCount) {
        super(successCodes, failedItems, totalCount, successCount, failedCount);
    }


    @Data
    @ToString
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ModelBatchDeleteFailureVO implements BaseBatchOperationResultVO.BatchOperationFailureItem {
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
         * 错误类型（如：数据不存在, 数据状态错误, 业务逻辑错误等）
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