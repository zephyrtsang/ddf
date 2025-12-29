package com.yelink.dfs.entity.user.dto;

import com.yelink.dfscommon.common.sort.BasePageDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 用户收藏夹查询DTO
 * @author: System
 * @time: 2025-08-13
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserFavoritesSelectDTO extends BasePageDTO {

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
     * 是否全局生效 false-否 true-是
     */
    private Boolean isGlobal;
}
