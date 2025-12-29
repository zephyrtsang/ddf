package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.order.DeliveryOrderEntity;
import com.yelink.dfs.mapper.order.DeliveryOrderMapper;
import com.yelink.dfs.service.order.DeliveryOrderService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author xiong
 * @Date 2021-04-06 20:59
 */
@Service
public class DeliveryOrderServiceImpl extends ServiceImpl<DeliveryOrderMapper, DeliveryOrderEntity> implements DeliveryOrderService {

    @Override
    public void add(Integer orderId, String[] deliveryIds) {
        List<DeliveryOrderEntity> list = Arrays.stream(deliveryIds)
                .filter(deliveryId -> !StringUtils.isBlank(deliveryId))
                .map(deliveryId -> DeliveryOrderEntity.builder()
                .orderId(orderId)
                .deliveryId(Integer.parseInt(deliveryId))
                .build()).collect(Collectors.toList());
        saveBatch(list);
    }
}
