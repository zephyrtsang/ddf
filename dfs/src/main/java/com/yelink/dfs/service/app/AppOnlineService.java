package com.yelink.dfs.service.app;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.open.v2.common.config.dto.AppOnlineInsertDTO;
import com.yelink.dfscommon.entity.dfs.app.AppOnlineEntity;

import java.util.List;

/**
 * 在线小程序清单Service接口
 */
public interface AppOnlineService extends IService<AppOnlineEntity> {

    /**
     * 根据applicationId查询小程序信息
     *
     * @param applicationId 小程序ID
     * @return 小程序信息
     */
    AppOnlineEntity getByApplicationId(String applicationId);

    /**
     * 根据权限ID查询小程序信息
     *
     * @param permissionId 权限ID
     * @return 小程序信息
     */
    AppOnlineEntity getByPermissionId(String permissionId);

    /**
     * dfs权限绑定精制在线小程序
     *
     * @return
     */
    void bind(List<AppOnlineInsertDTO> insertDTOs);
}