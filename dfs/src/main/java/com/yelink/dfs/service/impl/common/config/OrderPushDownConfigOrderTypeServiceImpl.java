package com.yelink.dfs.service.impl.common.config;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.mapper.common.config.OrderPushDownConfigOrderTypeMapper;
import com.yelink.dfs.service.common.config.OrderPushDownConfigOrderTypeService;
import com.yelink.dfscommon.entity.dfs.OrderPushDownConfigOrderTypeEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 下推配置与单据类型关联表ServiceImpl
 *
 * @author idea
 */
@Slf4j
@Service
public class OrderPushDownConfigOrderTypeServiceImpl
        extends ServiceImpl<OrderPushDownConfigOrderTypeMapper, OrderPushDownConfigOrderTypeEntity>
        implements OrderPushDownConfigOrderTypeService {

    @Override
    public List<OrderPushDownConfigOrderTypeEntity> getByConfigFullPathCode(String configFullPathCode) {
        return lambdaQuery()
                .eq(OrderPushDownConfigOrderTypeEntity::getConfigFullPathCode, configFullPathCode)
                .list();
    }

    @Override
    public List<OrderPushDownConfigOrderTypeEntity> getByConfigFullPathCodes(List<String> configFullPathCodes) {
        if (CollUtil.isEmpty(configFullPathCodes)) {
            return Collections.emptyList();
        }
        return lambdaQuery()
                .in(OrderPushDownConfigOrderTypeEntity::getConfigFullPathCode, configFullPathCodes)
                .list();
    }

    @Override
    public void syncOrderType(String configFullPathCode, String businessTypeCode, String orderTypeCode) {
        // 检查是否已存在
        boolean exists = lambdaQuery()
                .eq(OrderPushDownConfigOrderTypeEntity::getConfigFullPathCode, configFullPathCode)
                .eq(OrderPushDownConfigOrderTypeEntity::getBusinessTypeCode, businessTypeCode)
                .eq(OrderPushDownConfigOrderTypeEntity::getOrderTypeCode, orderTypeCode)
                .exists();

        if (!exists) {
            OrderPushDownConfigOrderTypeEntity entity = OrderPushDownConfigOrderTypeEntity.builder()
                    .configFullPathCode(configFullPathCode)
                    .businessTypeCode(businessTypeCode)
                    .orderTypeCode(orderTypeCode)
                    .build();
            this.save(entity);
        }
    }

    @Override
    public void deleteByOrderType(String businessTypeCode, String orderTypeCode) {
        lambdaUpdate()
                .eq(OrderPushDownConfigOrderTypeEntity::getBusinessTypeCode, businessTypeCode)
                .eq(OrderPushDownConfigOrderTypeEntity::getOrderTypeCode, orderTypeCode)
                .remove();
    }
}

