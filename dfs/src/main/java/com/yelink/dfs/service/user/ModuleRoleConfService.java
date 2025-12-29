package com.yelink.dfs.service.user;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.user.ModuleRoleConfEntity;
import com.yelink.dfs.entity.user.dto.ModuleRoleSelectDTO;
import com.yelink.dfs.entity.user.dto.ModuleRoleUpdateDTO;


/**
 * @description: 模块角色定义接口
 * @author: zhengfu
 * @time: 2020/12/10
 */
public interface ModuleRoleConfService extends IService<ModuleRoleConfEntity> {

    /**
     * 获取模块角色表
     *
     * @return
     */
    Page<ModuleRoleConfEntity> list(ModuleRoleSelectDTO selectDTO);

    /**
     * 更新模块角色表
     *
     * @return
     */
    void updateModuleRole(ModuleRoleUpdateDTO updateDTO);
}
