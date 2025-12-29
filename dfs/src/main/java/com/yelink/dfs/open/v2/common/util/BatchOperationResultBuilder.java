package com.yelink.dfs.open.v2.common.util;

import com.yelink.dfs.open.v2.common.vo.BaseBatchOperationResultVO;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * @author zhuang
 * @description 批量操作结果构建工具类
 * @Date 2025-07-23
 */
public class BatchOperationResultBuilder<T extends BaseBatchOperationResultVO.BatchOperationFailureItem> {

    private final List<String> successCodes = new ArrayList<>();
    private final List<T> failedItems = new ArrayList<>();

    /**
     * 添加成功项
     */
    public BatchOperationResultBuilder<T> addSuccess(String code) {
        successCodes.add(code);
        return this;
    }

    /**
     * 添加失败项
     */
    public BatchOperationResultBuilder<T> addFailure(T failureItem) {
        failedItems.add(failureItem);
        return this;
    }

    /**
     * 构建结果
     */
    public <R extends BaseBatchOperationResultVO<T>> R build(Function<BatchOperationResultBuilder<T>, R> builderFunction) {
        return builderFunction.apply(this);
    }

    /**
     * 获取成功列表
     */
    public List<String> getSuccessCodes() {
        return new ArrayList<>(successCodes);
    }

    /**
     * 获取失败列表
     */
    public List<T> getFailedItems() {
        return new ArrayList<>(failedItems);
    }

    /**
     * 获取总数量
     */
    public Integer getTotalCount() {
        return successCodes.size() + failedItems.size();
    }

    /**
     * 获取成功数量
     */
    public Integer getSuccessCount() {
        return successCodes.size();
    }

    /**
     * 获取失败数量
     */
    public Integer getFailedCount() {
        return failedItems.size();
    }

    /**
     * 创建新的构建器实例
     */
    public static <T extends BaseBatchOperationResultVO.BatchOperationFailureItem> BatchOperationResultBuilder<T> create() {
        return new BatchOperationResultBuilder<>();
    }

    /**
     * 构建通用的批量操作结果
     * 简化版本，直接返回构建好的结果
     */
    public <R extends BaseBatchOperationResultVO<T>> R buildResult(
            java.util.function.Function<BatchOperationResultBuilder<T>, R> builderFunction) {
        return builderFunction.apply(this);
    }

}
