package com.yelink.dfscommon.constant;

public enum HttpMethod {
    GET,
    HEAD,
    POST,
    PUT,
    PATCH,
    DELETE,
    OPTIONS,
    TRACE;

    public org.springframework.http.HttpMethod toHttpMethod() {
        return org.springframework.http.HttpMethod.valueOf(name());
    }

}
