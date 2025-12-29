package com.yelink.dfs.entity.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.oplog.formatter.DateFormatter;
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
// @LogTag(bean = "sysUserServiceImpl", method = "selectById", param = "id")
@TableName("sys_users")
public class SysUserEntity extends Model<SysUserEntity> {

    private static final long serialVersionUID = 1L;
    /**
     * varchar(32) NOT NULL COMMENT '用户主键',
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * varchar(100) NOT NULL COMMENT '用户名',
     */
    @Schema(description = "用户名")
    @TableField(value = "user_name")
    @OpLogField(name = "用户名", isKey = true)
    private String username;

    /**
     * varchar(100) NOT NULL COMMENT '密码',
     */
    @Schema(description = "密码")
    // @LogTag(name = "密码")
    @OpLogField(name = "密码")
    @TableField(value = "pass_word")
    private String password;

    /**
     * varchar(100) DEFAULT NULL COMMENT '用户头像地址',
     */
    @Schema(description = "用户头像地址")
    @TableField(value = "header_url")
    // @LogTag(name = "用户头像地址")
    @OpLogField(name = "用户头像地址")
    private String headerUrl;

    /**
     * int(11) DEFAULT NULL COMMENT '手机号',
     */
    @Schema(description = "手机号")
    // @LogTag(name = "手机号")
    @OpLogField(name = "手机号")
    @TableField(value = "mobile")
    private String mobile;

    /**
     * varchar(128) DEFAULT NULL COMMENT '邮箱',
     */
    @Schema(description = "邮箱")
    @TableField(value = "email")
    // @LogTag(name = "邮箱")
    @OpLogField(name = "邮箱")
    private String email;

    /**
     * varchar(32) NOT NULL COMMENT '用户昵称',
     */
    @Schema(description = "用户昵称")
    // @LogTag(name = "用户昵称")
    @OpLogField(name = "姓名", isKey = true)
    @TableField(value = "nick_name")
    private String nickname;
    /**
     * 工号
     */
    @Schema(description = "工号")
    // @LogTag(name = "工号")
    @OpLogField(name = "工号")
    @TableField(value = "job_number")
    private String jobNumber;
    /**
     * 身份证号码
     */
    @TableField(value = "id_card")
    @Schema(description = "身份证号码")
    // @LogTag(name = "身份证号码")
    @OpLogField(name = "身份证号码")
    private String idCard;
    /**
     * 公司id
     */
    @TableField(value = "comp_id")
    @Schema(description = "公司id")
    private Integer compId;
    /**
     * 用户绑定范围
     * 比如网格员该字段初始为 公司id.区域id  绑定网格后为  公司id.区域id.网格id
     */
    @TableField(value = "bind_range")
    @Schema(description = "用户绑定范围 比如网格员该字段初始为 公司id.区域id  绑定网格后为  公司id.区域id.网格id")
    private String bindRange;
    /**
     * 所属上级单位名称：单位、区域、网格、场所
     */
    @Schema(description = "所属上级单位名称：单位、区域、网格、场所")
    @TableField(value = "unit_name")
    private String unitName;
    /**
     * enum('enable','disable') NOT NULL DEFAULT 'disable' COMMENT '账号是否可用'
     */

    @Schema(description = "账号是否可用")
    @TableField(value = "enabled")
//    @EnumValue
    private String enabled;
    /**
     * enum('enable','disable') NOT NULL DEFAULT 'disable' COMMENT '账号是否过期'
     */
    @TableField(value = "account_non_expired")
    @Schema(description = "账号是否过期")
//    @EnumValue
    private String accountNonExpired;
    /**
     * enum('enable','disable') NOT NULL DEFAULT 'disable' COMMENT '密码是否过期'
     */
    @TableField(value = "credentials_non_expired")
    @Schema(description = "密码是否过期")
//    @EnumValue
    private String credentialsNonExpired;
    /**
     * enum('enable','disable') NOT NULL DEFAULT 'disable' COMMENT '账号是否锁定'
     */
    @TableField(value = "account_non_locked")
    @Schema(description = "账号是否锁定")
//    @EnumValue
    private String accountNonLocked;

    @TableField(value = "update_by")
    @Schema(description = "更新人")
    private String updateBy;


