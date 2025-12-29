package com.yelink.dfs.open.v2.model.vo;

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
 * @description 班组同步结果VO
 * @Date 2025-08-19
 */
@Data
@ToString
@NoArgsConstructor
public class TeamSyncResultVO extends BaseBatchOperationResultVO<TeamSyncResultVO.TeamSyncFailureVO> {

    /**
     * 新增的班组编号列表
     */
    @Schema(description = "新增的班组编号列表")
    private List<String> insertedTeamCodes;

    /**
     * 更新的班组编号列表
     */
    @Schema(description = "更新的班组编号列表")
    private List<String> updatedTeamCodes;

    /**
     * 班组同步失败信息VO
     */
    @Data
    @ToString
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TeamSyncFailureVO implements BaseBatchOperationResultVO.BatchOperationFailureItem {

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
