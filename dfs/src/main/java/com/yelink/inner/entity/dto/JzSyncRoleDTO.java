package com.yelink.inner.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Chensn
 * @description
 * @Date 2023/03/09
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class JzSyncRoleDTO {
    private static final long serialVersionUID = 1L;

    // 角色名称
    private String roleName;

    // 客户端名称
    private String client;

    // 是否客户端角色
    private String isClientRole;

}