    @TableField(value = "create_by")
    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "角色ID")
    @TableField(exist = false)
    private String roleId;

    @Schema(description = "角色")
    // @LogTag(name = "角色")
    @OpLogField(name = "角色")
    @TableField(exist = false)
    private String roleName;

    /**
     * 1、导入数据临时存储用户角色id，以英文逗号隔开
     */
    @Schema(description = "角色id列表")
    @TableField(exist = false)
    private String roleIds;

    @TableField(value = "create_time")
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @TableField(value = "update_time")
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;


    @Schema(description = "角色编码")
    @TableField(exist = false)
    private String roleCode;

    /**
     * 角色等级，控制是否能够登录该软件
     */
    @Schema(description = "角色等级，控制是否能够登录该软件")
    @TableField(exist = false)
    private Integer roleLevel;
    /**
     * 角色是否被禁用
     */
    @Schema(description = "角色是否被禁用")
    @TableField(exist = false)
//    @EnumValue
    private String roleStatus;

    // 用户管理整合员工管理后需要新增的字段
    /**
     * 年龄
     */
    @TableField(value = "age")
    @Schema(description = "年龄")
    private Integer age;
    /**
     * 性别 1-女 2-男
     */
    @Schema(description = "性别 1-女 2-男")
    @TableField(value = "sex")
    private Integer sex;
    /**
     * 技能等级 1-初级，2-中级，3-高级
     */
    @TableField(value = "skill_level")
    @Schema(description = "技能等级 1-初级，2-中级，3-高级")
    private Integer skillLevel;

    @Schema(description = "技能等级名称")
    // @LogTag(name = "技能等级")
    @OpLogField(name = "技能等级")
    @TableField(exist = false)
    private String skillLevelName;
    /**
     * 微信号
     */
    @Schema(description = "微信号")
    // @LogTag(name = "微信")
    @OpLogField(name = "微信")
    @TableField(value = "wechat")
    private String wechat;

    /**
     * 所属部门
     */
    @Schema(description = "所属部门")
    @TableField(value = "department_id")
    private String departmentId;
    /**
     * 入职日期
     */
    @TableField(value = "entry_date")
    @Schema(description = "入职日期")
    // @LogTag(name = "入职日期")
    @OpLogField(name = "入职日期", formatter = DateFormatter.class)
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date entryDate;
    /**
     * 职务
     */
    @TableField(value = "post")
    @Schema(description = "职务")
    // @LogTag(name = "职务")
    @OpLogField(name = "职务")
    private String post;

    /**
     * 部门编码
     */
    @Schema(description = "部门编码")
    // @LogTag(name = "部门编码")
    @OpLogField(name = "部门编码")
    @TableField(exist = false)
    private String departmentCode;

    /**
     * 部门名称
     */
    @Schema(description = "部门名称")
    // @LogTag(name = "部门名称")
    @OpLogField(name = "部门名称")
    @TableField(value = "department_name")
    private String departmentName;

    /**
     * im用户名
     */
    @TableField(value = "im_user_name")
    @Schema(description = "im用户名")
    private String imUserName;

    /**
     * keycloak_id
     */
    @TableField(value = "keycloak_id")
    @Schema(description = "keycloak_id")
    // @LogTag(name = "keycloak_id")
    @OpLogField(name = "keycloak_id")
    private String keycloakId;

    /**
     * 厂区Id
     */
    @Schema(description = "厂区Id")
    // @LogTag(name = "厂区Id")
    @OpLogField(name = "厂区Id")
    @TableField(exist = false)
    private Integer aid;

    /**
     * 厂区code
     */
    @Schema(description = "厂区code")
    // @LogTag(name = "厂区code")
    @OpLogField(name = "厂区code")
    @TableField(exist = false)
    private String acode;

    /**
     * 厂区名称
     */
    @Schema(description = "厂区名称")
    // @LogTag(name = "厂区名称")
    @OpLogField(name = "厂区名称")
    @TableField(exist = false)
    private String aname;

    /**
     * 是否精制创建的用户
     */
    @TableField(value = "creat_by_jz")
    @Schema(description = "是否精制创建的用户")
    private Boolean creatByJz;
    /**
     * 岗位
     */
    @Schema(description = "岗位")
    @TableField(exist = false)
    private String postIds;

    /**
     * 岗位名称
     */
    @Schema(description = "岗位名称")
    @TableField(exist = false)
    private String postNames;

    /**
     * for 禁用/启用日志
     */
    @TableField(exist = false)
    private String disEnableLog;

    /**
     * 用户签名地址
     */
    @Schema(description = "用户签名地址")
    @TableField(exist = false)
    private String signatureUrl;

    /**
     * 是否软删除
     */
    @Schema(description = "是否软删除")
    @TableField(value = "is_delete")
    private Boolean isDelete;

}
