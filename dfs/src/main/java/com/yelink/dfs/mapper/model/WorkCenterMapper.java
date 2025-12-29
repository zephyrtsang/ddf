package com.yelink.dfs.mapper.model;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import org.springframework.stereotype.Repository;

/**
 * GridMapper
 *
 * @author zengzhengfu
 * @Date 2020-12-03 11:14
 */
@Repository
public interface WorkCenterMapper extends BaseMapper<WorkCenterEntity> {

    Page<WorkCenterEntity> getList(String sql, Page<Object> page);
}
