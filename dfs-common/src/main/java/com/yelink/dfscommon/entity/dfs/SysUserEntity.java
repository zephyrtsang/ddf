package com.yelink.dfscommon.entity.dfs;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @description:
 * @author: shuang
 * @time: 2020/4/15
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class SysUserEntity {
    /**
     * varchar(32) NOT NULL COMMENT '用户主键',
     */
    @Schema(description = "用户主键")
    private Integer id;
    /**
     * varchar(100) NOT NULL COMMENT '用户名',
     */
    @Schema(description = "用户名")
    private String username;

    /**
     * varchar(100) NOT NULL COMMENT '密码',
     */
    @Schema(description = "密码")
    private String password;

    /**
     * varchar(100) DEFAULT NULL COMMENT '用户头像地址',
     */
    @Schema(description = "用户头像地址")
    private String headerUrl;

    /**
     * int(11) DEFAULT NULL COMMENT '手机号',
     */
    @Schema(description = "手机号")
    private String mobile;

    /**
     * varchar(128) DEFAULT NULL COMMENT '邮箱',
     */
    @Schema(description = "邮箱")
    private String email;

    /**
     * varchar(32) NOT NULL COMMENT '用户昵称',
     */
    @Schema(description = "用户昵称")
    private String nickname;
    /**
     * 工号
     */
    @Schema(description = "工号")
    private String jobNumber;
    /**
     * 身份证号码
     */
    @Schema(description = "身份证号码")
    private String idCard;

    /**
     * 所属上级单位名称：单位、区域、网格、场所
     */
    @Schema(description = "所属上级单位名称：单位、区域、网格、场所")
    private String unitName;

    /**
     * 角色ID
     */
    @Schema(description = "角色ID")
    private String roleId;

    /**
     * 角色名称
     */
    @Schema(description = "角色名称")
    private String roleName;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 角色编号
     */
    @Schema(description = "角色编号")
    private String roleCode;
    /**
     * 角色等级，控制是否能够登录该软件
     */
    @Schema(description = "角色等级，控制是否能够登录该软件")
    private Integer roleLevel;

    // 用户管理整合员工管理后需要新增的字段
    /**
     * 年龄
     */
    @Schema(description = "年龄")
    private Integer age;
    /**
     * 性别 0-女 1-男
     */
    @Schema(description = "性别 0-女 1-男")
    private Integer sex;

    /**
     * 微信号
     */
    @Schema(description = "微信号")
    private String wechat;
    /**
     * 所属部门
     */
    @Schema(description = "所属部门")
    private String departmentId;

    /**
     * 入职日期
     */
    @Schema(description = "入职日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date entryDate;

    /**
     * 部门名称
     */
    @Schema(description = "部门名称")
    private String departmentName;

    /**
     * im用户名
     */
    @Schema(description = "im用户名")
    private String imUserName;

    /**
     * keycloak_id
     */
    @Schema(description = "keycloak_id")
    @LogTag(name = "keycloak_id")
    private String keycloakId;


}
