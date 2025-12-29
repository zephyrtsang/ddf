package com.yelink.dfs.open.v1.sys.dto;

import com.yelink.dfs.entity.sys.SysRouteEntity;
import com.yelink.dfs.entity.user.SysPermissionEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 路由和权限返回实体类DTO
 * @author: Chensn
 * @time: 2021/12/21
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SysRouteAndPermissionVO {

    /**
     * 权限对象
     */
    private SysPermissionEntity permissionEntity;

    /**
     * 路由对象
     */
    private SysRouteEntity routeEntity;

}
