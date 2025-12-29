package com.yelink.dfs.mapper.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.terminal.SysPadBindRoleEntity;
import com.yelink.dfs.entity.terminal.SysPadEntity;
import com.yelink.dfs.entity.user.SysRoleEntity;
import com.yelink.dfs.entity.user.SysUserRoleEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @description:
 * @author: shuang
 * @time: 2020/6/10
 */
@Repository
public interface SysRoleMapper extends BaseMapper<SysRoleEntity> {

    /**
     * 分页、模糊查询
     *
     * @param page
     * @param name 角色名
     * @param code 角色编号
     * @return
     * @author: yejiarun
     * @time: 2020/6/10
     */
    Page<SysRoleEntity> listAll(Page<SysRoleEntity> page, String name, String code);

    /**
     * 删除角色绑定的产线
     *
     * @param lineId 产线ID
     */
    void removeRoleBindLineByLineId(Integer lineId);

    /**
     * 查询pad绑定的角色
     */
    List<SysPadBindRoleEntity> selectRoleBindPad(Integer parseInt);

    /**
     * 通过角色id删除Pad角色关系
     *
     * @param roleId
     */
    void deletePadRoleByRoleId(Integer roleId);

    /**
     * 批量插入角色Pad关系
     *
     * @param list
     */
    void insertPadRoleBatch(List<SysPadBindRoleEntity> list);

    /**
     * 获取该角色对应的pad列表
     *
     * @param id pad id
     * @return
     */
    List<SysPadEntity> getPadMemberList(Integer id);

}
