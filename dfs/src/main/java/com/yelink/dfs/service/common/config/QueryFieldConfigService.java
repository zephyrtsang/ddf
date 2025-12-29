package com.yelink.dfs.service.common.config;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfscommon.entity.dfs.QueryFieldConfigEntity;

import java.util.List;

/**
 * @author makejava
 * @since 2022-09-21 10:48:28
 */
public interface QueryFieldConfigService extends IService<QueryFieldConfigEntity> {

    /**
     * 刷新缓存
     * @return
     */
    List<QueryFieldConfigEntity> refreshCache();

    /**
     * 获取列表
     * @return
     */
    List<QueryFieldConfigEntity> getList();
}

