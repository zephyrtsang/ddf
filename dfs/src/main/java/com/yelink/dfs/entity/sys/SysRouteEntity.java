package com.yelink.dfs.entity.sys;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yelink.dfs.entity.sys.dto.SysRouteMetaDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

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
@TableName("sys_route")
public class SysRouteEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;


    /**
     * 路由
     */
    @TableField(value = "path")
    private String path;

    /**
     * 父路由
     */
    @TableField(value = "parent_path")
    private String parentPath;

    /**
     * 菜单名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 是否为后台管理 （1-是 0-否）
     */
    @TableField(value = "is_back_stage")
    private Integer isBackStage;

    /**
     * 标题
     */
    @TableField(value = "title")
    private String title;

    /**
     * 图标
     */
    @TableField(value = "icon")
    private String icon;

    /**
     * 模块名称
     */
    @TableField(value = "module_name")
    private String moduleName;


    /**
     * 菜单顺序
     */
    @TableField(value = "sort")
    private Integer sort;

    /**
     * 菜单二次排序
     */
    @TableField(value = "sec_sort")
    private Integer secSort;

    /**
     * 菜单类型  0一级，1-二级，3-三级
     */
    @TableField(value = "type")
    private Integer type;

    // 前端路由拓展字段
    @TableField(value = "is_menu")
    private Boolean isMenu;

    @TableField(value = "affix")
    private Boolean affix;
    @TableField(value = "keep_alive")
    private Boolean keepAlive;



    /**
     * meta
     */
    @TableField(exist = false)
    private SysRouteMetaDTO meta;

    /**
     * 子菜单
     */
    @TableField(exist = false)
    private List<SysRouteEntity> children;

    /**
     * 服务名称
     */
    @Schema(description = "服务名称")
    @TableField(value = "service_name")
    private String serviceName;

    /**
     * 是否为系统数据
     */
    @Schema(description = "是否为系统数据")
    @TableField(exist = false)
    private Boolean isSysData;

}
