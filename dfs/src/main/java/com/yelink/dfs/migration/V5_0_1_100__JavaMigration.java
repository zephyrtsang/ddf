package com.yelink.dfs.migration;

import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.entity.user.UserFavoritesEntity;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.service.user.UserFavoritesService;
import com.yelink.dfs.utils.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * 数据迁移：为所有现有用户添加全局收藏夹
 *
 * @author System
 */
@Slf4j
public class V5_0_1_100__JavaMigration extends BaseJavaMigration {

    @Override
    public void migrate(Context context) {
//        try {
//            log.info("开始为所有现有用户添加全局收藏夹");
//            addGlobalFavoritesToAllUsers();
//            log.info("全局收藏夹迁移完成");
//        } catch (Exception e) {
//            log.error("全局收藏夹迁移失败", e);
//            throw new RuntimeException("全局收藏夹迁移失败", e);
//        }
    }

    /**
     * 为所有现有用户添加全局收藏夹
     */
    public void addGlobalFavoritesToAllUsers() {
        try {
            UserFavoritesService userFavoritesService = SpringUtil.getBean(UserFavoritesService.class);
            SysUserService sysUserService = SpringUtil.getBean(SysUserService.class);

            // 查询所有全局收藏夹
            List<UserFavoritesEntity> globalFavorites = userFavoritesService.getGlobalFavorites();
            if (globalFavorites.isEmpty()) {
                log.info("没有全局收藏夹需要迁移");
                return;
            }

            // 查询所有启用的用户
            List<String> allUsernames = sysUserService.lambdaQuery()
                    .eq(SysUserEntity::getEnabled, 1)
                    .eq(SysUserEntity::getIsDelete, false)
                    .list()
                    .stream()
                    .map(SysUserEntity::getUsername)
                    .collect(Collectors.toList());

            if (allUsernames.isEmpty()) {
                log.info("没有用户需要添加全局收藏夹");
                return;
            }

            log.info("开始为 {} 个用户添加 {} 个全局收藏夹", allUsernames.size(), globalFavorites.size());

            int totalMigrated = 0;
            for (UserFavoritesEntity globalFavorite : globalFavorites) {
                int migrated = addGlobalFavoriteToAllUsers(userFavoritesService, globalFavorite, allUsernames);
                totalMigrated += migrated;
                log.info("全局收藏夹 '{}' 已为 {} 个用户添加", globalFavorite.getFavoriteName(), migrated);
            }

            log.info("全局收藏夹迁移完成，总共为用户添加了 {} 个收藏夹", totalMigrated);
        } catch (Exception e) {
            log.error("为所有用户添加全局收藏夹失败", e);
            throw e;
        }
    }

    /**
     * 为所有用户添加指定的全局收藏夹
     */
    private int addGlobalFavoriteToAllUsers(UserFavoritesService userFavoritesService,
                                           UserFavoritesEntity globalFavorite,
                                           List<String> allUsernames) {
        try {
            // 批量查询已存在的收藏夹，避免N+1查询问题
            List<UserFavoritesEntity> existingFavorites = userFavoritesService.lambdaQuery()
                    .in(UserFavoritesEntity::getUserName, allUsernames)
                    .eq(UserFavoritesEntity::getFavoriteName, globalFavorite.getFavoriteName())
                    .eq(UserFavoritesEntity::getModularType, globalFavorite.getModularType())
                    .list();

            // 将已存在的用户名转换为Set，便于快速查找
            Set<String> existingUsernames = existingFavorites.stream()
                    .map(UserFavoritesEntity::getUserName)
                    .collect(Collectors.toSet());

            // 构建需要新增的收藏夹列表
            Date now = new Date();
            List<UserFavoritesEntity> newFavorites = allUsernames.stream()
                    .filter(username -> !existingUsernames.contains(username))
                    .map(username -> UserFavoritesEntity.builder()
                            .userName(username)
                            .favoriteName(globalFavorite.getFavoriteName())
                            .modularType(globalFavorite.getModularType())
                            .searchConditions(globalFavorite.getSearchConditions())
                            .isGlobal(false) // 用户的副本不是全局的
                            .createTime(now)
                            .updateTime(now)
                            .createBy(globalFavorite.getCreateBy())
                            .updateBy(globalFavorite.getUpdateBy())
                            .build())
                    .collect(Collectors.toList());

            // 批量保存
            if (!newFavorites.isEmpty()) {
                userFavoritesService.saveBatch(newFavorites);
            }

            return newFavorites.size();
        } catch (Exception e) {
            log.error("为所有用户添加全局收藏夹 '{}' 失败", globalFavorite.getFavoriteName(), e);
            throw e;
        }
    }

}

