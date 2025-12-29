package com.yelink.dfs.mapper.screen;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.screen.ComponentDataEntity;

/**
 * ComponentMapper
 *
 * @author yijx
 * @Date 2021-10-25 12:44
 */
public interface ComponentDataMapper extends BaseMapper<ComponentDataEntity> {

    /**
     * 演示数据初始化
     */
    void initComponentData();

}
