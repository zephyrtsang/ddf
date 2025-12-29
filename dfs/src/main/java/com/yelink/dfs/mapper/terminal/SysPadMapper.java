package com.yelink.dfs.mapper.terminal;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.terminal.SysPadEntity;
import com.yelink.dfs.entity.user.SysPermissionEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface SysPadMapper extends BaseMapper<SysPadEntity> {
    /**
     * 根据Pad id获取Pad权限
     *
     * @param id Pad Id
     */
    List<SysPermissionEntity> getPadPermission(Integer id);

    /**
     * 根据Pad Mac获取Pad
     *
     * @param mac Pad mac
     */
    SysPadEntity selectByPadMac(String mac);

    /**
     * 更新Pad基础信息
     * */
    void updatePad(SysPadEntity sysPadEntity);

    /**
     * 根据Pad id删除Pad
     * */
    void deleteByPadId(Integer padId);

    /**
     * 获取pad和用户权限交集
     *
     * @param id Pad Id
     * @param username 用户名
     * */
    List<SysPermissionEntity> getCrossPadPermission(Integer id, String username);

    /**
     * 根据设备MAC 和用户名获取设备权限
     * @param mac
     * @param username
     * @return
     */
    List<SysPermissionEntity> getPadPermissionList(String mac, String username);

    /**
     * 通过角色id 获取所有pad
     * @param id
     * @return
     */
    List<SysPadEntity> selectPadListByRoleId(Integer id);

    List<SysPadEntity> selectByIds(List<String> roleIds);
}
