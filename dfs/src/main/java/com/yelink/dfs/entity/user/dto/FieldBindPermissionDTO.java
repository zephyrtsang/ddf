package com.yelink.dfs.entity.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 字段权限维护绑定DTO
 *
 * @author Chensn
 * @Date 2021-05-18 11:56
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FieldBindPermissionDTO {
    /**
     * 权限编码
     */
    List<String> permissionCodes;

    /**
     * 角色id
     */
    Integer roleId;

}
