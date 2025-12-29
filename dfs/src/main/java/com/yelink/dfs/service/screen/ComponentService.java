package com.yelink.dfs.service.screen;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.screen.ComponentEntity;
import com.yelink.dfs.entity.screen.dto.ScreenComponentDTO;


/**
 * Service
 *
 * @author yijx
 * @Date 2021-10-25 12:44
 */
public interface ComponentService extends IService<ComponentEntity> {
    /**
     * 查询大屏下的组件
     * @param id
     */
    ScreenComponentDTO detail(Integer id);
}
