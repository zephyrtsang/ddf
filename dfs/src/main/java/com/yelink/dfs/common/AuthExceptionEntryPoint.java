package com.yelink.dfs.common;

import lombok.extern.slf4j.Slf4j;

/**
 * @description: 无效 token 异常类重写
 * @author: shuang
 * @time: 2020/5/10
 */
@Slf4j
//@Component("authExceptionEntryPoint")
public class AuthExceptionEntryPoint extends BaseController /*implements AuthenticationEntryPoint*/ {

    /*@Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) {
        Throwable cause = authException.getCause();
        response.setStatus(HttpStatus.OK.value());
        response.setHeader("Content-Type", "application/json;charset=UTF-8");
        try {
            log.info("验证失败{}" , authException.getMessage());
            if (cause instanceof InvalidTokenException) {
                response.getWriter().write(JSON.toJSONString(fail(RespCodeEnum.TOKEN_EXPIRED)));
            } else {
                response.getWriter().write(JSON.toJSONString(fail(RespCodeEnum.PERMISSION_DENIED)));
            }
        } catch (IOException e) {
            log.error("token异常数据格式重写返回错误", e);
        }
    }*/
}
