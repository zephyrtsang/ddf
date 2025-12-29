package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.OrderProductEntity;

import java.util.List;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-04-08 17:07
 */
public interface OrderProductService extends IService<OrderProductEntity> {


    /**
     * 根据订单id查询产品列表
     *
     * @param id
     */
    List<OrderProductEntity> getByOrderId(Integer id);
}
