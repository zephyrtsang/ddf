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
public class JzRoleDTO {
    private static final long serialVersionUID = 1L;

    // 角色ID
    private String roleId;

    // 角色名称
    private String roleName;

    // 角色描述
    private String description;

}
