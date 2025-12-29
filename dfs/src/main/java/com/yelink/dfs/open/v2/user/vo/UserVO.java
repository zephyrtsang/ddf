package com.yelink.dfs.open.v2.user.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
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
public class UserVO {

    /**
     * varchar(32) NOT NULL COMMENT '用户主键',
     */
    @Schema(description = "id")
    private Integer id;
    /**
     * varchar(100) NOT NULL COMMENT '用户名',
     */
    @Schema(description = "用户名")
    private String username;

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

    @Schema(description = "更新人")
    private String updateBy;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "角色ID")
    private String roleId;

    @Schema(description = "角色编码")
    private String roleCode;

    @Schema(description = "角色")
    private String roleName;

    /**
     * 1、导入数据临时存储用户角色id，以英文逗号隔开
     */
    @Schema(description = "角色id列表")
    private String roleIds;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
    /**
     * 年龄
     */
    @Schema(description = "年龄")
    private Integer age;
    /**
     * 性别 1-女 2-男
     */
    @Schema(description = "性别 1-女 2-男")
    private Integer sex;
    /**
     * 技能等级 1-初级，2-中级，3-高级
     */
    @Schema(description = "技能等级 1-初级，2-中级，3-高级")
    private Integer skillLevel;

    @Schema(description = "技能等级名称")
    private String skillLevelName;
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
     * 职务
     */
    @Schema(description = "职务")
    private String post;

    /**
     * 部门编码
     */
    @Schema(description = "部门编码")
    private String departmentCode;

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
    private String keycloakId;
    /**
     * 岗位
     */
    @Schema(description = "岗位")
    private String postIds;

    /**
     * 岗位名称
     */
    @Schema(description = "岗位名称")
    private String postNames;

    /**
     * 用户签名地址
     */
    @Schema(description = "用户签名地址")
    private String signatureUrl;

}
