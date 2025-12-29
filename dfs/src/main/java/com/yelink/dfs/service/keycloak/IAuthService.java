package com.yelink.dfs.service.keycloak;

import com.yelink.dfs.entity.keycloak.AccessTokenResponse;

/**
 * @Description: 用户登录keycloak获取token
 * @Author: SQ
 * @Date: 2021/11/24 11:58
 * @Version:1.0
 */
public interface IAuthService {
    /**
     * 获取当前用户的accessToken
     *
     * @param grantType
     * @param username
     * @param password
     * @param refreshToken
     * @return
     */
    AccessTokenResponse getToken(String grantType, String username, String password, String refreshToken) throws Exception;


    /**
     * 密码模式获取token信息
     *
     * @param username
     * @param password
     * @return
     */
//    AccessTokenResponse auth(String username, String password);

    AccessTokenResponse getTokenByJz(String username, String password);

    /**
     * 获取Client的token
     *
     * @param grantType
     * @param username
     * @param password
     * @param clientId
     * @param clientSecret
     * @param refreshToken
     * @return
     */
    AccessTokenResponse getToken(String grantType, String username, String password, String clientId, String clientSecret, String refreshToken);

    /**
     * 获取Master域管理员token
     *
     * @return Master token
     */
    // String getMasterToken();
}
