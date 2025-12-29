package com.yelink.dfs.service.impl.user;

import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.user.MyAuthenticationUser;
import com.yelink.dfs.entity.user.MyAuthenticationUserDetail;
import com.yelink.dfs.entity.user.SysPermissionEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfscommon.constant.dfs.EnabledEnum;
import com.yelink.dfs.service.user.SysPermissionService;
import com.yelink.dfs.service.user.SysUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @description:
 * @author: shuang
 * @time: 2020/4/14
 */
@Slf4j
@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    @Lazy
    @Resource
    private SysUserService sysUserService;
    @Lazy
    @Resource
    private SysPermissionService sysPermissionService;

    /**
     * //        String username：用户名
     * //        String password： 密码
     * //        boolean enabled： 账号是否可用
     * //        boolean accountNonExpired：账号是否过期
     * //        boolean credentialsNonExpired：密码是否过期
     * //        boolean accountNonLocked：账号是否锁定
     * //        Collection<? extends GrantedAuthority> authorities)：用户权限列表
     * myAuthenticationUserDetail :自定义的用户其他信息
     *
     * @param username
     * @return
     * @throws UsernameNotFoundException
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("username is:{}" , username);
        //免密登录临时方案
        SysUserEntity sysUserEntity = sysUserService.lambdaQuery().eq(SysUserEntity::getUsername, username).one();
        if (sysUserEntity == null) {
            sysUserEntity = sysUserService.lambdaQuery().eq(SysUserEntity::getUsername, Constant.ADMIN).one();
        }


        Set<SysPermissionEntity> sysPerimissionEntities = sysPermissionService.list(sysUserEntity.getId());
        //查询权限信息
        sysPerimissionEntities = Optional.ofNullable(sysPerimissionEntities)
                .orElseGet(HashSet::new);
        List<GrantedAuthority> grantedAuthoritys =
                sysPerimissionEntities.stream().map(sysPerimissionEntitiy -> new SimpleGrantedAuthority(sysPerimissionEntitiy.getName())).collect(Collectors.toList());

        MyAuthenticationUserDetail myAuthenticationUserDetail =
                MyAuthenticationUserDetail.builder().compId(sysUserEntity.getCompId()).email(sysUserEntity.getEmail())
                        .headerUrl(sysUserEntity.getHeaderUrl()).mobile(sysUserEntity.getMobile())
                        .nickname(sysUserEntity.getNickname()).jobNumber(sysUserEntity.getJobNumber()).build();

        return new MyAuthenticationUser(sysUserEntity.getUsername(), sysUserEntity.getPassword(),
                EnabledEnum.getEnabledByCode(sysUserEntity.getEnabled()),
                EnabledEnum.getEnabledByCode(sysUserEntity.getAccountNonExpired()), EnabledEnum.getEnabledByCode(sysUserEntity.getCredentialsNonExpired()),
                EnabledEnum.getEnabledByCode(sysUserEntity.getAccountNonLocked()), grantedAuthoritys, myAuthenticationUserDetail);
    }

}
