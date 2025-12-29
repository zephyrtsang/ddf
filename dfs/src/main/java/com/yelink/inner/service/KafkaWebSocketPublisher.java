package com.yelink.inner.service;

import com.alibaba.fastjson.JSONObject;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.notice.entity.MessageContent;
import com.yelink.notice.service.SocketSubscribeService;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * @description: kafka接收websocket消息进行分发，保证双机情况下用户订阅任意一台服务器的socket都能收到消息
 * @author: shuang
 * @time: 2020/8/12
 */
@Slf4j
@Component
public class KafkaWebSocketPublisher {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;
    @Autowired
    private SocketSubscribeService socketSubscribeService;

    private static final String TOPIC = "topic";
    private static final String CONTENT = "content";
    /**
     * 白名单
     */
    private static final String WHITELIST = "whitelist";

    /**
     * 获取kafka中的消息发送到对应的socket
     * @param record
     */
    public void sendWebsocket(ConsumerRecord<?, ?> record) {
        JSONObject map = JSONObject.parseObject((String) record.value());
        Object whitelistObj = map.get(WHITELIST);
        String whitelist = whitelistObj != null? (String)whitelistObj : null;
        socketSubscribeService.sendMessage((String) map.get(TOPIC), map.get(CONTENT), whitelist);
    }

    /**
     * websocket消息发送到kafka
     *
     * @param websocketTopic
     * @param content
     */
    @Async
    public void sendMessage(String websocketTopic, MessageContent content) {
        JSONObject map = new JSONObject();
        map.put(TOPIC, websocketTopic);
        map.put(CONTENT, content);
        kafkaTemplate.send(Constants.WEBSOCKET, map.toJSONString());
    }
    public void sendMessage(String websocketTopic, MessageContent content, List<String> usernameList) {
        JSONObject map = new JSONObject();
        map.put(TOPIC, websocketTopic);
        map.put(CONTENT, content);
        // 按照';'分割
        map.put(WHITELIST, String.join(Constant.SEMICOLON, Optional.ofNullable(usernameList).orElse(Collections.emptyList())));
        kafkaTemplate.send(Constants.WEBSOCKET, map.toJSONString());
    }
}









