package com.yelink.dfs.service.impl.target.order;

import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ams.AmsEventTypeEnum;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 生产订单进度、完成率
 *
 * @author zengzhengfu
 * @Date 2021-03-03 15:47
 */
@Slf4j
@AllArgsConstructor
@Service(MethodConst.ORDER_PROGRESS)
public class OrderProgressImpl implements MethodService {

    private MessagePushToKafkaService messagePushToKafkaService;

    @Async
    @Override
    public void deal(TargetModelEntity entity) {
        // 计算生产订单进度、完成率
        messagePushToKafkaService.pushNewMessage(new Object(), Constants.KAFKA_VALUE_CHAIN_TOPIC, AmsEventTypeEnum.PRODUCT_ORDER_PROCESS_CAL);
    }

}
