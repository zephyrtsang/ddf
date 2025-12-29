package com.yelink.dfs.service.user;


import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.user.SysPermissionEntity;
import com.yelink.dfs.entity.user.dto.BindPermissionDTO;
import com.yelink.dfs.entity.user.dto.PermissionExportDTO;
import com.yelink.dfs.entity.user.dto.SysPermissionDTO;
import com.yelink.dfs.entity.user.dto.WorkCenterPermissionExportDTO;
import com.yelink.dfs.open.v1.permission.dto.RolePermissionBindDTO;

import java.io.InputStream;
import java.util.List;
import java.util.Set;

/**
 * @description: 权限服务接口
 * @author: shuang
 * @time: 2020/4/20
 */
public interface SysPermissionService extends IService<SysPermissionEntity> {

    /**
     * 通过用户id查询权限列表
     *
     * @param id
     * @return
     */
    Set<SysPermissionEntity> list(Integer id);

    /**
     * 角色绑定权限，角色绑定产线
     *
     * @param roleId
     * @param bindPermissionDTO
     * @param username
     */
    void bind(Integer roleId, BindPermissionDTO bindPermissionDTO, String username, com.yelink.oplog.context.RequestContextHelper.RequestContext context);

    /**
     * 获取该角色绑定和未绑定的权限列表
     *
     * @param roleId
     * @param username
     * @return
     */
    List<SysPermissionDTO> getAllPermissionListByRoleId(Integer roleId, String username);

    /**
     * 获取角色对应的产线列表
     *
     * @param roleId 角色ID
     * @return
     */
    List<ProductionLineEntity> getLineByRoleId(Integer roleId);

    /**
     * 获取登录用户对应的权限列表
     *
     * @param username 登录用户
     * @return
     */
    List<SysPermissionEntity> getPermissionListByUsername(String username);

    /**
     * 获取该角色的Pad权限列表
     *
     * @param roleId
     * @param username
     * @return
     */
    List<SysPermissionDTO> getAllPadPermissionListByRoleId(Integer roleId, String username);

    /**
     * 获取登录Pad用户绑定的权限列表
     */
    List<SysPermissionEntity> getPadPermissionListByUsername(String username);

    /**
     * 绑定Pad角色权限
     *
     * @param roleId
     * @param permissionIds
     * @param username
     */
    void bindPad(Integer roleId, String permissionIds, String username);


    /**
     * 更新当前企业小程序权限
     */
    void updateAppPermission();

    /**
     * 判断当前企业小程序按钮权限是否缺失
     */
    void judgeAppButtonPermission();

    /**
     * 新增权限
     *
     * @param sysPermissionEntity
     */
    SysPermissionEntity addPermission(SysPermissionEntity sysPermissionEntity);

    /**
     * 删除id权限
     *
     * @param id
     */
    void removeById(String id);

    SysPermissionEntity update(SysPermissionEntity sysPermissionEntity);

    /**
     * 变更菜单的可用状态
     *
     * @param name     菜单名
     * @param isEnable 是否可用
     */
    void changeEnable(String name, Boolean isEnable);

    /**
     * 新增小程序权限 （for 对外接口）
     *
     * @param permissionEntity
     * @return
     */
    SysPermissionEntity addAppPermission(SysPermissionEntity permissionEntity);

    SysPermissionEntity copyAppPermission(String id) throws InterruptedException;

    void batchAddPermissions(List<SysPermissionEntity> sysPermissionEntities);

    /**
     * 小程序权限列表
     *
     * @param username
     * @return
     */
    List<SysPermissionEntity> getAppPermissionListByUsername(String username);

    /**
     * 获取详情
     */
    SysPermissionEntity getDetailById(String id);

    /**
     * 获取小程序列表
     */
    List<SysPermissionEntity> getAppList();

    /**
     * 通过id查询app权限信息
     *
     * @param id
     * @return
     */
    SysPermissionEntity getAppDetailById(String id);

    /**
     * 查询web端所有的权限列表
     */
    List<SysPermissionEntity> getPermissionAllList();

    /**
     * 告知精制端，精制角色-在线小程序变更
     */
    void noticeJingZhiRolebindApp(Integer roleId);

    /**
     * 绑定角色权限
     *
     * @param dto 入参
     */
    void bindRolePermission(RolePermissionBindDTO dto);

    /**
     * 解绑角色权限
     *
     * @param dto 入参
     */
    void unbindRolePermission(RolePermissionBindDTO dto);

    List<WorkCenterPermissionExportDTO> getWorkCenterPermissions(List<Integer> roleIds);

    List<PermissionExportDTO> getPermissions(List<Integer> roleIds);

    void importExcel(String originalFilename, InputStream inputStream, String username, String token);


}
