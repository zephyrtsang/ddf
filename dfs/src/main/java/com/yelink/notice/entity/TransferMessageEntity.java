package com.yelink.notice.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 转发消息内容
 * @author: shuang
 * @time: 2022/4/27
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferMessageEntity {

    /**
     * 保存发送连接的用户唯一key
     */
    private String key;

    /**
     * 保存消息
     */
    private String message;
}
