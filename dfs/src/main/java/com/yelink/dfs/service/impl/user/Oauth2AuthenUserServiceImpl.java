package com.yelink.dfs.service.impl.user;


import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.entity.user.MyAuthenticationUser;
import com.yelink.dfs.entity.user.MyAuthenticationUserDetail;
import com.yelink.dfs.utils.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.oauth2.provider.OAuth2Authentication;
//import org.springframework.security.oauth2.provider.token.TokenStore;
import org.springframework.stereotype.Service;

import static com.yelink.dfs.constant.Constant.SPRING_SECURITY;

/**
 * @Description: oauth2获取用户的权限和用户名的接口实现（oauth2的条件加载）
 * @Author: SQ
 * @Date: 2021/12/6 11:22
 * @Version:1.0
 */
@Slf4j
//@Service
//@ConditionalOnProperty(value = "oauthModel.type", havingValue = SPRING_SECURITY, matchIfMissing = true)
public class Oauth2AuthenUserServiceImpl /*implements UserAuthenService*/ {

    /*@Override
    public MyAuthenticationUserDetail getUserInfo() {
        try {
            OAuth2Authentication oAuth2Authentication = (OAuth2Authentication) SecurityContextHolder.getContext().getAuthentication();
            MyAuthenticationUser principal = (MyAuthenticationUser) oAuth2Authentication.getPrincipal();
            return principal.getExpendInfo();
        } catch (Exception e) {
            log.error("获取人员信息失败",e);
        }
        return null;
    }*/

    /*@Override
    public String getUsername() {
        try {
            MyAuthenticationUser principal = (MyAuthenticationUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            return principal.getUsername();
        } catch (Exception e) {
            log.error("获取用户名失败",e);
        }
        return null;
    }*/

    /*@Override
    public String getUsername(String token) {
        //本地服务直接从token存储redis库中获取用户信息
        TokenStore redisTokenStore = SpringUtil.getBean(TokenStore.class);
        //微服务获取token：OAuth2Authentication oAuth2Authentication = resourceServerTokenServices.loadAuthentication(token);
        OAuth2Authentication oAuth2Authentication = redisTokenStore.readAuthentication(token);
        MyAuthenticationUser principal = (MyAuthenticationUser) oAuth2Authentication.getPrincipal();
        return principal.getUsername();
    }*/
}
