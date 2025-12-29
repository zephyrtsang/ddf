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
 * @description: 小程序权限新增实体类DTO
 * @author: Chensn
 * @time: 2021/12/21
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SysAppPermissionInsertDTO {

    /**
     * 权限id
     */
    @Schema(description = "小程序权限applicationId（由前端定义）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "小程序权限Id不能为空")
    private String id;

    /**
     * 权限名称
     */
    @Schema(description = "权限名称（小程序名称）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "权限名称不能为空")
    private String name;

    /**
     * 权限对应的路径
     */
    @Schema(description = "权限对应的路径（前端路由）")
    @NotBlank(message = "path不能为空")
    private String path;

    /**
     * 工位机标识
     * （如果小程序为工位机 固定值为：locationMachine）
     */
    @Schema(description = "工位机标识（如果小程序为工位机 固定值为：locationMachine）")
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
    @Schema(description = "类型：0-小程序权限（一级权限）2-小程序按钮权限 ")
    private Integer type;

    /**
     * 是否为后台管理（1-是 0-否） DEFAULT 1
     */
    @Schema(description = "是否为后台管理（1-是 0-否） DEFAULT 1")
    private Integer isBackStage = 1;

    /**
     * 是否为web端权限（1-Web权限 0-Pad权限）DEFAULT 0
     */
    @Schema(description = "是否为web端权限（1-Web权限 0-Pad权限）DEFAULT 0")
    private Integer isWeb = 0;

    /**
     * 是否为启用菜单 0-否 1-是 DEFAULT 1
     */
    @Schema(description = "是否为启用菜单 0-否 1-是 DEFAULT 1")
    private Integer isEnable = 1;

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
     * 是否为系统字段
     */
    @Schema(description = "是否为系统字段")
    private Boolean isSysData = false;
}
