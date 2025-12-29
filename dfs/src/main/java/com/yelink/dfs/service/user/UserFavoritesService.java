package com.yelink.dfs.service.user;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.user.UserFavoritesEntity;
import com.yelink.dfs.entity.user.dto.UserFavoritesDTO;
import com.yelink.dfs.entity.user.dto.UserFavoritesSelectDTO;
import com.yelink.dfs.entity.user.vo.UserFavoritesVO;

import java.util.List;

/**
 * @description: 用户收藏夹服务接口
 * @author: System
 * @time: 2025-08-13
 */
public interface UserFavoritesService extends IService<UserFavoritesEntity> {

    /**
     * 保存收藏夹
     *
     * @param dto      收藏夹信息
     * @param username 用户名
     * @return 是否成功
     */
    boolean saveFavorites(UserFavoritesDTO dto, String username);

    /**
     * 删除收藏夹
     *
     * @param id       收藏夹ID
     * @param username 用户名
     * @return 是否成功
     */
    boolean deleteFavorites(Integer id, String username);

    /**
     * 分页查询收藏夹列表
     *
     * @param selectDTO 查询条件
     * @return 分页结果
     */
    Page<UserFavoritesVO> getFavoritesList(UserFavoritesSelectDTO selectDTO);

    /**
     * 检查收藏夹名称是否唯一
     *
     * @param favoriteName 收藏夹名称
     * @param username     用户名
     * @param modularType  模块类型
     * @param excludeId    排除的ID（用于更新时检查）
     * @return 是否唯一
     */
    boolean checkFavoriteNameUnique(String favoriteName, String username, String modularType, Integer excludeId);

    /**
     * 为新用户添加全局收藏夹
     *
     * @param username 新用户名
     */
    void addGlobalFavoritesForNewUser(String username);

    /**
     * 获取所有全局收藏夹
     *
     * @return 全局收藏夹列表
     */
    List<UserFavoritesEntity> getGlobalFavorites();
}
