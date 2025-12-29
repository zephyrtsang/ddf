package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.entity.dfs.SysPermissionEntity;
import com.yelink.dfscommon.entity.dfs.SysRouteEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author xiong
 * @description: 调用dfs用户模块工单统一接口
 * @time 2021/7/9 11:35
 */
@FeignClient(value = "dfs", path = "/api")
public interface SysPermissionInterface {

    /**
     * 批量添加权限
     * @return
     */
    @PostMapping("/inner/permission/batch/add")
    ResponseData batchAddPermissions(@RequestBody List<SysPermissionEntity> sysPermissionEntities);

    /**
     * 批量添加路由
     * @return
     */
    @PostMapping("/inner/route/batch/add")
    ResponseData batchAddRoutes(@RequestBody List<SysRouteEntity> sysRouteEntities);

}
