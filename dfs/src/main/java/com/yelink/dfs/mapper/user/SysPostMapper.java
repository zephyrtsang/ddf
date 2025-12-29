package com.yelink.dfs.mapper.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfscommon.entity.dfs.SysPostEntity;

/**
 * SysJobMapper
 *
 * @author zhenghengqiu
 * @Date 2022-05-31 15:59
 */
public interface SysPostMapper extends BaseMapper<SysPostEntity> {

    Long getParentLevelCount(Integer id);
}
