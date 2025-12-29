package com.yelink.dfs.open.v1.permission.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RolePermissionBindDTO {

    /**
     * 权限id
     */
    @Schema(description = "角色名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "角色名称不能为空")
    private String roleName;

    /**
     * 权限名称
     */
    @Schema(description = "权限id集合", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "权限id集合不能为空")
    private List<String> permissionIds;


}
