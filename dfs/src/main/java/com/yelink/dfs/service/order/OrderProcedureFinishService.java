package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfscommon.entity.ams.OrderProcedureFinishEntity;

import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author Chensn
 * @Date 2022-04-28 21:00
 */
public interface OrderProcedureFinishService extends IService<OrderProcedureFinishEntity> {

    /**
     * 获取序列号
     *
     * @param productOrderNumbers
     * @return
     */
    Map<String, Double> getYieldByProductOrders(List<String> productOrderNumbers);

    /**
     * 根据订单号和工艺工序id, 获取实体类
     *
     * @param productOrderNumber
     * @param craftProcedureId
     * @return
     */
    OrderProcedureFinishEntity getEntity(String productOrderNumber, Integer craftProcedureId);
}
