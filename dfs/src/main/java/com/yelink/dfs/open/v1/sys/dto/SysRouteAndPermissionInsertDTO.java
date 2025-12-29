package com.yelink.dfs.open.v1.sys.dto;

import com.yelink.dfs.open.v1.permission.dto.SysPermissionInsertDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 路由和权限新增实体类DTO
 * @author: Chensn
 * @time: 2021/12/21
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SysRouteAndPermissionInsertDTO {

    /**
     * 权限新增对象
     */
    private SysPermissionInsertDTO permissionInsertDTO;

    /**
     * 路由新增对象
     */
    private SysRouteInsertDTO routeInsertDTO;

}
