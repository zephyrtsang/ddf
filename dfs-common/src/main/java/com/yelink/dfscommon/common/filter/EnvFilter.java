package com.yelink.dfscommon.common.filter;

import cn.hutool.http.ContentType;
import com.alibaba.fastjson.JSONObject;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * @author shiqidi
 */
@Slf4j
@Order(1)
@Component
public class EnvFilter implements Filter {

    @Value("${spring.profiles.active:}")
    private String profile;

    public static final String HEADER_STATUS = "Running-Status";

    private static final String RUNNING_STATUS_TEST = "test";
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        String status = ((HttpServletRequest) request).getHeader(HEADER_STATUS);

        if(!RUNNING_STATUS_TEST.equalsIgnoreCase(profile)) {
            // 不是测试态, 但传递的是测试态
            if(!RUNNING_STATUS_TEST.equalsIgnoreCase(status)) {
                chain.doFilter(request, response);
            }else {
                rejectRequest(response, "当前系统状态不为：【测试态】");
            }

        }else {
            // 是测试态, 判断是否有加公司的请求头
            if(RUNNING_STATUS_TEST.equalsIgnoreCase(status)) {
                chain.doFilter(request, response);

            }else {
                // 返回提示用户，当前状态为测试态
                rejectRequest(response, "当前系统状态为：【测试态】");
            }
        }
    }

    private static void rejectRequest(ServletResponse response, String msg) throws IOException {
        response.setContentType(ContentType.JSON.getValue());
        ResponseData fail = ResponseData.fail(msg);
        fail.setCode("10086");
        String result = JSONObject.toJSONString(fail);
        ServletOutputStream out = response.getOutputStream();
        out.write(result.getBytes());
        out.flush();
    }
}
