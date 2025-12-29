package com.yelink.dfs.mapper.terminal;

import com.yelink.dfs.entity.terminal.SysPadBindPermissionEntity;

import java.util.List;

public interface SysPadBindPermissionMapper {
    /**
     * 绑定Pad权限信息
     */
    void bandPadPermission(List<SysPadBindPermissionEntity> sysPadBindPermissionList);

    /**
     * 通过Pad Id删除绑定信息
     * */
    void deletePermissionByPadId(Integer padId);
}
