package com.yelink.notice.endpoint;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.notice.entity.SubscribePushEntity;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;
import lombok.Getter;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @description: websocket 消息订阅数据处理,兼容带token和不带token的两种场景
 * @author: shuang
 * @time: 2021/12/6
 */
@Slf4j
@Component
@ServerEndpoint(value = "/socket/subscribe")
@ToString
public class SocketSubscribeEndPoint {

    /**
     * websocket连接数目
     */
    private static AtomicInteger WEBSOCKET_CONNECTION_NUM = new AtomicInteger();

    /**
     * socket路径携带认证码参数名称
     */
    private static final String TOKEN_KEY = "token";
    private static final String USERNAME = "username";

    @Getter
    private Session session;

    @Getter
    private String username;
    /**
     * 订阅的topic主题集合
     */
    @Getter
    private List<String> socketTopics;

    /**
     * concurrent包的线程安全Set，用来存放每个客户端对应的MyWebSocket对象。
     */
    @Getter
    private static final CopyOnWriteArraySet<SocketSubscribeEndPoint> WEB_SOCKET_SET = new CopyOnWriteArraySet<>();


    /**
     * 连接建立成功调用的方法
     */
    @OnOpen
    public void onOpen(Session session) {
        this.session = session;
        int num = WEBSOCKET_CONNECTION_NUM.addAndGet(1);
        log.info("建立连接成功，当前websocket用户连接数：{}", num);
        try {
            List<String> tokens = session.getRequestParameterMap().get(TOKEN_KEY);
            if (!CollectionUtils.isEmpty(tokens)) {
                UserAuthenService userAuthenService = SpringUtil.getBean(UserAuthenService.class);
                this.username = userAuthenService.getUsername(tokens.get(0));
            } else {
                List<String> usernames = session.getRequestParameterMap().get(USERNAME);
                if (!CollectionUtils.isEmpty(usernames)) {
                    this.username = usernames.get(0);
                }
            }
        } catch (Exception e) {
            log.error("websocket连接处理错误", e);
        }

    }

    /**
     * 连接成功后收到客户端消息后调用的方法
     *
     * @param message 客户端发送过来的消息
     */
    @OnMessage
    public void onMessage(String message) {
        if (StringUtils.isBlank(message)) {
            log.info("客户端发送空字符串消息");
            return;
        }
        Object obj = JSONObject.parse(message);
        try {
            // 调用的主题集合字符串不为空且是数组
            if (obj instanceof JSONArray) {
                log.debug("接收客户端订阅消息:{}", message);
                this.socketTopics = JSONObject.parseArray(message, String.class);
                //根据消息类型处理不同的数据
                WEB_SOCKET_SET.add(this);
                //回复用户消息订阅成功
                this.session.getAsyncRemote()
                        .sendText(JSONObject.toJSONString(
                                SubscribePushEntity.builder()
                                        .type(SubscribePushEntity.SUB_RESULT_MESSAGE_TYPE)
                                        .content(ResponseData.success("订阅成功"))
                                        .build()));
                log.info("订阅成功：{}", this);
                return;
            }
            if (obj instanceof JSONObject) {
                log.info("客户端发送JSON对象消息：{}", message);
                return;
            }
            log.debug("客户端发送其它消息：{}", message);
        } catch (Exception e) {
            log.error("订阅websocket消息处理错误", e);
        }

    }

    /**
     * 连接关闭调用的方法
     */
    @OnClose
    public void onClose() {
        //移除当前连接用户所有订阅信息
        WEB_SOCKET_SET.remove(this);
        //在线数减1
        int num = WEBSOCKET_CONNECTION_NUM.decrementAndGet();
        log.info("断开连接成功,当前websocket用户连接数：{}", num);
    }

    /**
     * 发生错误时调用
     *
     * @param error 错误对象
     */
    @OnError
    public void onError(Throwable error) {
        log.error("websocket处理发生错误", error);
    }


    @Override
    public int hashCode() {
        return super.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof SocketSubscribeEndPoint)) {
            return false;
        }
        SocketSubscribeEndPoint socketSubscribeEndPoint = (SocketSubscribeEndPoint) obj;
        return this.session == socketSubscribeEndPoint.session;
    }
}
