package com.yelink.dfs.open.v1.sys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 前端路由表
 * @author:
 * @time:
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class SysRouteUpdateDTO {

    private static final long serialVersionUID = 1L;

    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "更新id不能为空")
    private Integer id;


    /**
     * 路由
     */
    @Schema(description = "路由", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "路由不能为空")
    private String path;

    /**
     * 父路由
     */
    @Schema(description = "父路由")
    private String parentPath;

    /**
     * 菜单名称
     */
    @Schema(description = "菜单名称")
    private String name;

    /**
     * 是否为后台管理 （1-是 0-否）
     */
    @Schema(description = "是否为后台管理 （1-是 0-否）")
    private Integer isBackStage;

    /**
     * 标题
     */
    @Schema(description = "标题",requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "标题不能为空")
    private String title;

    /**
     * 图标
     */
    @Schema(description = "图标")
    private String icon;

    /**
     * 模块名称
     */
    @Schema(description = "模块名称")
    private String moduleName;


    /**
     * 菜单排序
     */
    @Schema(description = "菜单排序(一级菜单和其他菜单分开独立排序)")
    private Integer sort;

    /**
     * 菜单二次排序
     */
    @Schema(description = "菜单二次排序（用于在某个菜单中间插入 默认为0）")
    private Integer secSort;

    /**
     * 菜单类型
     */
    @Schema(description = "菜单类型 （0代表一级菜单，其他菜单可以为null）")
    private Integer type;

    // 前端路由拓展字段
    @Schema(description = "前端路由拓展字段（默认为null）")
    private Boolean isMenu;
    @Schema(description = "前端路由拓展字段（默认为null）")

    private Boolean affix;
    @Schema(description = "前端路由拓展字段（默认为null）")

    private Boolean keepAlive;


}
