package com.yelink.dfs.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;

/**H
 * @description: 服务器间认证配置:
 * @author: shuang 认证配置
 * @time: 2020/4/10
 */
@Configuration
@RequiredArgsConstructor
//@EnableAuthorizationServer
//@ConditionalOnProperty(value = "oauthModel.type", havingValue = SPRING_SECURITY, matchIfMissing = true)
public class AuthorizationServerConfigurer /*extends AuthorizationServerConfigurerAdapter*/ {

    /**
     * 注入认证管理器，用于处理一个认证请求，也就是Spring Security中的Authentication认证令牌
     * 默认实现类为ProviderManager，ProviderManager管理了多个身份管理源,或者叫做认证提供者AuthenticationProvider，
     * 用于认证用户。它自身不实现身份验证，而是逐一使用认证提供者进行认证，直到某一个认证提供者能够成功地验证该用户的身份
     * （或者是已经尝试完了该集合中所有的认证提供者仍然不能认证该用户的身份）
     */
    /*private final @NonNull
    AuthenticationManager authenticationManager;

    private final @NonNull
    UserDetailsService userDetailsService;

    private final @NonNull
    RedisConnectionFactory connectionFactory;

    private final @NonNull
    Auth2ResponseExceptionTranslator auth2ResponseExceptionTranslator;

    private final @NonNull
    DataSource dataSource;

    private final @NonNull
    MyUserAuthenticationConverter myUserAuthenticationConverter;*/

    /**
     * token生成
     *
     * @return
     */
    /*@Bean
    public TokenStore tokenStore() {
        //token存储在redis中
        RedisTokenStore redisTokenStore = new RedisTokenStore(connectionFactory);
        // 解决每次生成的 token都一样,从而有效时间不重置的问题
        redisTokenStore.setAuthenticationKeyGenerator(oAuth2Authentication -> UUID.randomUUID().toString());

        return redisTokenStore;
    }*/

    /*@Bean
    public ClientDetailsService jdbcClientDetails() {
        // 基于 JDBC 实现，需要事先在数据库配置客户端信息
        return new JdbcClientDetailsService(dataSource);
    }*/

    /**
     * 配置 oauth_client_details【client_id和client_secret等】信息的认证【检查ClientDetails的合法性】服务
     * 设置 认证信息的来源：数据库 (可选项：数据库和内存,使用内存一般用来作测试)
     * 自动注入：ClientDetailsService的实现类 JdbcClientDetailsService (检查 ClientDetails 对象)
     *
     * @throws Exception
     */
    /*@Override
    public void configure(ClientDetailsServiceConfigurer clients) throws Exception {
        //资源客户端详细信息实现，spring oauth有默认的jdbc实现，这里我们直接配置数据源即可
        clients.withClientDetails(jdbcClientDetails());
    }*/

    /**
     * @param security 用来配置令牌端点(Token Endpoint)的安全约束.
     *                 校验appid和secret
     * @throws Exception
     */
    /*@Override
    public void configure(AuthorizationServerSecurityConfigurer security) throws Exception {
        //允许所有资源服务器访问公钥端点（/oauth/token_key）
        //只允许验证用户访问令牌解析端点（/oauth/check_token）
        security.tokenKeyAccess("permitAll()")
                .checkTokenAccess("isAuthenticated()")
                //主要是让/oauth/token支持client_id以及client_secret作登录认证
                .allowFormAuthenticationForClients();
    }*/

    /**
     * 密码模式下配置认证管理器 AuthenticationManager,并且设置 AccessToken的存储介质tokenStore,如果不设置，则会默认使用内存当做存储介质。
     * 而该AuthenticationManager将会注入 2个Bean对象用以检查(认证)
     * 1、ClientDetailsService的实现类 JdbcClientDetailsService (检查 ClientDetails 对象)
     * 2、UserDetailsService的实现类 CustomUserDetailsService (检查 UserDetails 对象)
     *
     * @throws Exception
     */
    /*@Override
    public void configure(AuthorizationServerEndpointsConfigurer endpoints) throws Exception {
        DefaultAccessTokenConverter defaultAccessTokenConverter = new DefaultAccessTokenConverter();
        defaultAccessTokenConverter.setUserTokenConverter(myUserAuthenticationConverter);
        endpoints
                // 配置权限管理:选择使用用户名密码验证模式得时候是必须要得
                .authenticationManager(authenticationManager)
                // 配置token存储源
                .tokenStore(tokenStore())
                //自定义refresh_token刷新令牌对用户信息的检查，以确保用户信息仍然有效
                .userDetailsService(userDetailsService)

                .exceptionTranslator(auth2ResponseExceptionTranslator)
                .accessTokenConverter(defaultAccessTokenConverter);
    }*/

}
