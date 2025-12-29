package com.yelink.dfs.entity.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.security.core.SpringSecurityCoreVersion;

import java.io.Serializable;

/**
 * @description: 扩展用户信息对象
 * @author: shuang
 * @time: 2020/6/2
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class MyAuthenticationUserDetail implements Serializable {

    private static final long serialVersionUID = SpringSecurityCoreVersion.SERIAL_VERSION_UID;

    /**
     * varchar(100) DEFAULT NULL COMMENT '用户头像地址'
     */
    protected String headerUrl;
    /**
     * int(11) DEFAULT NULL COMMENT '手机号'
     */
    protected String mobile;
    /**
     * varchar(128) DEFAULT NULL COMMENT '邮箱'
     */
    protected String email;
    /**
     * varchar(32) NOT NULL COMMENT '用户昵称'
     */
    protected String nickname;
    /**
     * cid
     */
    protected Integer compId;
    /**
     * 工号
     */
    protected String jobNumber;

}
