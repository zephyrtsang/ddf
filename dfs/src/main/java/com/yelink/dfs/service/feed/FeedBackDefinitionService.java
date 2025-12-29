package com.yelink.dfs.service.feed;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.feed.FeedBackDefinitionEntity;

/**
 * @author yangyang
 * @Date 2022/3/29 18:03
 */
public interface FeedBackDefinitionService extends IService<FeedBackDefinitionEntity> {
    /**
     * 查询品质反馈列表
     *
     * @param feedBackDefinitionEntity
     * @return
     */
  Page<FeedBackDefinitionEntity> getList(FeedBackDefinitionEntity feedBackDefinitionEntity);

}
