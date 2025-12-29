package com.yelink.dfs.open.v2.common.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuang
 * @description 批量操作结果基础VO
 * @Date 2025-07-23
 */
@Data
@ToString
@NoArgsConstructor
public abstract class BaseBatchOperationResultVO<T> {

    // 添加全参构造函数
    public BaseBatchOperationResultVO(List<String> successCodes,
                                      List<T> failedItems,
                                      Integer totalCount,
                                      Integer successCount,
                                      Integer failedCount) {
        this.successCodes = successCodes;
        this.failedItems = failedItems;
        this.totalCount = totalCount;
        this.successCount = successCount;
        this.failedCount = failedCount;
    }

    /**
     * 成功的标识列表
     */
    @Schema(description = "成功的标识列表")
    private List<String> successCodes;

    /**
     * 失败的详细信息列表
     */
    @Schema(description = "失败的详细信息列表")
    private List<T> failedItems;

    /**
     * 总数量
     */
    @Schema(description = "总数量")
    private Integer totalCount;

    /**
     * 成功数量
     */
    @Schema(description = "成功数量")
    private Integer successCount;

    /**
     * 失败数量
     */
    @Schema(description = "失败数量")
    private Integer failedCount;

    /**
     * 批量操作失败项基础接口
     */
    public interface BatchOperationFailureItem {
        /**
         * 获取失败的标识（如编码、ID等）
         * @return 失败的标识
         */
        String getIdentifier();

        /**
         * 获取失败原因
         * @return 失败原因
         */
        String getFailureReason();

        /**
         * 获取错误码
         * @return 错误码
         */
        default String getErrorCode() {
            return null;
        }

        /**
         * 设置失败原因
         * @param failureReason 失败原因
         */
        default void setFailureReason(String failureReason) {
            // 默认实现为空，子类可以重写
        }

        /**
         * 设置错误码
         * @param errorCode 错误码
         */
        default void setErrorCode(String errorCode) {
            // 默认实现为空，子类可以重写
        }
    }

}
