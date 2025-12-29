package com.yelink.dfs.service.impl.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.user.RoleEnum;
import com.yelink.dfs.entity.user.SysRoleEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.entity.user.UserFavoritesEntity;
import com.yelink.dfs.entity.user.dto.UserFavoritesDTO;
import com.yelink.dfs.entity.user.dto.UserFavoritesSelectDTO;
import com.yelink.dfs.entity.user.vo.UserFavoritesVO;
import com.yelink.dfs.mapper.user.UserFavoritesMapper;
import com.yelink.dfs.service.user.SysRoleService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.service.user.UserFavoritesService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @description: 用户收藏夹服务实现类
 * @author: System
 * @time: 2025-08-13
 */
@Slf4j
@Service
public class UserFavoritesServiceImpl extends ServiceImpl<UserFavoritesMapper, UserFavoritesEntity> implements UserFavoritesService {

    @Resource
    private SysUserService sysUserService;
    @Resource
    private SysRoleService roleService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveFavorites(UserFavoritesDTO dto, String username) {
        try {
            // 检查收藏夹名称是否唯一
            if (!checkFavoriteNameUnique(dto.getFavoriteName(), username, dto.getModularType(), null)) {
                throw new RuntimeException("收藏夹名称已存在");
            }
            UserFavoritesEntity entity = JacksonUtil.convertObject(dto, UserFavoritesEntity.class);
            entity.setUserName(username);
            entity.setCreateTime(new Date());
            entity.setUpdateTime(new Date());
            entity.setCreateBy(username);
            entity.setUpdateBy(username);

            boolean result = this.save(entity);

            // 如果是全局收藏夹，需要为所有现有用户添加该收藏夹(只有管理员角色才能使用全局生效的功能)
            if (result && dto.getIsGlobal() != null && dto.getIsGlobal()) {
                List<SysRoleEntity> roleEntities = roleService.selectByUsername(username);
                List<String> roleNames = roleEntities.stream().map(SysRoleEntity::getName).toList();
                if (!roleNames.contains(RoleEnum.ADMIN.getName())) {
                    throw new ResponseException(RespCodeEnum.NEED_ADMIN_PERMISSION);
                }
                addGlobalFavoriteToAllUsers(entity);
            }

            return result;
        } catch (Exception e) {
            log.error("保存收藏夹失败", e);
            throw new RuntimeException("保存收藏夹失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteFavorites(Integer id, String username) {
        try {
            LambdaQueryWrapper<UserFavoritesEntity> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(UserFavoritesEntity::getId, id)
                    .eq(UserFavoritesEntity::getUserName, username);

            return this.remove(queryWrapper);
        } catch (Exception e) {
            log.error("删除收藏夹失败", e);
            throw new RuntimeException("删除收藏夹失败: " + e.getMessage());
        }
    }

    @Override
    public Page<UserFavoritesVO> getFavoritesList(UserFavoritesSelectDTO selectDTO) {
        try {
            Page<UserFavoritesEntity> page = new Page<>(selectDTO.getCurrent(), selectDTO.getSize());
            LambdaQueryWrapper<UserFavoritesEntity> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(StringUtils.isNotBlank(selectDTO.getUserName()), UserFavoritesEntity::getUserName, selectDTO.getUserName())
                    .like(StringUtils.isNotBlank(selectDTO.getFavoriteName()), UserFavoritesEntity::getFavoriteName, selectDTO.getFavoriteName())
                    .eq(StringUtils.isNotBlank(selectDTO.getModularType()), UserFavoritesEntity::getModularType, selectDTO.getModularType())
                    .eq(selectDTO.getIsGlobal() != null, UserFavoritesEntity::getIsGlobal, selectDTO.getIsGlobal())
                    .orderByDesc(UserFavoritesEntity::getCreateTime);
            Page<UserFavoritesEntity> entityPage = this.page(page, queryWrapper);

            // 转换为VO
            List<UserFavoritesVO> voList = entityPage.getRecords().stream()
                    .map(entity -> JacksonUtil.convertObject(entity, UserFavoritesVO.class))
                    .collect(Collectors.toList());

            Page<UserFavoritesVO> voPage = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
            voPage.setRecords(voList);

            return voPage;
        } catch (Exception e) {
            log.error("查询收藏夹列表失败", e);
            throw new RuntimeException("查询收藏夹列表失败: " + e.getMessage());
        }
    }

    @Override
    public boolean checkFavoriteNameUnique(String favoriteName, String username, String modularType, Integer excludeId) {
        try {
            LambdaQueryWrapper<UserFavoritesEntity> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(UserFavoritesEntity::getFavoriteName, favoriteName)
                    .eq(UserFavoritesEntity::getUserName, username)
                    .eq(UserFavoritesEntity::getModularType, modularType);

            if (excludeId != null) {
                queryWrapper.ne(UserFavoritesEntity::getId, excludeId);
            }

            return this.count(queryWrapper) == 0;
        } catch (Exception e) {
            log.error("检查收藏夹名称唯一性失败", e);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addGlobalFavoritesForNewUser(String username) {
        try {
            List<UserFavoritesEntity> globalFavorites = getGlobalFavorites();

            if (!globalFavorites.isEmpty()) {
                Date now = new Date();
                List<UserFavoritesEntity> newFavorites = globalFavorites.stream()
                        .map(globalFavorite -> UserFavoritesEntity.builder()
                                .userName(username)
                                .favoriteName(globalFavorite.getFavoriteName())
                                .modularType(globalFavorite.getModularType())
                                .searchConditions(globalFavorite.getSearchConditions())
                                .isGlobal(true)
                                .createTime(now)
                                .updateTime(now)
                                .createBy(username)
                                .updateBy(username)
                                .build())
                        .collect(Collectors.toList());

                // 批量保存
                this.saveBatch(newFavorites);
            }
        } catch (Exception e) {
            log.error("为新用户添加全局收藏夹失败", e);
        }
    }

    @Override
    public List<UserFavoritesEntity> getGlobalFavorites() {
        try {
            LambdaQueryWrapper<UserFavoritesEntity> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper
                    .eq(UserFavoritesEntity::getIsGlobal, true)
                    .groupBy(UserFavoritesEntity::getFavoriteName, UserFavoritesEntity::getModularType)
                    .orderByDesc(UserFavoritesEntity::getCreateTime);

            return this.list(queryWrapper);
        } catch (Exception e) {
            log.error("查询全局收藏夹失败", e);
            return new ArrayList<>();
        }
    }


    /**
     * 为所有现有用户添加全局收藏夹
     */
    private void addGlobalFavoriteToAllUsers(UserFavoritesEntity globalFavorite) {
        try {
            // 查询所有启用的用户
            List<String> usernames = sysUserService.lambdaQuery()
//                    .eq(SysUserEntity::getEnabled, EnabledEnum.ENABLE.getCode())
//                    .eq(SysUserEntity::getIsDelete, false)
                    .list().stream()
                    .map(SysUserEntity::getUsername)
                    .collect(Collectors.toList());

            // 批量查询已存在的收藏夹
            List<UserFavoritesEntity> existingFavorites = this.lambdaQuery()
                    .in(UserFavoritesEntity::getUserName, usernames)
                    .eq(UserFavoritesEntity::getFavoriteName, globalFavorite.getFavoriteName())
                    .eq(UserFavoritesEntity::getModularType, globalFavorite.getModularType())
                    .list();
            Set<String> existingUsernames = existingFavorites.stream()
                    .map(UserFavoritesEntity::getUserName)
                    .collect(Collectors.toSet());

            // 构建需要新增的收藏夹列表
            Date now = new Date();
            List<UserFavoritesEntity> newFavorites = usernames.stream()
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
                this.saveBatch(newFavorites);
            }

            log.info("为所有用户添加全局收藏夹完成: {}", globalFavorite.getFavoriteName());
        } catch (Exception e) {
            log.error("为所有用户添加全局收藏夹失败", e);
        }
    }

}
