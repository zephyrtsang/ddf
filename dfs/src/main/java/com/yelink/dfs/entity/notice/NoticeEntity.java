package com.yelink.dfs.entity.notice;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @description: 消息推送实体类:公共服务暂时提供消息推送相同的实体类到其它模块，后续可以考虑直接提供jdk包
 * @author: zengfu
 * @create: 2020-06-13 16:58
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NoticeEntity implements Serializable {


    private static final long serialVersionUID = -7778076331597585263L;
    /**
     * 消防平台账号
     */
    private String username;
    /**
     * 通知接收人账号（阿里短信、语音 手机号码） 其它不给该字段
     */
    private String accessAccount;

    /**
     * 消息标题
     */
    private String msgTitle;
    /**
     * 内容简介
     */
    private String msgValidity;
    /**
     * 详细消息
     */
    private String msgContent;
    /**
     * 消息模板
     */
    private String msgTemplate;


}
