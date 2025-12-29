package com.yelink.inner.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/8/6
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class JzUserAccountDTO {
    private static final long serialVersionUID = 1L;

    /**
     * keycloakId
     */
    private String userId;
    /**
     * 用户名
     */
    private String loginName;
    /**
     * 中文名
     */
    private String nickName;
    /**
     * 角色
     */
    private List<String> realmRoles;
    /**
     * 头像url
     */
    private String avatarUrl;
    /**
     * 手机号
     */
    private String phone;
    /**
     * 邮件
     */
    private String email;
    /**
     * 是否启用
     */
    private Boolean enabled;
    /**
     * 属性
     */
    private Map attributes;
    /**
     * 创建时间
     */
    private Date createdAt;

}
