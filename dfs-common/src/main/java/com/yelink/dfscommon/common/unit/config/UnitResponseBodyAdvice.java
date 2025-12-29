package com.yelink.dfscommon.common.unit.config;

import com.yelink.dfscommon.common.unit.service.UnitFormatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import jakarta.annotation.Resource;
import java.util.Arrays;

/**
 * @author idea
 */
@Slf4j
@ControllerAdvice
public class UnitResponseBodyAdvice implements ResponseBodyAdvice {
    @Resource
    private UnitFormatService unitFormatService;


    @Override
    public boolean supports(MethodParameter returnType, Class converterType) {
        return returnType.getMethodAnnotation(UnitFormatMethod.class) != null;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType, Class selectedConverterType, ServerHttpRequest request, ServerHttpResponse response) {
        UnitFormatMethod formatMethod = returnType.getMethodAnnotation(UnitFormatMethod.class);
        if(formatMethod != null) {
            UnitFormatMethod.MethodType[] typing = formatMethod.value();
            if(Arrays.asList(typing).contains(UnitFormatMethod.MethodType.RESPONSE)) {
                unitFormatService.formatObject(body);
            }
        }
        return body;
    }
}