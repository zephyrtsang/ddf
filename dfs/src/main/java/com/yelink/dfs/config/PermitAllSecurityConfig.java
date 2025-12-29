package com.yelink.dfs.config;

import org.springframework.security.config.annotation.SecurityConfigurerAdapter;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.DefaultSecurityFilterChain;

/**
 * @description: 配置授权验证前的过滤器
 * @author: shuang
 * @time: 2020/11/27
 */
//@Component
//@ConditionalOnProperty(value = "oauthModel.type", havingValue = SPRING_SECURITY, matchIfMissing = true)
public class PermitAllSecurityConfig extends SecurityConfigurerAdapter<DefaultSecurityFilterChain, HttpSecurity> {

   /* @Autowired
    private Filter permitAuthenticationFilter;

    @Override
    public void configure(HttpSecurity http) throws Exception {
        http.addFilterBefore(permitAuthenticationFilter, OAuth2AuthenticationProcessingFilter.class);
    }*/
}
