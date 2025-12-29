package com.yelink.dfs.mapper.order;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitInputRecordEntity;
import org.springframework.stereotype.Repository;

/**
 * @author idea
 */
@Repository
public interface WorkOrderBasicUnitInputRecordMapper extends BaseMapper<WorkOrderBasicUnitInputRecordEntity> {
    /**
     * 查询投产记录列表
     * @param sql
     * @param page
     * @return
     */
    Page<WorkOrderBasicUnitInputRecordEntity> getList(String sql, Page<Object> page);
} 