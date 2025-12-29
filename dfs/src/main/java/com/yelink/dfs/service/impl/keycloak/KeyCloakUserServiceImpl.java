package com.yelink.dfs.service.impl.keycloak;

import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.entity.keycloak.KeycloakTokenUser;
import com.yelink.dfs.entity.user.MyAuthenticationUser;
import com.yelink.dfs.entity.user.MyAuthenticationUserDetail;
import com.yelink.dfs.service.impl.user.UserDetailsServiceImpl;
import lombok.extern.slf4j.Slf4j;
//import org.keycloak.adapters.springsecurity.token.KeycloakAuthenticationToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
//import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static com.yelink.dfs.constant.Constant.KEY_CLOAK;

/**
 * @Description: keycloak的获取权限及用户名（条件加载实现类）
 * @Author: SQ
 * @Date: 2021/12/6 11:11
 * @Version:1.0
 */
@Service
@Slf4j
@ConditionalOnProperty(value = "oauthModel.type", havingValue = KEY_CLOAK, matchIfMissing = true)
public class KeyCloakUserServiceImpl implements UserAuthenService {
    @Autowired
    UserDetailsServiceImpl userDetailsService;
    @Autowired
    private ObjectMapper objectMapper;
    @Resource
    private HttpServletRequest request;

    @Override
    public MyAuthenticationUserDetail getUserInfo() {
        MyAuthenticationUser myAuthenticationUser = (MyAuthenticationUser) userDetailsService.loadUserByUsername(getUsername());
        return myAuthenticationUser.getExpendInfo();
    }

    @Override
    public String getUsername() {
        try {
            final String authorizationHeader = request.getHeader("Authorization");
            JWT bearer = JWTUtil.parseToken(authorizationHeader.replace("Bearer ", ""));
            return (String) bearer.getPayload().getClaim("preferred_username");
        } catch (Exception e) {
            try {
                /*KeycloakAuthenticationToken principe = (KeycloakAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();
                return principe.getName();*/
            } catch (Exception exception) {
//                log.error("获取用户名失败");
            }
        }
        return null;
    }

    @Override
    public String getUsername(String token) {
        try {
            // 使用base64进行解码
            String[] tokenArray = token.split("\\.");
            String tokenString = tokenArray[1];
            String decodeToken = new String(Base64.getUrlDecoder().decode(tokenString), StandardCharsets.UTF_8);
            KeycloakTokenUser keycloakTokenUser = objectMapper.readValue(decodeToken, KeycloakTokenUser.class);
            return keycloakTokenUser.getUsername();
        } catch (IOException e) {
            log.error("keycloak根据token获取用户名异常，异常信息为：", e);
        }
        return null;
    }
}
