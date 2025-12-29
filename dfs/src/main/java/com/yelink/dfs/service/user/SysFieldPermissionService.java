package com.yelink.dfs.service.user;


import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.user.SysFieldPermissionEntity;
import com.yelink.dfs.entity.user.dto.FieldBindPermissionDTO;

import java.util.List;

/**
 * @description: 权限服务接口
 * @author: shuang
 * @time: 2020/4/20
 */
public interface SysFieldPermissionService extends IService<SysFieldPermissionEntity> {

    /**
     * 获取该角色绑定的字段权限列表
     *
     * @param roleId 角色ID
     */
    List<SysFieldPermissionEntity> getFieldPermissionListByRole(Integer roleId);

    /**
     * 更新该角色绑定的字段权限
     *
     */
    void updateFieldPermissionByRole(FieldBindPermissionDTO dto);

}
