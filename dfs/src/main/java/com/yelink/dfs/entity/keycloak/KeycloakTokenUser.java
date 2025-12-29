package com.yelink.dfs.entity.keycloak;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * @Description: KeyCloak通过token获取解析用户
 * @Author: SQ
 * @Date: 2021/12/6 15:37
 * @Version:1.0
 * @JsonIgnoreProperties(ignoreUnknown = true) 注解：如果json 字符串中的字段数量多于类的字段，会报错Unrecognized field
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class KeycloakTokenUser {

    /**
     * 用户名
     */
    @JsonProperty("preferred_username")
    private String username;
    /**
     * 邮件名
     */
    private String email;
}
