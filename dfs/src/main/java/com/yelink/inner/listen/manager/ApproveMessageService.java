package com.yelink.inner.listen.manager;

import com.yelink.dfs.entity.approve.config.ApproveRecordEntity;

/**
 * @description: 审批结果消息处理
 * @author: zhuangwq
 * @time: 2023/2/14
 */
public interface ApproveMessageService {

    /**
     * 处理审批
     *
     * @param recordEntity
     */
    void dealApprove(ApproveRecordEntity recordEntity);

}
