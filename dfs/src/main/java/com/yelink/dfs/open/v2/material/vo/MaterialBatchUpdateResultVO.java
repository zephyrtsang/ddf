package com.yelink.dfs.open.v2.material.vo;

import com.yelink.dfs.open.v2.common.vo.BaseBatchOperationResultVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author AI Assistant
 * @description 物料批量更新结果VO
 * @Date 2025-07-23
 */
@Data
@ToString
@NoArgsConstructor
//@AllArgsConstructor
public class MaterialBatchUpdateResultVO extends BaseBatchOperationResultVO<MaterialBatchUpdateResultVO.MaterialBatchUpdateFailureVO> {

    @Data
    @ToString
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MaterialBatchUpdateFailureVO implements BaseBatchOperationResultVO.BatchOperationFailureItem {
        /**
         * 物料编码
         */
        @Schema(description = "物料编码")
        private String materialCode;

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
            return materialCode;
        }

        @Override
        public String getFailureReason() {
            return failureReason;
        }
    }

}
