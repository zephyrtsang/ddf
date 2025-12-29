package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.DeliveryOrderEntity;


/**
 * Service
 *
 * @author xiong
 * @Date 2021-04-06 21:00
 */
public interface DeliveryOrderService extends IService<DeliveryOrderEntity> {
    /**
     * 订单工单关联插入
     *
     * @param orderId
     * @param deliveryIds
     */
    void add(Integer orderId, String[] deliveryIds);
}
