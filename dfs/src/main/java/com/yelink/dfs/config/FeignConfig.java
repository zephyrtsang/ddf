package com.yelink.dfs.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.pojo.ResponseData;
import feign.FeignException;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import feign.Response;
import feign.Util;
import feign.codec.Decoder;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;

/**
 * @author huangxiaochneg
 * @description: feign配置
 * @time 2021/7/8 21:22
 */

@Slf4j
@Configuration
@RequiredArgsConstructor
public class FeignConfig implements RequestInterceptor, Decoder {
    private final ObjectMapper objectMapper;

    @Override
    public void apply(RequestTemplate requestTemplate) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();

            // 1. 添加 Authorization token
            String authorization = request.getHeader("Authorization");
            if (StringUtils.isNotBlank(authorization)) {
                requestTemplate.header("Authorization", authorization);
            }

            // 2. 传递 User-Agent（用于操作日志解析设备和操作系统信息）
            String userAgent = request.getHeader("User-Agent");
            if (StringUtils.isNotBlank(userAgent)) {
                requestTemplate.header("User-Agent", userAgent);
            }

            // 3. 传递客户端真实IP（用于操作日志记录IP）
            String xForwardedFor = request.getHeader("X-Forwarded-For");
            if (StringUtils.isNotBlank(xForwardedFor)) {
                requestTemplate.header("X-Forwarded-For", xForwardedFor);
            }

            String xRealIp = request.getHeader("X-Real-IP");
            if (StringUtils.isNotBlank(xRealIp)) {
                requestTemplate.header("X-Real-IP", xRealIp);
            }

            // 4. 传递请求ID（用于操作日志关联请求）
            String requestId = request.getHeader("X-Request-ID");
            if (StringUtils.isNotBlank(requestId)) {
                requestTemplate.header("X-Request-ID", requestId);
            }

            // 5. 传递用户名（可选，作为降级方案）
            String username = request.getHeader("X-Username");
            if (StringUtils.isNotBlank(username)) {
                requestTemplate.header("X-Username", username);
            }
        }

        // 标识feign接口调用为内部调用
        requestTemplate.header(Constants.API_TYPE, Constants.INNER_API);
    }

    @SneakyThrows
    @Override
    public Object decode(Response response, Type type) throws FeignException {
        if (response.status() == 404 || response.status() == 204) {
            log.error("服务请求错误", response.status());
            return ResponseData.fail();
        }
        String result = Util.toString(response.body().asReader(StandardCharsets.UTF_8));
        ResponseData baseResponse = objectMapper.readValue(result, ResponseData.class);
        String code = baseResponse.getCode();
        if (StringUtils.isBlank(code) && !type.getTypeName().equals(ResponseData.class.getTypeName())) {
            return objectMapper.readValue(result, Class.forName(type.getTypeName()));
        }
        if (!ResponseData.IOT_SUCCESS_CODE.equals(code) && !ResponseData.SUCCESS_CODE.equals(code)) {
            log.error("feign请求数据失败:{}", baseResponse);
        }
        return baseResponse;
    }

}
