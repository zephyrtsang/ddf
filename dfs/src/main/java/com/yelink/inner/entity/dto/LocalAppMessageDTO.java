package com.yelink.inner.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 精制本地小程序生命周期消息DTO
 * 用于接收 jingzhi_local_app 主题的消息
 *
 * @author yelink
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LocalAppMessageDTO {

    /**
     * 操作类型：ADD_APP, ADD_APP_RELEASE, BIND_APP 等
     */
    private String operation;

    /**
     * 密钥ID，用于过滤自身发送的消息
     */
    private String accessKeyId;

    /**
     * 小程序数据
     */
    private LocalAppDataDTO data;
}
