package com.yelink.inner.entity.dto;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author Chensn
 * @description
 * @Date 2023/03/09
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class JzUserDTO {
    private static final long serialVersionUID = 1L;

    // keycloakId
    private String id;
    //IM用户名
    private String imUserName;

    // 用户名
    private String username;
    // 用户中文名
    private String firstName;

    private String lastName;
    private String email;
    // 用户其他属性
    private JSONObject attributes;
    // 启用/禁用
    private Boolean enabled;
    // 手机号
    private String phone;

    /**
     * 精制绑定的角色
     */
    private List<String> realmRoles;


}
