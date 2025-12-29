package com.yelink.dfs.service.impl.common.config;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.mapper.common.config.OrderPushDownWriteBackStrategyMapper;
import com.yelink.dfs.service.common.config.OrderPushDownWriteBackStrategyService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.pushdown.strategy.PushDownWriteBackStrategyAddDTO;
import com.yelink.dfscommon.dto.pushdown.strategy.PushDownWriteBackStrategyEditDTO;
import com.yelink.dfscommon.entity.dfs.OrderPushDownWriteBackStrategyEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Date;

/**
 * @author shiqidi
 */
@Slf4j
@Service
public class OrderPushDownWriteBackStrategyServiceImpl extends ServiceImpl<OrderPushDownWriteBackStrategyMapper, OrderPushDownWriteBackStrategyEntity> implements OrderPushDownWriteBackStrategyService {

    @Resource
    private UserAuthenService authService;
    @Override
    public void add(PushDownWriteBackStrategyAddDTO dto) {
        OrderPushDownWriteBackStrategyEntity e = OrderPushDownWriteBackStrategyEntity.builder()
                .name(dto.getName())
                .url(dto.getUrl())
                .description(dto.getDescription())
                .isInner(false)
                .createBy(authService.getUsername())
                .createTime(new Date())
                .build();
        this.save(e);
    }

    @Override
    public void edit(PushDownWriteBackStrategyEditDTO dto) {
        OrderPushDownWriteBackStrategyEntity e = this.getById(dto.getId());
        if(e == null) {
            throw new ResponseException("找不到该策略");
        }
        lambdaUpdate()
                .set(OrderPushDownWriteBackStrategyEntity::getName, dto.getName())
                .set(OrderPushDownWriteBackStrategyEntity::getUrl, dto.getUrl())
                .set(OrderPushDownWriteBackStrategyEntity::getDescription, dto.getDescription())
                .set(OrderPushDownWriteBackStrategyEntity::getUpdateBy, authService.getUsername())
                .set(OrderPushDownWriteBackStrategyEntity::getUpdateTime, new Date())
                .eq(OrderPushDownWriteBackStrategyEntity::getId, dto.getId())
                .update();

    }
}

