package com.yelink.inner.listen.manager;

import com.yelink.dfscommon.entity.dfs.OrderPushDownRecordEntity;

import java.util.List;

/**
 * @description: 审批结果消息处理
 * @author: zhuangwq
 * @time: 2023/2/14
 */
public interface OrderPushDownMessageService {

    /**
     * 处理审批
     *
     * @param recordEntities
     */
    void deal(List<OrderPushDownRecordEntity> recordEntities);

}
