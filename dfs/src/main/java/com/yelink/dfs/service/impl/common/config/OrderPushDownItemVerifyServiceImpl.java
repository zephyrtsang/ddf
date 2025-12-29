package com.yelink.dfs.service.impl.common.config;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.mapper.common.config.OrderPushDownItemVerifyMapper;
import com.yelink.dfs.service.common.config.OrderPushDownItemVerifyService;
import com.yelink.dfscommon.entity.dfs.OrderPushDownItemVerifyEntity;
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
public class OrderPushDownItemVerifyServiceImpl extends ServiceImpl<OrderPushDownItemVerifyMapper, OrderPushDownItemVerifyEntity> implements OrderPushDownItemVerifyService {

    @Override
    public OrderPushDownItemVerifyEntity getByItemId(Integer itemId) {
        return lambdaQuery().eq(OrderPushDownItemVerifyEntity::getItemId, itemId).one();
    }

    @Override
    public List<OrderPushDownItemVerifyEntity> getByItemIds(Collection<Integer> itemIds) {
        if(CollUtil.isEmpty(itemIds)) {
            return Collections.emptyList();
        }
        return lambdaQuery().in(OrderPushDownItemVerifyEntity::getItemId, itemIds).list();
    }
}

