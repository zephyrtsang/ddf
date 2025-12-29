package com.yelink.dfs.mapper.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.terminal.AppsEntity;
import com.yelink.dfs.entity.user.SysPermissionEntity;
import com.yelink.dfs.entity.user.SysRoleBindPermissionEntity;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

/**
 * @description: 权限查询接口
 * @author: shuang
 * @time: 2020/4/20
 */
@Repository
public interface SysPermissionMapper extends BaseMapper<SysPermissionEntity> {

    /**
     * 通过用户id查询权限列表
     *
     * @param id
     * @return
     */
    Set<SysPermissionEntity> selectListByUserId(Integer id);

    /**
     * 通过角色id删除角色权限关系
     *
     * @param roleId 角色ID
     */
    void deletePermissionRoleByRoleId(Integer roleId, List<String> permissionIds);

    /**
     * 批量插入角色绑定权限关系
     *
     * @param list
     */
    void insertUserPermissionBatch(List<SysRoleBindPermissionEntity> list);

    /**
     * 获取该角色的权限列表
     *
     * @param roleId 角色ID
     * @return
     */
    List<SysPermissionEntity> getPermissionListByRoleId(Integer roleId);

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
     * @param username
     * @param isWeb
     * @param serviceNames
     * @return
     */
    List<SysPermissionEntity> getPermissionListByUsername(String username, Integer isWeb, List<String> serviceNames);

    /**
     * 角色绑定单个产线
     *
     * @param lineId
     * @param roleId
     */
    void insertUserLine(Integer lineId, Integer roleId);

    /**
     * 获取登录Pad用户绑定的权限列表
     *
     * @param username
     * @return
     */
    List<SysPermissionEntity> getPadPermissionListByUsername(String username);

    /**
     * 从全量表获取所有一级Pad权限名称列表
     *
     * @return
     */
    List<SysPermissionEntity> getAllFirstPadPermission();

    /**
     * 获取该Pad的权限列表
     *
     * @param padId
     * @return
     */
    List<SysPermissionEntity> getPermissionListByPadId(String padId);

    /**
     * 批量删除权限
     *
     * @param permissionList
     */
    void deletePermissionBatch(@Param("permissionList") List<SysPermissionEntity> permissionList);

    /**
     * 批量插入权限
     *
     * @param permissionList
     */
    void insertPermissionBatch(@Param("permissionList") List<SysPermissionEntity> permissionList);

    /**
     * 批量删除重复权限
     *
     * @param
     */
    void deleteUserPermissionBatch();

    /**
     * 获取所有小程序权限
     *
     * @return
     */
    List<SysPermissionEntity> selectAllAppPermission();


    /**
     * 查询角色的小程序权限
     *
     * @param roleId 角色id
     * @return
     */
    List<SysPermissionEntity> selectPadPermissionById(Integer roleId);

    /**
     * 查询角色的web权限
     *
     * @param roleId 角色id
     * @return
     */
    List<SysPermissionEntity> selectWebPermissionById(Integer roleId);

    /**
     * 获取所有启用的pad菜单
     *
     * @return
     */
    List<SysPermissionEntity> selectAllEnablePadPermission();

    /**
     * 通过权限id list 获取app权限列表
     *
     * @param ids 权限id list
     * @return
     */
    List<SysPermissionEntity> getListByAppPermissionIds(List<String> ids);

    /**
     * 根据权限id 更新小程序名称
     *
     * @param appsEntities 小程序列表
     */
    void updateAppNameById(List<AppsEntity> appsEntities);

    /**
     * 根据权限id 更新小程序名称
     *
     */
    void updateAppById(SysPermissionEntity sysPermissionEntity);


    /**
     * 根据权限id 更新小程序权限名称
     *
     * @param appsEntities 小程序列表
     */
    void updatePermissionNameById(List<AppsEntity> appsEntities);

    /**
     * 删除角色绑定权限
     *
     * @param permissionIds
     */
    void deleteRolePermissions(List<String> permissionIds);

    /**
     * 获取全量按钮权限
     *
     * @param someAppIds
     * @return
     */
    List<SysPermissionEntity> getAllButtonPermission(List<String> someAppIds);

    /**
     * 获取权限父id
     *
     * @param buttonPermission
     * @return
     */
    String selectPermissionParentId(String buttonPermission);

    /**
     * 获取小程序权限by roleID
     *
     * @param roleId
     * @return
     */
    List<SysPermissionEntity> getAppPermissionListByRoleId(Integer roleId);

    /**
     * 通过小程序id查询小程序表中的名称
     *
     * @param appId
     * @return
     */
    SysPermissionEntity getAppByAppId(String appId);

    /**
     * 通过小程序id查询小程序表中的名称
     *
     * @param appId
     * @return
     */
    List<SysPermissionEntity> getButtonByAppId(String appId);

    /**
     * 新增权限
     *
     * @param sysPermissionEntity
     */
    void insertPermission(SysPermissionEntity sysPermissionEntity);

    /**
     * 新增小程序权限
     *
     * @param permissionEntity
     */
    void addAppPermission(SysPermissionEntity permissionEntity);

    /**
     * 初始化角色权限
     *
     * @param id
     */
    void initRolePermission(@Param("id") String id);
    /**
     * 删除小程序权限全量表
     */
    void deleteAppPermissions(List<String> permissionIds);
}
