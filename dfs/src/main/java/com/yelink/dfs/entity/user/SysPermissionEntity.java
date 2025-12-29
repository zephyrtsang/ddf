package com.yelink.dfs.entity.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;
import java.util.Optional;


/**
 * @Description:
 * @Author: zhengfu
 * @Date: 2020/11/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@TableName("sys_permissions")
public class SysPermissionEntity extends Model<SysPermissionEntity> {

    /**
     * 权限id
     */
    @Schema(description = "权限id")
    @TableId(value = "id", type = IdType.AUTO)
    private String id;
    /**
     * 权限代码
     */
    @Schema(description = "权限代码")
    @TableField(value = "name")
    private String name;
    /**
     * 权限对应的路径
     */
    @Schema(description = "权限对应的路径")
    @TableField(value = "path")
    private String path;
    /**
     * 描述
     */
    @Schema(description = "描述")
    @TableField(value = "description")
    private String description;
    /**
     * 是否禁用  EnabledEnum 'enable','disable' DEFAULT 'enable'
     */
    @Schema(description = "是否禁用  EnabledEnum 'enable','disable' DEFAULT 'enable'")
    @TableField(value = "status")
    private String status;
    /**
     * 请求方式 'GET','POST','PUT','DELETE' DEFAULT 'GET'
     */
    @Schema(description = "请求方式 'GET','POST','PUT','DELETE' DEFAULT 'GET'")
    @TableField(value = "method")
    private String method;
    /**
     * 父id
     */
    @Schema(description = "父id")
    @TableField(value = "parent_id")
    private String parentId;
    /**
     * 类型：0-目录（一级权限）   1-二级权限   2-按钮 3-三级权限 DEFAULT NULL
     */
    @Schema(description = "类型：0-目录（一级权限）   1-二级权限   2-按钮 3-三级权限 DEFAULT NULL")
    @TableField(value = "type")
    private Integer type;

    /**
     * 是否为后台管理（1-是 0-否） DEFAULT NULL
     */
    @Schema(description = "是否为后台管理（1-是 0-否） DEFAULT NULL")
    @TableField(value = "is_back_stage")
    private Integer isBackStage;

    /**
     * 是否为web端权限（1-Web权限 0-Pad权限）DEFAULT NULL
     */
    @Schema(description = "是否为web端权限（1-Web权限 0-Pad权限）DEFAULT NULL")
    @TableField(value = "is_web")
    private Integer isWeb;

    /**
     * 是否为启用菜单 0-否 1-是 DEFAULT 1
     */
    @Schema(description = "是否为启用菜单 0-否 1-是 DEFAULT 1")
    @TableField(value = "is_enable")
    private Integer isEnable;

    /**
     * 按扭的父级路径
     */
    @Schema(description = "按扭的父级路径")
    @TableField(value = "parent_path")
    private String parentPath;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 服务名称
     */
    @Schema(description = "服务名称")
    @TableField(value = "service_name")
    private String serviceName;

    /**
     * 排序
     */
    @Schema(description = "排序")
    @TableField(value = "sort")
    private Integer sort;

    /**
     * 是否为系统字段
     */
    @Schema(description = "是否为系统字段")
    @TableField(value = "is_sys_data")
    private Boolean isSysData;

    /**
     * 按钮列表
     */
    @Schema(description = "按钮列表")
    @TableField(exist = false)
    private List<SysPermissionEntity> operateButtonList;

    /**
     * 更新id
     */
    @TableField(exist = false)
    private String newId;

    public String getNewId() {
        return Optional.ofNullable(newId).orElse(id);
    }
}
