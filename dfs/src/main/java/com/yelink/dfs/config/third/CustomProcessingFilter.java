package com.yelink.dfs.config.third;

//import org.keycloak.adapters.springsecurity.KeycloakAuthenticationException;
//import org.keycloak.adapters.springsecurity.filter.KeycloakAuthenticationProcessingFilter;
/**
 * @Description: 鉴权失败处理器
 * @Author: zengzhengfu
 * @Date: 2023/12/7
 */
/*public class CustomProcessingFilter extends KeycloakAuthenticationProcessingFilter {

    private final ThirdAuthenticationService thirdAuthenticationService;

    public CustomProcessingFilter(AuthenticationManager authenticationManager, ThirdAuthenticationService thirdAuthenticationService) {
        super(authenticationManager);
        this.thirdAuthenticationService = thirdAuthenticationService;
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
            throws AuthenticationException, IOException, ServletException {

        try {
            return super.attemptAuthentication(request, response);
        } catch (KeycloakAuthenticationException e) {
            //捕获token校验失败的异常，交给第三方校验的实现类判断
            return thirdAuthenticationService.attemptAuthentication(e, request, response);
        }
    }
}*/
