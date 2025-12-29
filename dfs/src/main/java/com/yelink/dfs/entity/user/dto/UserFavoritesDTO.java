package com.yelink.dfs.entity.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * @description: 用户收藏夹DTO
 * @author: System
 * @time: 2025-08-13
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserFavoritesDTO {

    /**
     * 主键ID
     */
    private Integer id;

    /**
     * 用户名
     */
    private String userName;

    /**
     * 收藏夹名称
     */
    @NotBlank(message = "收藏夹名称不能为空")
    private String favoriteName;

    /**
     * 模块类型
     */
    @NotBlank(message = "模块类型不能为空")
    private String modularType;

    /**
     * 搜索查询条件(JSON格式)
     */
    @NotBlank(message = "搜索条件不能为空")
    private String searchConditions;

    /**
     * 是否全局生效 false-否 true-是
     */
    @NotNull(message = "是否全局生效不能为空")
    private Boolean isGlobal;
}
