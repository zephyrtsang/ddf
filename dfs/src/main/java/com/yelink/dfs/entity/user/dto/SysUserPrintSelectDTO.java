package com.yelink.dfs.entity.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @Description: 用户打印实体类
 * @Author: SQ
 * @Date: 2021/12/28 11:21
 * @Version:1.0
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SysUserPrintSelectDTO {
    /**
     * 用户名
     */
    private String username;
    /**
     * 用户姓名
     */
    private String nickname;
    /**
     * 用户角色
     */
    private String roleName;
    /**
     * 多个用户角色
     */
    private List<String> roleNames;
    /**
     * email
     */
    private String departmentName;

    /**
     * 标签规则id
     */
    private Integer ruleId;

    /**
     * 是否已打印
     */
    private Boolean isPrint;

    /**
     * 多个用户名
     */
    private String userNames;

    /**
     * 当前页，默认1
     */
    private Integer current;

    /**
     * 每页显示条数，默认20
     */
    private Integer size;
}
