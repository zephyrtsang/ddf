package com.yelink.dfs.service.common.config;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfscommon.dto.pushdown.strategy.PushDownWriteBackStrategyAddDTO;
import com.yelink.dfscommon.dto.pushdown.strategy.PushDownWriteBackStrategyEditDTO;
import com.yelink.dfscommon.entity.dfs.OrderPushDownWriteBackStrategyEntity;

/**
 * @author makejava
 */
public interface OrderPushDownWriteBackStrategyService extends IService<OrderPushDownWriteBackStrategyEntity> {


    /**
     * 添加
     * @param dto 入参
     */
    void add(PushDownWriteBackStrategyAddDTO dto);
    /**
     * 编辑
     * @param dto 入参
     */
    void edit(PushDownWriteBackStrategyEditDTO dto);
}

