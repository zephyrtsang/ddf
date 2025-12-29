package com.yelink.dfs.service.settings;


import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.settings.WhiteCardSettingsEntity;

/**
 * 白牌设置Service
 * @author SQ
 */
public interface WhiteCardSettingsService  extends IService<WhiteCardSettingsEntity> {
    /**
     * 查询默认的白牌设置
     * @return
     */
    WhiteCardSettingsEntity get(String username);

    /**
     * 新增修改白牌
     * @param entity
     */
    void saveOrUpdateWhiteCard(WhiteCardSettingsEntity entity, String username);
}
