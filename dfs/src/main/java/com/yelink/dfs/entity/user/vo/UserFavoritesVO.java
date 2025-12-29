package com.yelink.dfs.entity.user.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @description: 用户收藏夹VO
 * @author: System
 * @time: 2025-08-13
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserFavoritesVO {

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
    private String favoriteName;

    /**
     * 模块类型
     */
    private String modularType;

    /**
     * 搜索查询条件(JSON格式)
     */
    private String searchConditions;

    /**
     * 是否全局生效 false-否 true-是
     */
    private Boolean isGlobal;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 创建人
     */
    private String createBy;
}
