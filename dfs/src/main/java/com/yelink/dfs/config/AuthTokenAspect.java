package com.yelink.dfs.config;

import com.yelink.dfs.common.BaseController;
import lombok.extern.slf4j.Slf4j;


/**
 * @Description: 密码模式登录成功数据返回
 * @Author: zhengfu
 * @Date: 2020/11/19
 */
@Slf4j
//@Component
//@Aspect
//@ConditionalOnProperty(value = "oauthModel.type", havingValue = SPRING_SECURITY, matchIfMissing = true)
public class AuthTokenAspect extends BaseController {

    /*@Around("execution(* org.springframework.security.oauth2.provider.endpoint.TokenEndpoint.postAccessToken(..))")
    public Object handleControllerMethod(ProceedingJoinPoint pjp) throws Throwable {
        // 放行
        Object proceed = pjp.proceed();
        ResponseEntity<OAuth2AccessToken> responseEntity = (ResponseEntity<OAuth2AccessToken>) proceed;
        OAuth2AccessToken body = responseEntity.getBody();
        if (responseEntity.getStatusCode().is2xxSuccessful() && body.getRefreshToken() != null) {
            return ResponseEntity
                    .status(200)
                    .body(success(body));
        }
        return proceed;
    }*/
}
