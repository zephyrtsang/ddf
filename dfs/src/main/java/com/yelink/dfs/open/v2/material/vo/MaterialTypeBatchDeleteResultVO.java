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
 * @description 物料类型批量删除结果VO
 * @Date 2025-07-24
 */
@Data
@ToString
@NoArgsConstructor
//@AllArgsConstructor
public class MaterialTypeBatchDeleteResultVO extends BaseBatchOperationResultVO<MaterialTypeBatchDeleteResultVO.MaterialTypeBatchDeleteFailureVO> {

    @Data
    @ToString
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MaterialTypeBatchDeleteFailureVO implements BaseBatchOperationResultVO.BatchOperationFailureItem {
        /**
         * 物料类型编码
         */
        @Schema(description = "物料类型编码")
        private String materialTypeCode;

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

        @Override
        public String getIdentifier() {
            return materialTypeCode;
        }

        @Override
        public String getFailureReason() {
            return failureReason;
        }
    }

}
