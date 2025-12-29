package com.yelink.dfs.inner;


import com.yelink.dfs.mapper.order.OrderProcedureFinishMapper;
import com.yelink.dfs.service.order.OrderProcedureFinishService;
import com.yelink.dfscommon.api.dfs.OrderProcedureRelationInterface;
import com.yelink.dfscommon.entity.ams.OrderProcedureFinishEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author sunwu
 * @Date 2022/9/1 20:50
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerOrderProcedureRelationController implements OrderProcedureRelationInterface {
    private final OrderProcedureFinishService orderProcedureFinishService;

    @Override
    public ResponseData getYieldByProductOrders(List<String> productOrderNumbers) {
        Map<String, Double> yield = orderProcedureFinishService.getYieldByProductOrders(productOrderNumbers);
        return ResponseData.success(yield);
    }

    @Override
    public ResponseData getListByProductOrderNumber(String productOrderNumber) {
        List<OrderProcedureFinishEntity> list = orderProcedureFinishService.lambdaQuery()
                .eq(OrderProcedureFinishEntity::getOrderNumber, productOrderNumber)
                .list();
        return ResponseData.success(list);
    }

    @Override
    public ResponseData listProductOrderProcedureFinish(List<String> productOrderNumbers) {
        List<OrderProcedureFinishEntity> list = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(productOrderNumbers)) {
            list = orderProcedureFinishService.lambdaQuery()
                    .in(OrderProcedureFinishEntity::getOrderNumber, productOrderNumbers)
                    .list();
        }
        return ResponseData.success(list);
    }

    @Override
    public ResponseData saveOrUpdateProductOrderProcedureFinishSum(List<OrderProcedureFinishEntity> orderProcedureFinishes) {
        OrderProcedureFinishMapper baseMapper = (OrderProcedureFinishMapper)orderProcedureFinishService.getBaseMapper();
        baseMapper.batchInsertOrUpdate(orderProcedureFinishes);
        return ResponseData.success();
    }


}
