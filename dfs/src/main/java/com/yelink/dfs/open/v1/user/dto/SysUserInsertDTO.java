package com.yelink.dfs.open.v1.user.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @Description: 查询用户（保安信通院）
 * @Author: SQ
 * @Date: 2022/1/26 17:16
 * @Version:1.0
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SysUserInsertDTO {

    /**
     * varchar(100) NOT NULL COMMENT '用户名',
     */
    @Schema(description = "用户名", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "用户名不能为空")
    private String username;

    /**
     * varchar(100) NOT NULL COMMENT '用户名',
     */
    @Schema(description = "操作用户")
    private String handelName;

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
     * varchar(32) NOT NULL COMMENT '用户中文名',
     */
    @Schema(description = "用户中文名", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "用户中文名不能为空")
    private String nickname;

    /**
     * 工号
     */
    @Schema(description = "工号")
    private String jobNumber;
    /**
     * 身份证号码
     */
    @TableField(value = "id_card")
    private String idCard;

    /**
     * 公司id
     */
    @Schema(description = "公司id")
    private Integer compId;

    @Schema(description = "更新人")
    private String updateBy;

    @Schema(description = "角色ID")
    private String roleId;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    @TableField(value = "create_by")
    @Schema(description = "创建人")
    private String createBy;

    @TableField(value = "create_time")
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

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
     * 所属部门Id
     */
    @Schema(description = "所属部门")
    private String departmentId;
    /**
     * 入职日期
     */
    @Schema(description = "入职日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date entryDate;
    /**
     * 职务
     */
    @Schema(description = "职务")
    private String post;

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

}
