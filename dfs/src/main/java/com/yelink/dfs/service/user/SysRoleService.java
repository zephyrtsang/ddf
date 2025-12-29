package com.yelink.dfs.service.user;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.terminal.SysPadEntity;
import com.yelink.dfs.entity.user.SysRoleEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.entity.user.vo.RoleUserTreeVO;
import com.yelink.dfs.open.v1.role.dto.RoleSelectDTO;

import java.util.List;


/**
 * @description: 角色管理接口
 * @author: zhengfu
 * @time: 2020/12/10
 */
public interface SysRoleService extends IService<SysRoleEntity> {

    SysRoleEntity selectById(Integer roleId);

    List<SysRoleEntity> selectByUsername(String username);

    SysRoleEntity insert(SysRoleEntity sysRoleEntity, String token);

    void insert(SysRoleEntity sysRoleEntity);

    void updateById(SysRoleEntity sysRoleEntity, String username);

    SysRoleEntity deleteByRoleId(Integer roleId, String username);

    boolean roleIdIsExist(Integer id);

    Page<SysRoleEntity> list(Page<SysRoleEntity> page, String name, String code);

    /**
     * 角色绑定用户
     *
     * @param roleId
     * @param userIds
     */
    void bind(Integer roleId, String userIds, String removeUserIds, String username, String token, com.yelink.oplog.context.RequestContextHelper.RequestContext context);

    /**
     * 获取角色对应的用户列表
     *
     * @param roleIds 角色id列表
     */
    List<SysUserEntity> getMemberList(List<Integer> roleIds);

    void insertEntity(SysRoleEntity entity, String username);

    void judgeIsPermission(String username);

    /**
     * pad绑定角色
     *
     * @param roleId
     * @param padIds
     * @param removePadIds
     * @param username
     */
    void bindPadRole(Integer roleId, String padIds, String removePadIds, String username, String token, com.yelink.oplog.context.RequestContextHelper.RequestContext context);

    /**
     * 获取该角色对应的Pad列表
     *
     * @param id 角色id
     */
    List<SysPadEntity> getPadMemberList(String id);

    /**
     * 是否全选产线
     *
     * @param roleId
     * @return
     */
    Boolean whetherAllLine(Integer roleId);

    /**
     * 分页查
     * @param dto 入参
     * @return 分页结果
     */
    Page<SysRoleEntity> getPage(RoleSelectDTO dto);

    /**
     * 获取角色用户树
     * @return 角色用户树
     */
    List<RoleUserTreeVO> roleUserTree();

}
