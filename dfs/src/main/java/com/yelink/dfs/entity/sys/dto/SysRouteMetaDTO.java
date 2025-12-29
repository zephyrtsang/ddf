package com.yelink.dfs.entity.sys.dto;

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
public class SysRouteMetaDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 图标
     */
    private String icon;


    /**
     * 标题
     */
    private String title;


    /**
     * 模块
     */
    private String moduleName;

    private Boolean isMenu;
    private Boolean affix;
    private Boolean keepAlive;




}
