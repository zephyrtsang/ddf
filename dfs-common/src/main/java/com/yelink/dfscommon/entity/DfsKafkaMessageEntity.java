package com.yelink.dfscommon.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

/**
 * @description: dfs消息接口标准接口
 * @author: shuang
 * @time: 2022/2/16
 */
@Data
@ToString
@Builder
@AllArgsConstructor
public class DfsKafkaMessageEntity {

    /**
     * 消息发送唯一跟踪key
     */
    private String messageKey;

    //比如‘销售订单’模块下面的’订单状态变更‘消息类型
    /**
     * 消息模块
     */
    private String messageModel;

    /**
     * 消息模块下的类型
     */
    private String messageType;

    /**
     * 变化前消息内容
     */
    private Object changeBeforeContent;

    /**
     * 变化后消息内容
     */
    private Object changeAfterContent;

    /**
     * 当前（改变的）消息内容
     */
    private Object changeContent;

    /**
     * 消息发送时间戳
     */
    private Long timestamp;

}
