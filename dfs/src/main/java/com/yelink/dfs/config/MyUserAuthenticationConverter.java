package com.yelink.dfs.config;

import org.springframework.stereotype.Component;

/**
 * @description: 重写模块回调接口获取的用户信息
 * @author: shuang
 * @time: 2020/6/2
 */
@Component
public class MyUserAuthenticationConverter /*extends DefaultUserAuthenticationConverter*/ {

    /*@Override
    public Map<String, ?> convertUserAuthentication(Authentication authentication) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put(USERNAME, authentication.getPrincipal());
        return response;
    }*/
}
