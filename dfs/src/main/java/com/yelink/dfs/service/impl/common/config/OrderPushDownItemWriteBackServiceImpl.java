package com.yelink.dfs.service.impl.common.config;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.mapper.common.config.OrderPushDownItemWriteBackMapper;
import com.yelink.dfs.service.common.config.OrderPushDownItemWriteBackService;
import com.yelink.dfscommon.entity.dfs.OrderPushDownItemWriteBackEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * @author shiqidi
 */
@Slf4j
@Service
public class OrderPushDownItemWriteBackServiceImpl extends ServiceImpl<OrderPushDownItemWriteBackMapper, OrderPushDownItemWriteBackEntity> implements OrderPushDownItemWriteBackService {

    @Override
    public OrderPushDownItemWriteBackEntity getByItemId(Integer itemId) {
        return lambdaQuery().eq(OrderPushDownItemWriteBackEntity::getItemId, itemId).one();
    }

    @Override
    public List<OrderPushDownItemWriteBackEntity> getByItemIds(Collection<Integer> itemIds) {
        if(CollUtil.isEmpty(itemIds)) {
            return Collections.emptyList();
        }
        return lambdaQuery().in(OrderPushDownItemWriteBackEntity::getItemId, itemIds).list();
    }
}

