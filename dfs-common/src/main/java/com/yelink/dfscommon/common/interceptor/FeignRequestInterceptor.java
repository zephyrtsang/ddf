package com.yelink.dfscommon.common.interceptor;

import com.yelink.dfscommon.common.filter.EnvFilter;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Objects;

/**
 * feign请求头的传递
 * @author shiqidi
 */
@Component
public class FeignRequestInterceptor implements RequestInterceptor {
    @Override
    public void apply(RequestTemplate requestTemplate) {
      ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
      if (Objects.isNull(attributes)){
          return;
      }
      HttpServletRequest request = attributes.getRequest();
      String status = request.getHeader(EnvFilter.HEADER_STATUS);
      if(!StringUtils.isEmpty(status)) {
          requestTemplate.header(EnvFilter.HEADER_STATUS, status);
      }
    }
}
