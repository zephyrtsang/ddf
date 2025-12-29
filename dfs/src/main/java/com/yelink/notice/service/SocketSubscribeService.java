package com.yelink.notice.service;


import java.util.List;

/**
 * @description: socket订阅消息推送实现
 * @author: shuang
 * @time: 2021/12/6
 */
public interface SocketSubscribeService {


    /**
     * 获取正在订阅的topic
     * @return
     */
    List<String> subTopicList();


    /**
     * 发送消息到订阅的topic下的用户
     * @param topic
     * @param content
     * @param whitelist 白名单
     * @return
     */
    void sendMessage(String topic,Object content, String whitelist);


}
