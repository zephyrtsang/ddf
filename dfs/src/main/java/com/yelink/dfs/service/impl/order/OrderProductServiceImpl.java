package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.order.OrderProductEntity;
import com.yelink.dfs.mapper.order.OrderProductMapper;
import com.yelink.dfs.service.order.OrderProductService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-04-08 17:07
 */
@Service
public class OrderProductServiceImpl extends ServiceImpl<OrderProductMapper, OrderProductEntity> implements OrderProductService {


    @Override
    public List<OrderProductEntity> getByOrderId(Integer id) {
        QueryWrapper<OrderProductEntity> qw = new QueryWrapper<>();
        qw.lambda().eq(OrderProductEntity::getOrderId, id);
        return list(qw);
    }
}
