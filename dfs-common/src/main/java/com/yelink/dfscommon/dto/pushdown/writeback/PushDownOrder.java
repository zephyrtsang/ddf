package com.yelink.dfscommon.dto.pushdown.writeback;

import com.yelink.dfscommon.constant.dfs.pushdown.PushDownOrderStateEnum;

/**
 * @author idea
 */
public interface PushDownOrder {

    /**
     * 获取到下推单据状态
     * @return 下推单据状态
     */
    PushDownOrderStateEnum calPushDownOrderState();
}
