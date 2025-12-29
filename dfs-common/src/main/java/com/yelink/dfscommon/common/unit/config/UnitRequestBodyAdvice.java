package com.yelink.dfscommon.common.unit.config;

import com.yelink.dfscommon.common.unit.service.UnitFormatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdvice;

import jakarta.annotation.Resource;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Arrays;

/**
 * @author idea
 */
@Slf4j
@ControllerAdvice
public class UnitRequestBodyAdvice implements RequestBodyAdvice {
    @Resource
    private UnitFormatService unitFormatService;

    @Override
    public boolean supports(MethodParameter methodParameter, Type targetType, Class<? extends HttpMessageConverter<?>> converterType) {
        return methodParameter.getMethodAnnotation(UnitFormatMethod.class) != null;
    }

    @Override
    public HttpInputMessage beforeBodyRead(HttpInputMessage inputMessage, MethodParameter parameter, Type targetType, Class<? extends HttpMessageConverter<?>> converterType) throws IOException {
        return inputMessage;
    }

    @Override
    public Object afterBodyRead(Object body, HttpInputMessage inputMessage, MethodParameter parameter, Type targetType, Class<? extends HttpMessageConverter<?>> converterType) {
        UnitFormatMethod formatMethod = parameter.getMethodAnnotation(UnitFormatMethod.class);
        if (formatMethod != null) {
            UnitFormatMethod.MethodType[] typing = formatMethod.value();
            if (Arrays.asList(typing).contains(UnitFormatMethod.MethodType.REQUEST)) {
                unitFormatService.formatObject(body);
            }
        }
        return body;
    }

    @Override
    @Nullable
    public Object handleEmptyBody(@Nullable Object body, HttpInputMessage inputMessage, MethodParameter parameter, Type targetType, Class<? extends HttpMessageConverter<?>> converterType) {
        return body;
    }
}