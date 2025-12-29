package com.yelink.dfs.entity.statement.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfs.entity.user.SysRoleEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author sunwu
 * @Date 2022/6/20 14:32
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RolePermissionExportDTO {
    // 角色名称	角色描述	用户列表	pad列表

    @ExcelProperty(value = "角色名称")
    private String name;

    @ExcelProperty(value = "角色描述")
    private String description;

    @ExcelProperty(value = "用户列表")
    private String users;

    @ExcelProperty(value = "pad列表")
    private String pads;


    public static RolePermissionExportDTO convertToExportDTO(SysRoleEntity roleEntity) {
        return RolePermissionExportDTO.builder()
                .name(roleEntity.getName())
                .description(roleEntity.getDescription())
                .users(roleEntity.getUsers())
                .pads(roleEntity.getPads())
                .build();
    }
}
