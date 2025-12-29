package com.yelink.inner.entity;

import lombok.Data;

/**
 * @author zhuang
 * @description 用于接收新版物联平台的token实体类
 * @Date 2021/6/17
 */
@Data
public class IotToken {

    private String access_token;
    private String token_type;
    private Integer expires_in;
    private String scope;

}
