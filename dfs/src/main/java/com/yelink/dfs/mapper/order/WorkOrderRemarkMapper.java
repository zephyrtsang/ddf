package com.yelink.dfs.mapper.order;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.order.WorkOrderRemarkEntity;
import org.springframework.stereotype.Repository;

/**
 *
 * @author idea
 */
@Repository
public interface WorkOrderRemarkMapper extends BaseMapper<WorkOrderRemarkEntity> {

    Page<WorkOrderRemarkEntity> getList(String sql, Page<Object> page);
}
