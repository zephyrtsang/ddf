package com.yelink.dfs.service.approve.config;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.approve.config.ApproveDockingConfigEntity;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-11-16 15:49
 */
public interface ApproveDockingConfigService extends IService<ApproveDockingConfigEntity> {

    /**
     * 查询审批对接配置
     *
     * @param dockingCode
     * @return
     */
    ApproveDockingConfigEntity getDockingConfig(String dockingCode);

    /**
     * 保存或更新审批对接配置
     *
     * @param entity
     */
    void updateDockingConfig(ApproveDockingConfigEntity entity);

}
