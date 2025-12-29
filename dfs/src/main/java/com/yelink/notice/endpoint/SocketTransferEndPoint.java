package com.yelink.notice.endpoint;

import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.notice.entity.TransferMessageEntity;
import com.yelink.notice.service.SocketTransferService;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.CopyOnWriteArraySet;


/**
 * @Description: 前端操作转发服务
 * @Author: shuang
 * @Date: 2020/6/16
 */
@Slf4j
@EqualsAndHashCode
@Component
@ServerEndpoint(value = "/socket/transfer")
public class SocketTransferEndPoint {

    /**
     * 静态变量，用来记录当前在线连接数。应该把它设计成线程安全的。
     */
    private static volatile int onlineCount = 0;

    /**
     * concurrent包的线程安全Set，用来存放每个客户端对应的MyWebSocket对象。
     */
    @Getter
    private static final CopyOnWriteArraySet<SocketTransferEndPoint> webSocketSet = new CopyOnWriteArraySet<>();

    /**
     * 与某个客户端的连接会话，需要通过它来给客户端发送数据
     */
    @Getter
    private Session session;

    /**
     * 用来表示用户的唯一性
     */
    @Getter
    private String key;


    /**
     * 连接建立成功调用的方法
     *
     * @param session
     */
    @OnOpen
    public void onOpen(Session session) {
        try {
            this.session = session;
            webSocketSet.add(this);
            addOnlineCount();           //在线数加1
            key = UUID.randomUUID().toString();
            log.info("当前连接信息：[session]:{}", this.session);
        } catch (Exception e) {
            log.error("", e);
        }
    }

    /**
     * 连接关闭调用的方法
     */
    @OnClose
    public void onClose() {
        webSocketSet.remove(this);
        subOnlineCount();           //在线数减1
    }

    /**
     * 收到客户端消息后调用的方法
     *
     * @param message 客户端发送过来的消息
     */
    @OnMessage
    public void onMessage(String message) {
        //双机场景，需要先发送消息到kafka再进行推送
        SocketTransferService service = SpringUtil.getBean(SocketTransferService.class);
        TransferMessageEntity transferMessageEntity = TransferMessageEntity.builder()
                .message(message)
                .key(key)
                .build();
        if (service == null) {
            log.error("kafka服务获取失败");
            return;
        }
        service.sendMessage(Constants.TRANSFER_SOCKET, JSONObject.toJSONString(transferMessageEntity));
    }

    /**
     * 发生错误时调用
     *
     * @param error
     */
    @OnError
    public void onError(Throwable error) {
        log.error("发生错误", error);
    }

    private static synchronized void addOnlineCount() {
        SocketTransferEndPoint.onlineCount++;
        log.info("[WebSocket连接数+1]当前连接数：{}", onlineCount);
    }

    private static synchronized void subOnlineCount() {
        SocketTransferEndPoint.onlineCount--;
        log.info("[WebSocket连接数-1]当前连接数：" + onlineCount);
    }
}
