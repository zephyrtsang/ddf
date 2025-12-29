package com.yelink.dfs.common;

import com.alibaba.fastjson.JSON;
import com.yelink.dfscommon.constant.RespCodeEnum;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * @description: 权限不足异常类重写
 * @author: shuang
 * @time: 2020/5/10
 */

@Slf4j
@Component("customAccessDeniedHandler")
public class CustomAccessDeniedHandler extends BaseController implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, AccessDeniedException accessDeniedException) throws IOException, ServletException {
        httpServletResponse.setStatus(HttpStatus.OK.value());
        httpServletResponse.setHeader("Content-Type", "application/json;charset=UTF-8");
        try {
            httpServletResponse.getWriter().write(JSON.toJSONString(fail(RespCodeEnum.PERMISSION_DENIED)));
        } catch (IOException e) {
            log.error("权限不足异常数据格式重写返回错误", e);
        }
    }
}
