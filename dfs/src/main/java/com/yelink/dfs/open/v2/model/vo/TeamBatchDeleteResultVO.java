package com.yelink.dfs.open.v2.model.vo;

import com.yelink.dfs.open.v2.common.vo.BaseBatchOperationResultVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author AI Assistant
 * @description 班组批量删除结果VO
 * @Date 2025-08-19
 */
@Data
@ToString
@NoArgsConstructor
public class TeamBatchDeleteResultVO extends BaseBatchOperationResultVO<TeamBatchDeleteResultVO.TeamBatchDeleteFailureVO> {

    /**
     * 班组批量删除失败信息VO
     */
    @Data
    @ToString
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TeamBatchDeleteFailureVO implements BaseBatchOperationResultVO.BatchOperationFailureItem {

        /**
         * 班组ID
         */
        @Schema(description = "班组ID")
        private Integer teamId;

        /**
         * 班组编号
         */
        @Schema(description = "班组编号")
        private String teamCode;

        /**
         * 失败原因
         */
        @Schema(description = "失败原因")
        private String failureReason;

        /**
         * 错误类型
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
            return teamCode;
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
