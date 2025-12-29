package com.yelink.dfs.mapper.order;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.order.WorkOrderInputEntity;

/**
 * WorkOrderInputMapper
 *
 * @author Chensn
 * @Date 2022-06-21 10:01
 */
public interface WorkOrderInputMapper extends BaseMapper<WorkOrderInputEntity> {

    /**
     * 分页查询
     * @param sql
     * @param page
     * @return
     */
    Page<WorkOrderInputEntity> getList(String sql, Page<Object> page);
}
