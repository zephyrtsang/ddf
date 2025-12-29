package com.yelink.notice.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.yelink.notice.endpoint.SocketTransferEndPoint;
import com.yelink.notice.entity.TransferMessageEntity;
import com.yelink.notice.service.SocketTransferService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * @description: 用来处理服务器双机情况转发小程序消息的接口
 * @author: shuang
 * @time: 2022/4/27
 */
@Service
@Slf4j
public class SocketTransferServiceImpl implements SocketTransferService {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Override
    public void sendMessage(String transferTopic, String transferMessageEntity) {
        kafkaTemplate.send(transferTopic,transferMessageEntity);
    }

    @Override
    public void sendWebsocket(String topic, String value) {
        TransferMessageEntity transferMessageEntity = JSONObject.parseObject(value, TransferMessageEntity.class);
        SocketTransferEndPoint.getWebSocketSet().forEach(socketLaboratoryReportEndPoint -> {
        if(!socketLaboratoryReportEndPoint.getKey().equals(transferMessageEntity.getKey())){
            socketLaboratoryReportEndPoint.getSession().getAsyncRemote().sendText(transferMessageEntity.getMessage());
        }
    });

    }



}
