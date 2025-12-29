package com.yelink.dfs.common;

import lombok.extern.slf4j.Slf4j;

/**
 * @description: 异常信息翻译
 * @author: shuang
 * @time: 2020/4/16
 */
@Slf4j
//@Component
public class Auth2ResponseExceptionTranslator extends BaseController /*implements WebResponseExceptionTranslator*/ {

    private static final String INVALIDTOKEN_EXPIRED = "Invalid refresh token (expired)";
    private static final String INVALIDGRANT_REFRESH = "Invalid refresh token";
    private static final String INVALIDGRANT_LOCKED = "locked";

    /*@Override
    public ResponseEntity<ResponseData> translate(Exception e) throws Exception {
        ResponseEntity.BodyBuilder status = ResponseEntity.ok();
        status.contentType(MediaType.APPLICATION_JSON);
        String message = "认证失败";
        if (e instanceof UnsupportedGrantTypeException) {
            return status.body(fail(RespCodeEnum.AUTHORIZATION_TYPE_NOT_SUPPORT));
        }
        if (e instanceof InvalidTokenException
                && StringUtils.containsIgnoreCase(e.getMessage(), INVALIDTOKEN_EXPIRED)) {
            return status.body(fail(RespCodeEnum.REFRESH_TOKEN_EXPIRED));
        }
        if (e instanceof InvalidScopeException) {
            return status.body(fail(message));
        }
        if (e instanceof InvalidGrantException) {
            if (StringUtils.containsIgnoreCase(e.getMessage(), INVALIDGRANT_REFRESH)) {
                return status.body(fail(RespCodeEnum.REFRESH_TOKEN_EXPIRED));
            }
            if (StringUtils.containsIgnoreCase(e.getMessage(), INVALIDGRANT_LOCKED)) {
                return status.body(fail(RespCodeEnum.USER_LOCKED));
            }
            return status.body(fail(RespCodeEnum.USER_OR_PASSWORD_ERROR));
        }
        return status.body(fail(message));
    }*/
}
