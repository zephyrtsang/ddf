package com.yelink.dfscommon.entity.sync;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * @author Chensn
 * @Describtion dfs创建精制用户Entity
 * @Date 2022-03-25 12:04
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SyncJzUserEntity implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;

    /**
     * 用户自定义属性
     */
    private Object attributes;

    /**
     * 头像url
     */
    private String avatarUrl;

    /**
     * 创建者
     */
    private String creater;

    /**
     * 邮件地址
     */
    private String email;

    /**
     * 登录名
     */
    private String loginName;

    /**
     * 用户昵称
     */
    private String nickName;

    /**
     * 用户密码
     */
    private String password;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 域角色列表
     */
    private List<String> realmRoles;

    /**
     * ic卡卡号
     */
    private String smartCardNumber;


}
