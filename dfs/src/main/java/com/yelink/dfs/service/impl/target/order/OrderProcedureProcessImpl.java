package com.yelink.dfs.service.impl.target.order;

import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.entity.order.OrderWorkOrderEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.open.v1.aksk.ams.ExtProductOrderInterface;
import com.yelink.dfs.service.order.OrderWorkOrderService;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfs.service.target.OrderProcedureProcessService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.OrderNumTypeEnum;
import com.yelink.dfscommon.constant.ams.AmsEventTypeEnum;
import com.yelink.dfscommon.dto.ams.open.order.ProductOrderSelectOpenDTO;
import com.yelink.dfscommon.entity.ams.ProductOrderEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RedissonClient;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;


/**
 * @Description: 生产订单的工序进度
 * @Author: zengzhengfu
 * @Date: 2022/6/27
 */
@Slf4j
@AllArgsConstructor
@Service(MethodConst.PROCEDURE_PROCESS)
public class OrderProcedureProcessImpl implements MethodService, OrderProcedureProcessService {

    private OrderWorkOrderService orderWorkOrderService;
    protected RedissonClient redissonClient;
    protected MessagePushToKafkaService messagePushToKafkaService;
    private ExtProductOrderInterface extProductOrderInterface;

    @Override
    public void deal(TargetModelEntity entity) {
        // 计算生产订单的工序进度
        // 2.19优化，生产订单进度的定时任务已经包含工序进度的计算，故注释
        // messagePushToKafkaService.pushNewMessage(new ArrayList(), Constants.KAFKA_VALUE_CHAIN_TOPIC, AmsEventTypeEnum.PRODUCT_ORDER_PROCEDURE_PROCESS_CAL);
    }

    @Async
    @Override
    public void setProgressByWorkOrderNumber(Integer workOrderId) {
        List<OrderWorkOrderEntity> byWorkOrderId = orderWorkOrderService.getByWorkOrderIdAnOrderType(workOrderId, OrderNumTypeEnum.PRODUCT_ORDER.getTypeCode());
        List<Integer> productOrderIds = byWorkOrderId.stream().map(OrderWorkOrderEntity::getOrderId).collect(Collectors.toList());
        if (StringUtils.isEmpty(productOrderIds)) {
            return;
        }
        PageResult<ProductOrderEntity> pageResult = extProductOrderInterface.getPage(ProductOrderSelectOpenDTO.builder().productOrderIds(productOrderIds).build());

        if (CollectionUtils.isEmpty(pageResult.getRecords())) {
            return;
        }
        // 计算生产订单的工序进度
        messagePushToKafkaService.pushNewMessage(pageResult.getRecords(), Constants.KAFKA_VALUE_CHAIN_TOPIC, AmsEventTypeEnum.PRODUCT_ORDER_PROCEDURE_PROCESS_CAL);
    }

}
