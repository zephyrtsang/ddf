package com.yelink.dfs.entity.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 用户查询条件对象
 *
 * @author Chensn
 * @Date 2022-09-17 15:37
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class UserSelectDTO {

    private Integer current;
    private Integer size;
    private String username;
    private String nickname;
    private String roleName;
    private String key;
    private String sort;
    private String mobile;
    private String email;
    private String jobNumber;
    private String post;
    private String departmentName;
    private List<String> roleNames;
    /**
     * enable or disable
     */
    private String userState;
    /**
     * 用户ID数组
     */
    private List<Integer> userIds;

}
