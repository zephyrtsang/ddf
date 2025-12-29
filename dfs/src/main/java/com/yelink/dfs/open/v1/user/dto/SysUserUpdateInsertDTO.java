package com.yelink.dfs.open.v1.user.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/7/9
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class SysUserUpdateInsertDTO {

    /**
     * varchar(100) NOT NULL COMMENT '用户名',
     */
    @NotBlank
    @Schema(description = "用户名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    /**
     * varchar(100) NOT NULL COMMENT '密码',
     */
    @Schema(description = "密码,新增时选填，不填默认为手机号后6位。更新时该字段无效，如需更新密码请调用其他接口")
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
    @NotBlank
    @Schema(description = "用户昵称", requiredMode = Schema.RequiredMode.REQUIRED)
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
     * enum('enable','disable') NOT NULL DEFAULT 'disable' COMMENT '账号是否可用'
     */
    @Schema(description = "账号是否可用,enable-可用 disable-不可用，默认可用")
    private String enabled;

    @Schema(description = "更新人")
    private String updateBy;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    // 用户管理整合员工管理后需要新增的字段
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

    /**
     * 微信号
     */
    @Schema(description = "微信号")
    private String wechat;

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
     * 部门名称
     */
    @Schema(description = "部门名称，按层级排列，逗号分割，如:技术部/一组")
    private String departmentName;

    /**
     * 部门编码
     */
    @Schema(description = "部门编码，按层级排列，逗号分割，如:tec/groupOne")
    private String departmentCode;

    /**
     * 角色名称
     */
    @Schema(description = "角色名称，多个角色用逗号分割")
    private String roleName;

    /**
     * 角色编码
     */
    @Schema(description = "角色编码，多个角色用逗号分割")
    private String roleCode;

    /**
     * 用户签名地址
     */
    @Schema(description = "用户签名地址")
    private String signatureUrl;

    @Schema(description = "操作用户")
    private String handelName;

}
