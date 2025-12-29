package com.yelink.dfs.service.screen;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.screen.ScreenComponentEntity;
import com.yelink.dfs.entity.screen.dto.ScreenComponentDTO;


/**
 * Service
 *
 * @author yijx
 * @Date 2021-10-19 20:43
 */
public interface ScreenComponentService extends IService<ScreenComponentEntity> {
    
    Page<ScreenComponentEntity> getList(Integer current, Integer size);

    /**
     * 添加组件
     *
     * @param screenComponentDTO
     */
    void add(ScreenComponentDTO screenComponentDTO) throws Exception;

    /**
     * 修改组件
     *
     * @param screenComponentDTO
     */
    void updateBy(ScreenComponentDTO screenComponentDTO) throws Exception;

    /**
     * 置顶大屏数据
     *
     * @param id
     * @return
     */
    void topScreen(Integer id);
}
