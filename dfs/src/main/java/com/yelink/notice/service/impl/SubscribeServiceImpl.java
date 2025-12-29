package com.yelink.notice.service.impl;


import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.entity.notice.LocationMachineWebSocketHistoryEntity;
import com.yelink.dfs.entity.notice.WebSocketHistoryEntity;
import com.yelink.dfs.service.notice.LocationMachineWebSocketHistoryService;
import com.yelink.dfs.service.notice.WebSocketHistoryService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.notice.constant.TopicEnum;
import com.yelink.notice.endpoint.SocketSubscribeEndPoint;
import com.yelink.notice.entity.SubscribePushEntity;
import com.yelink.notice.service.SocketSubscribeService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
 * @description: 订阅消息处理逻辑
 * @author: shuang
 * @time: 2021/12/6
 */
@Service
@AllArgsConstructor
@Slf4j
public class SubscribeServiceImpl implements SocketSubscribeService {

    private WebSocketHistoryService webSocketHistoryService;
    private LocationMachineWebSocketHistoryService locationMachineWebSocketHistoryService;

    private static final Set<String> LOCATION_MACHINE_SET = Stream.of(TopicEnum.WORK_STATION_TOPIC,
            TopicEnum.WORK_ORDER_STATE_NOTICE_ALL_TOPIC,
            TopicEnum.WORK_ORDER_STATE_NOTICE_LINE_TOPIC,
            TopicEnum.WORK_ORDER_STATE_NOTICE_WORK_CENTER_TOPIC,
            TopicEnum.JIN_ZHI_DFS_TOPIC
    ).map(e-> e.getTopic().split(Constant.BACKSLASH)[0]).collect(Collectors.toSet());

    @Override
    public List<String> subTopicList() {
        //后续优化是否可以考虑到当前台订阅未改变的时候该数据直接存储到缓存，以便于提高效率
        CopyOnWriteArraySet<SocketSubscribeEndPoint> socketSubscribeEndPoints = SocketSubscribeEndPoint.getWEB_SOCKET_SET();
        Set<String> subTopicList = new HashSet<>();
        for (SocketSubscribeEndPoint socketSubscribeEndPoint : socketSubscribeEndPoints) {
            subTopicList.addAll(socketSubscribeEndPoint.getSocketTopics());
        }
        return new ArrayList<>(subTopicList);
    }

    @Override
    public void sendMessage(String topicStr, Object content, String whitelist) {
        // 白名单：是否过滤用户(空白字符串认为也需要过滤)
        boolean filterUser = whitelist != null;
        List<String> whiteUserList = null;
        String users = null;
        if(filterUser) {
            whiteUserList = Arrays.stream(whitelist.split(Constant.SEMICOLON)).collect(Collectors.toList());
            users = Constant.SEMICOLON + whitelist + Constant.SEMICOLON;
        }
        CopyOnWriteArraySet<SocketSubscribeEndPoint> socketSubscribeEndPoints = SocketSubscribeEndPoint.getWEB_SOCKET_SET();
        for (SocketSubscribeEndPoint socketSubscribeEndPoint : socketSubscribeEndPoints) {
            if(filterUser) {
                // 不包含则排除
                if(!whiteUserList.contains(socketSubscribeEndPoint.getUsername())) {
                    continue;
                }
            }
            // 当发送的数据发送到当前模型类型下面的所有单位时
            Pattern pattern = Pattern.compile("^" + topicStr.replace("+", "[0-9a-zA-Z]+") + "$");
            List<String> sendTopics = socketSubscribeEndPoint.getSocketTopics().stream().filter(s -> pattern.matcher(s).matches()).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(sendTopics) && sendTopics.size() > 0) {
                try {
                    socketSubscribeEndPoint.getSession()
                            .getAsyncRemote().sendText(JSONObject.toJSONString(SubscribePushEntity
                            .builder()
                            .topic(sendTopics.get(0))
                            .type(SubscribePushEntity.BUSINESS_MESSAGE_TYPE)
                            .content(content)
                            .build()));
                } catch (Exception e) {
                    log.error("发送socket消息失败", e);
                }
            }
        }
        try {
            //添加消息历史
            String[] split = topicStr.split(Constant.BACKSLASH);
            String topic = split[0];
            String tag = split.length > 1 ? split[1] : null;
            WebSocketHistoryEntity webSocketHistoryEntity = WebSocketHistoryEntity.builder()
                    .topic(topic)
                    .tag(tag)
                    .createTime(new Date())
                    .content(JSONObject.toJSONString(content)).build();
            webSocketHistoryService.save(webSocketHistoryEntity);

            if(LOCATION_MACHINE_SET.contains(topic)) {
                LocationMachineWebSocketHistoryEntity locationMachineWebSocketHistory = BeanUtil.copyProperties(webSocketHistoryEntity, LocationMachineWebSocketHistoryEntity.class);
                locationMachineWebSocketHistory.setId(null);
                locationMachineWebSocketHistory.setUsers(users);
                locationMachineWebSocketHistoryService.save(locationMachineWebSocketHistory);
            }
        } catch (Exception e) {
            log.error("socket消息记录失败", e);
        }

    }

    public static void main(String[] args) {
        String[] x = new String[]{};
        System.out.println("x.length = " + x.length);
    }
}

