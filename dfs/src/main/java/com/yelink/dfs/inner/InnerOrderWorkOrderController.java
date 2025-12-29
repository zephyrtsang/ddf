package com.yelink.dfs.inner;

import com.yelink.dfs.entity.order.OrderWorkOrderEntity;
import com.yelink.dfs.service.order.OrderWorkOrderService;
import com.yelink.dfscommon.api.dfs.OrderWorkOrderInterface;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;


/**
 * @Description: 工单订单
 * @Author: zengzhengfu
 * @Date: 2022/3/23
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerOrderWorkOrderController implements OrderWorkOrderInterface {

    private OrderWorkOrderService orderWorkOrderService;

    @Override
    public ResponseData getByWorkOrderId(Integer workOrderId, String orderType) {
        List<OrderWorkOrderEntity> byWorkOrderId = orderWorkOrderService.getByWorkOrderId(workOrderId, orderType);
        if (CollectionUtils.isEmpty(byWorkOrderId)) {
            return ResponseData.success(new ArrayList<>());
        }
        return ResponseData.success(byWorkOrderId);
    }
}
