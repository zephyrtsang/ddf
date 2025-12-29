package com.yelink.dfs.service.impl.keycloak;


import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.entity.keycloak.AccessTokenResponse;
import com.yelink.dfs.manager.YelinkAppsInterface;
import com.yelink.dfs.service.keycloak.IAuthService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.JacksonUtil;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * @Description: 用户登录keycloak获取token
 * @Author: SQ
 * @Date: 2021/11/24 11:58
 * @Version:1.0
 */
@Service
@Slf4j
@AllArgsConstructor
public class AuthServiceImpl implements IAuthService {

    //    private WorkPropertise workPropertise;
    @Resource
    private YelinkAppsInterface yelinkAppsInterface;
    /*@Resource
    private ResteasyClient resteasyClient;
    @Resource
    private KeycloakSpringBootProperties keycloakSpringBootProperties;
    private static final String CREDENTIALS_SECRET = "secret";*/


    @Override
    public AccessTokenResponse getToken(String grantType, String username, String password, String refreshToken) throws Exception {
        /*if (REFRESH_TOKEN.equals(grantType)) {
            return refreshToken(refreshToken);
        } else {*/
//        try {
        //优先通过精制接口获取token
        return getTokenByJz(username, password);
        /*} catch (Exception e) {
            log.error("调用精制登录接口失败");
            //return auth(username, password);
            throw new ResponseException(RespCodeEnum.AUTHENTICATION_FAILED);
        }*/
//        }
    }

/*    @Override
    public AccessTokenResponse auth(String username, String password) {
        Keycloak keycloak = KeycloakBuilder.builder()
                .clientSecret(keycloakSpringBootProperties.getCredentials().get(CREDENTIALS_SECRET) + "")
                .clientId(keycloakSpringBootProperties.getResource())
                .serverUrl(keycloakSpringBootProperties.getAuthServerUrl())
                .realm(keycloakSpringBootProperties.getRealm())
                .grantType(OAuth2Constants.PASSWORD)
                .resteasyClient(resteasyClient)
                .username(username)
                .password(password)
                .build();
        return keycloak.tokenManager().getAccessToken();
    }*/

/*    private AccessTokenResponse refreshToken(String refreshToken) throws Exception {
        try {
            AdapterConfig adapterConfig = new AdapterConfig();
            adapterConfig.setAuthServerUrl(keycloakSpringBootProperties.getAuthServerUrl());
            adapterConfig.setRealm(keycloakSpringBootProperties.getRealm());
            adapterConfig.setResource(keycloakSpringBootProperties.getResource());
            Map<String, Object> map = new HashMap<>(8);
            map.put(CREDENTIALS_SECRET, keycloakSpringBootProperties.getCredentials().get(CREDENTIALS_SECRET) + "");
            adapterConfig.setCredentials(map);
            KeycloakDeployment deployment = KeycloakDeploymentBuilder.build(adapterConfig);
            return ServerRequest.invokeRefresh(deployment, refreshToken);
        } catch (ServerRequest.HttpFailure httpFailure) {
            //服务器响应验证结果错误
            String failureError = httpFailure.getError();
            if (StringUtils.isEmpty(failureError)) {
                throw new RefreshFailedException();
            }
            throw new RefreshFailedException(httpFailure.getError());
        }
    }*/

    @Override
    public AccessTokenResponse getTokenByJz(String username, String password) {
        JSONObject tokenByJz = yelinkAppsInterface.getTokenByJz(username, password);
        log.info("调用精制登录接口返回:" + tokenByJz.toJSONString());
        AccessTokenResponse accessTokenResponse = JacksonUtil.convertObject(tokenByJz, AccessTokenResponse.class);
        if (StringUtils.isNotBlank(accessTokenResponse.getToken())) {
            return accessTokenResponse;
        }
        throw new ResponseException(RespCodeEnum.AUTHENTICATION_FAILED);
    }


    @Override
    public AccessTokenResponse getToken(String grantType, String username, String password, String clientId, String clientSecret, String refreshToken) {
        return getTokenByJz(username, password);
    }

    /**
     * 此token为Master realm admin-cli token 仅限于内部程序使用
     * 默认过期时间为60sec 若程序执行时间超过60sec 可以设置keycloak:
     * Master realm Admin-cli clients Advanced Settings Access Token Lifespan 10 min
     *
     * @return Master token
     */
//    @Override
//    public String getMasterToken() {
//        String token = null;
//        String authServerUrl = workPropertise.getAuthServerUrl() + "realms/master/protocol/openid-connect/token";
//        MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
//        map.add("client_id", workPropertise.getResource());
//        map.add("username", workPropertise.getAdminUserName());
//        map.add("password", workPropertise.getAdminPassword());
//        map.add("grant_type", "password");
//        HttpHeaders httpHeaders = new HttpHeaders();
//        httpHeaders.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
//        HttpEntity<MultiValueMap<String, String>> multiValueMapHttpEntity = new HttpEntity<>(map, httpHeaders);
//        try {
//            ResponseEntity<String> responseEntity = restTemplate.exchange(authServerUrl, HttpMethod.POST, multiValueMapHttpEntity, String.class);
//            JSONObject jsonObject = JSON.parseObject(responseEntity.getBody());
//            // 获取值
//            token = jsonObject.getString("access_token");
//            log.debug("调用keycloak API获取Master token成功: {}", jsonObject);
//        } catch (Exception e) {
//            log.error("调用keycloak API获取Master token失败: ", e);
//        }
//        return "Bearer " + token;
//    }


}
