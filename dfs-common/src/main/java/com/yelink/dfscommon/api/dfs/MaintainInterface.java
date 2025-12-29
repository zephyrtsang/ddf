package com.yelink.dfscommon.api.dfs;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * @author zhuangwq
 * @description: 调用dfs维修模块统一接口
 * @time 2021/7/22 17:35
 */
@FeignClient(value = "dfs", path = "/api")
public interface MaintainInterface {

    /**
     * 删除权限相关sql
     */
    @DeleteMapping("/inner/delete/maintain/permission")
    void deleteMaintainPermissionSql();

    /**
     * 新增权限相关sql
     */
    @GetMapping("/inner/insert/maintain/permission")
    void insertMaintainPermissionSql();
}
