package com.yelink.dfs.entity.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * APP权限维护绑定DTO
 *
 * @author Chensn
 * @Date 2021-05-18 11:56
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AppBindPermissionDTO {
    /**
     * 权限id 逗号分割
     */
    String permissionIds;

    /**
     * 角色id
     */
    Integer roleId;

}
