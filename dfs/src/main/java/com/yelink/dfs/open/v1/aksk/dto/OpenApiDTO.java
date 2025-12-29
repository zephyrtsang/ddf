package com.yelink.dfs.open.v1.aksk.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.http.MediaType;

import java.util.Map;

/**
 * 调用第三方接口需要用到的对象
 *
 * @author zhuangweiqin
 * @Date 2023-05-26 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OpenApiDTO {

    /**
     * 接口所在服务
     */
    private String service;

    /**
     * 接口所在模块
     */
    private String modelCode;

    /**
     * 接口编码
     */
    private String interfaceCode;

    /**
     * url后缀拼接的动态参数，例如/ams/v1/open/requests/detail/{id}
     */
    private Object sendReqUrlParam;

    /**
     * 问号? 后面拼接的接口参数, 例如 /ams/v1/open/requests/detail?id=
     */
    private Map<String, String> sendReqParam;

    /**
     * 请求体
     */
    private Object sendReqObject;

    /**
     * token
     */
    private String token;

    /**
     * 接口提交方式
     */
    private MediaType mediaType;

}
