package com.yelink.inner.utils;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;

import java.util.Map;
import java.util.UUID;

/**
 * @description: 线程生成requestId
 * @author: shuang
 * @time: 2020/8/18
 */
public class ThreadMdcUtils {

    /**
     * 日志id
     */
    public static final String traceId = "traceId";

    public static Runnable wrapAsync(Runnable task, Map<String, String> context) {
        return () -> {
            if (context != null) {
                MDC.setContextMap(context);
            }
            try {
                task.run();
            } finally {
                MDC.clear();
            }
        };
    }

    /**
     * 异步请求获取traceId
     *
     * @param request
     * @return
     */
    public static String getTraceId(HttpServletRequest request) {
        //请求路径 + 随机数
        return String.format("%s - %s", request.getRequestURI(), UUID.randomUUID());
    }


    /**
     * mqtt监听加入traceId
     *
     * @param modelName 前置，类似与请求路径
     * @return
     */
    public static String getTraceIdMqtt(String modelName) {
        return String.format("%s - %s", modelName, UUID.randomUUID());
    }
}
