package com.yelink.dfs.service.notice;


import com.yelink.dfs.entity.notice.NoticeEntity;

/**
 * @description:
 * @author: zengfu
 * @create: 2020-06-16 10:18
 **/
public interface WebSocketService {
    /**
     * 发送弹窗
     *
     * @param noticeEntity 消息
     * @return
     */
    void sendMsg(NoticeEntity noticeEntity);
}
