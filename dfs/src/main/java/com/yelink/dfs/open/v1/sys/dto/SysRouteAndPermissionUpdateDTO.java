package com.yelink.dfs.open.v1.sys.dto;

import com.yelink.dfs.open.v1.permission.dto.SysPermissionUpdateDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 路由和权限更新实体类DTO
 * @author: Chensn
 * @time: 2021/12/21
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SysRouteAndPermissionUpdateDTO {

    /**
     * 权限更新对象
     */
    private SysPermissionUpdateDTO permissionUpdateDTO;

    /**
     * 路由更新对象
     */
    private SysRouteUpdateDTO routeUpdateDTO;

}
