package com.yelink.dfs.service.screen;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.screen.ScreenConfigEntity;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-09-08 19:01
 */
public interface ScreenConfigService extends IService<ScreenConfigEntity> {

    Page<ScreenConfigEntity> getList(Integer current, Integer size);

}
