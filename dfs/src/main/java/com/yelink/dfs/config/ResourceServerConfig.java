package com.yelink.dfs.config;

/**
 * @description: 资源服务器配置:此处提供的任何规则都适用于存在承载令牌的情况
 * @author: shuang
 * @time: 2020/4/17
 */
//@Configuration
//@EnableResourceServer
//@AllArgsConstructor
//@ConditionalOnProperty(value = "oauthModel.type", havingValue = SPRING_SECURITY, matchIfMissing = true)
public class ResourceServerConfig /*extends ResourceServerConfigurerAdapter*/ {

    /*private AuthExceptionEntryPoint authExceptionEntryPoint;
    private CustomAccessDeniedHandler customAccessDeniedHandler;
    private PermitAllSecurityConfig permitAllSecurityConfig;*/


    /*@Override
    public void configure(ResourceServerSecurityConfigurer resources) {
        resources.resourceId("dfs-service").stateless(true)
                .authenticationEntryPoint(authExceptionEntryPoint)
                .accessDeniedHandler(customAccessDeniedHandler);
    }*/
//    @Override
//    public void configure(HttpSecurity http) throws Exception {
//        http
                //必须要有该资源服务器的读权限
//                .antMatchers("/**").access("#oauth2.hasScope('all')");
//                //必须要有写权限
//                .antMatchers("/user/save*/**").access("#oauth2.hasScope('write')")
//                .and()
//                .authorizeRequests()
//                //必须要有写权限
//                .antMatchers("/model/**").access("#oauth2.hasScope('read')")
//                .and()
//                .authorizeRequests()
//                //表示不需要令牌也可以访问
//                .apply(permitAllSecurityConfig)
//                .and()
//                .authorizeRequests()
//                .antMatchers(PermitUrl.PERMIT_URL_LIST.toArray(new String[0])).permitAll()
//                .anyRequest().authenticated()
//                .and()
//                .exceptionHandling()
//                .authenticationEntryPoint((request, response, authException) -> response.sendError(HttpServletResponse.SC_UNAUTHORIZED))
//                .and()
//                .csrf().disable()
//                .httpBasic();
//    }
}
