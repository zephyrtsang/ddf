package com.yelink.inner.entity;

import lombok.Data;

/**
 * @author Chensn
 * @description 用于接收小程序token的实体类
 * @Date 2021/6/17
 */
@Data
public class AppsToken {
    private String access_token;
    private String token_type;
    private String refresh_token;
    private Integer expires_in;
    private String scope;
    private Integer refresh_expires_in;
}
