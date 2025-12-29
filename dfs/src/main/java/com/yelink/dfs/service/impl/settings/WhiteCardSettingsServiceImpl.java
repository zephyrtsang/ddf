package com.yelink.dfs.service.impl.settings;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.settings.WhiteCardSettingsEntity;
import com.yelink.dfs.mapper.settings.WhiteCardSettingsMapper;
import com.yelink.dfs.service.common.UploadService;
import com.yelink.dfs.service.settings.WhiteCardSettingsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
 * @Description:白牌设置service实现类
 * @Author: SQ
 * @Date: 2022/3/17 18:21
 * @Version:1.0
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class WhiteCardSettingsServiceImpl extends ServiceImpl<WhiteCardSettingsMapper, WhiteCardSettingsEntity> implements WhiteCardSettingsService {

    private final UploadService uploadService;

    private final String GLOBAL_EFFECTIVE = "globalEffective";

    @Override
    public WhiteCardSettingsEntity get(String username) {
        // 获取个人配置
        LambdaQueryWrapper<WhiteCardSettingsEntity> individualQW = new LambdaQueryWrapper<>();
        individualQW.eq(WhiteCardSettingsEntity::getUpdateUser, username)
                .orderByDesc(WhiteCardSettingsEntity::getId)
                .last("limit 1");
        WhiteCardSettingsEntity individualEntity = this.getOne(individualQW);
        if (individualEntity != null) {
            // 白牌设置个人生效
            if (individualEntity.getEffectiveConfig().equals(1)) {
                return individualEntity;
            }
        }

        WhiteCardSettingsEntity whiteCardSettingsEntity = null;
        // 获取全局生效配置
        LambdaQueryWrapper<WhiteCardSettingsEntity> globalQW = new LambdaQueryWrapper<>();
        globalQW.eq(WhiteCardSettingsEntity::getUpdateUser, GLOBAL_EFFECTIVE).last("limit 1");
        WhiteCardSettingsEntity globalEntity = getOne(globalQW);
        if (globalEntity != null) {
            // 白牌设置全局生效
            whiteCardSettingsEntity = globalEntity;
        }
        //如果开启白牌设置，返回给前端白牌数据，否则返回空
        if (whiteCardSettingsEntity != null) {
            if (whiteCardSettingsEntity.getConfigure() != null && whiteCardSettingsEntity.getConfigure()) {
                return whiteCardSettingsEntity;
            }
        }
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateWhiteCard(WhiteCardSettingsEntity entity, String username) {

        if (entity.getEffectiveConfig().equals(0)) {
            // 更新全局配置
            LambdaQueryWrapper<WhiteCardSettingsEntity> globalQW = new LambdaQueryWrapper<>();
            globalQW.eq(WhiteCardSettingsEntity::getUpdateUser, GLOBAL_EFFECTIVE).orderByDesc(WhiteCardSettingsEntity::getId).last("limit 1");
            WhiteCardSettingsEntity oldEntity = this.getOne(globalQW);
            saveOrUpdateEntity(entity, oldEntity, GLOBAL_EFFECTIVE);
            // 更新个人配置
            LambdaQueryWrapper<WhiteCardSettingsEntity> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(WhiteCardSettingsEntity::getUpdateUser, username).orderByDesc(WhiteCardSettingsEntity::getId).last("limit 1");
            WhiteCardSettingsEntity individualEntity = this.getOne(queryWrapper);
            if (individualEntity != null) {
                individualEntity.setEffectiveConfig(0);
                this.updateById(individualEntity);
            }
        } else {
            LambdaQueryWrapper<WhiteCardSettingsEntity> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(WhiteCardSettingsEntity::getUpdateUser, username).orderByDesc(WhiteCardSettingsEntity::getId).last("limit 1");
            WhiteCardSettingsEntity oldEntity = this.getOne(queryWrapper);
            saveOrUpdateEntity(entity, oldEntity, username);
        }
    }

    private void saveOrUpdateEntity(WhiteCardSettingsEntity entity, WhiteCardSettingsEntity oldEntity, String username) {
        if (oldEntity != null) {
            entity.setId(oldEntity.getId());
            uploadService.markUnusedFile(oldEntity.getBackstageLogoUrl());
            uploadService.markUnusedFile(oldEntity.getScreenLogoUrl());
        } else {
            entity.setId(null);
            entity.setCreateUser(username);
            entity.setCreateTime(new Date());
        }
        entity.setUpdateTime(new Date());
        entity.setUpdateUser(username);
        this.saveOrUpdate(entity);
        uploadService.markUploadFile(entity.getBackstageLogoUrl(), WhiteCardSettingsEntity.class);
        uploadService.markUploadFile(entity.getScreenLogoUrl(), WhiteCardSettingsEntity.class);
    }
}
