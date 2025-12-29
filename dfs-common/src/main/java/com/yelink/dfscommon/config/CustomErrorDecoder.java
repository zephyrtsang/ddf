package com.yelink.dfscommon.config;

import feign.Response;
import feign.codec.ErrorDecoder;
import org.springframework.http.HttpStatus;

public class CustomErrorDecoder implements ErrorDecoder {
    private final ErrorDecoder defaultErrorDecoder = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        if (response.status() == HttpStatus.NOT_FOUND.value()) {
            // 404 状态码不抛出异常
            return null;
        }
        // 其他状态码使用默认的错误解码器
        return defaultErrorDecoder.decode(methodKey, response);
    }
}