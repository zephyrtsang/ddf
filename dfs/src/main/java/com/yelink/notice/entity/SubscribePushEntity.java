package com.yelink.notice.entity;

import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.io.Serializable;

/**
 * @description: 订阅消息回复消息协议格式
 * @author: shuang
 * @time: 2021/12/6
 */
@Data
@Builder
@ToString
public class SubscribePushEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     *     消息类型：1、订阅过程消息、2、业务消息
     */
    public static final int SUB_RESULT_MESSAGE_TYPE = 1;
    public static final int BUSINESS_MESSAGE_TYPE = 2;

    /**
     * 回复消息类型
     */
    private int type ;
    /**
     * 订阅的topic
     */
    private String topic;

    /**
     * 消息内容
     */
    private Object content;
}
