package com.yelink.dfs.service.keycloak;


import com.yelink.dfs.entity.user.SysRoleEntity;
import com.yelink.dfs.entity.user.SysUserEntity;

/**
 * @Description: keyCloak的Service
 * @Author: SQ
 * @Date: 2021/11/24 11:58
 * @Version:1.0
 */
public interface KeyCloakService {
    /**
     * keycloak——添加用户
     *
     * @param sysUserEntity
     * @return
     */
    SysUserEntity addUser(SysUserEntity sysUserEntity);

    /**
     * 修改用户
     *
     * @param sysUserEntity
     */
    void updateUser(SysUserEntity sysUserEntity);

    /**
     * 重置密码
     *
     * @param sysUserEntity
     * @param newPassword
     */
    void resetPassword(SysUserEntity sysUserEntity, String newPassword);

    /**
     * 切换禁用、启用状态
     *
     * @param disOrEnable
     * @param sysUserEntity
     */
    void changeStatus(String disOrEnable, SysUserEntity sysUserEntity);

}
