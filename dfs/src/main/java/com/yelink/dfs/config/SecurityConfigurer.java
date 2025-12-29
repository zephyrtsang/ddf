
package com.yelink.dfs.config;

/**
 * @Description: 安全配置
 * @Author: zhengfu
 * @Date: 2020/11/19
 */

/*@Configuration
@EnableWebSecurity
@AllArgsConstructor
@EnableGlobalMethodSecurity(prePostEnabled = true)
@ConditionalOnProperty(value = "oauthModel.type", havingValue = SPRING_SECURITY, matchIfMissing = true)*/
public class SecurityConfigurer /*extends WebSecurityConfigurerAdapter*/ {


    /*@Bean
    @Override
    public UserDetailsService userDetailsService() {
        return new UserDetailsServiceImpl();
    }*/

    /**
     * 实现 OAuth2 的 password 模式必须要指定的授权管理 Bean
     *
     * @return
     * @throws Exception
     */
    /*@Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }*/


    /*@Override
    public void configure(WebSecurity web) throws Exception {
        // 将 check_token 暴露出去，否则资源服务器访问时报 403 错误
        //资源服务器需要访问 /oauth/check_token 端点来检查 access_token 的有效性
        web.ignoring().antMatchers("/oauth/check_token", "/oauth/user/logout");
    }*/

    /*@Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService()).passwordEncoder(passwordEncoder());
    }*/


    /**
     * oauth2必须要的加密:支持多种加密方式
     *
     * @return
     */
    /*@Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }*/


}
