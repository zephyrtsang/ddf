package com.yelink.dfs.config.third;

import com.yelink.dfs.entity.user.SysUserEntity;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;


/**
 * @Description: 第三方认证实体
 * @Author: zengzhengfu
 * @Date: 2023/12/8
 */
public class ThirdAuthenticationToken extends AbstractAuthenticationToken {

    private final SysUserEntity principal;
    private final String token;


    /**
     * 授权信息
     *
     * @param principal   LoginUserPojo
     * @param token       token
     * @param authorities 角色清单
     */
    public ThirdAuthenticationToken(SysUserEntity principal, String token, Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
        this.principal = principal;
        this.token = token;
        this.setAuthenticated(true);
    }


    @Override
    public SysUserEntity getPrincipal() {
        return principal;
    }

    @Override
    public String getCredentials() {
        return token;
    }
}
