package com.yelink.dfs.service.common.config;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfscommon.dto.common.config.PageRedirectParamDTO;
import com.yelink.dfscommon.dto.common.config.PageRedirectSelectDTO;
import com.yelink.dfscommon.entity.dfs.PageRedirectEntity;

/**
 * 页面跳转
 *
 * @author makejava
 * @since 2022-09-21 10:48:28
 */
public interface PageRedirectService extends IService<PageRedirectEntity> {

    /**
     * 获取页面跳转列表
     *
     * @param selectDTO 查询条件
     * @return 页面跳转列表
     */
    Page<PageRedirectEntity> getPage(PageRedirectSelectDTO selectDTO);

    /**
     * 新增页面跳转配置
     *
     * @return
     */
    void insert(PageRedirectEntity entity);

    /**
     * 更新页面跳转配置
     *
     * @return
     */
    void update(PageRedirectEntity entity);

    /**
     * 删除页面跳转配置
     *
     * @return
     */
    void delete(PageRedirectParamDTO paramDTO);

    /**
     * 页面跳转配置详情
     *
     * @return
     */
    PageRedirectEntity detail(PageRedirectParamDTO paramDTO);

}

