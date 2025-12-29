package com.yelink.dfs.entity.user.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author 角色用户树
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RoleUserTreeVO {
    private Integer roleId;
    private String roleName;
    private List<User> users;

    @Data
    @Builder
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class User {
        private Integer userId;
        private String username;
        private String nickname;
    }
}
