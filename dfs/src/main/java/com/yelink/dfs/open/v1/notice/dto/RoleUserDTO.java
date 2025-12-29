package com.yelink.dfs.open.v1.notice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RoleUserDTO {

    /**
     * 角色名
     */
    @NotNull
    private String roleName;

    /**
     * 用户名
     */
    private String username;

}
