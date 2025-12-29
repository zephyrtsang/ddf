package com.yelink.dfs.open.v1.permission.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @description: 权限新增实体类DTO
 * @author: Chensn
 * @time: 2021/12/21
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SysPermissionInsertDTO {

    /**
     * 权限id
     */
    @Schema(description = "权限id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "权限id不能为空")
    private String id;

    /**
     * 权限名称
     */
    @Schema(description = "权限名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "权限名称不能为空")
    private String name;

    /**
     * 权限对应的路径
     */
    @Schema(description = "权限对应的路径")
    private String path;

    /**
     * 描述
     */
    @Schema(description = "描述")
    private String description;

    /**
     * 是否禁用  EnabledEnum 'enable','disable' DEFAULT 'enable'
     */
    @Schema(description = "是否禁用  EnabledEnum 'enable','disable' DEFAULT 'enable'")
    private String status = "enable";
    /**
     * 请求方式 'GET','POST','PUT','DELETE' DEFAULT 'GET'
     */
    @Schema(description = "请求方式 'GET','POST','PUT','DELETE' DEFAULT 'GET'")
    private String method = "GET";
    /**
     * 父id
     */
    @Schema(description = "父id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "父id不能为空")
    private String parentId;
    /**
     * 类型：0-目录（一级权限）   1-二级权限   2-按钮 3-三级权限 DEFAULT NULL
     */
    @Schema(description = "类型：0-目录（一级权限）   1-二级权限   2-按钮 3-三级权限 DEFAULT NULL")
    private Integer type;

    /**
     * 是否为后台管理（1-是 0-否） DEFAULT NULL
     */
    @Schema(description = "是否为后台管理（1-是 0-否） DEFAULT NULL")
    private Integer isBackStage;

    /**
     * 是否为web端权限（1-Web权限 0-Pad权限）DEFAULT NULL
     */
    @Schema(description = "是否为web端权限（1-Web权限 0-Pad权限）DEFAULT NULL")
    private Integer isWeb;

    /**
     * 是否为启用菜单 0-否 1-是 DEFAULT 1
     */
    @Schema(description = "是否为启用菜单 0-否 1-是 DEFAULT 1")
    private Integer isEnable;

    /**
     * 按扭的父级路径
     */
    @Schema(description = "按扭的父级路径")
    private String parentPath;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private Date createTime = new Date();

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    private Date updateTime = new Date();

    /**
     * 服务名称
     */
    @Schema(description = "服务名称")
    private String serviceName;

    /**
     * 是否为系统字段
     */
    @Schema(description = "是否为系统字段")
    private Boolean isSysData = false;
}
