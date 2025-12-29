package com.yelink.dfs.mapper.order;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.order.WorkOrder10minSumEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsWorkOrder10minDeltaDTO;
import org.springframework.stereotype.Repository;

/**
 *
 * @author shiqidi
 */
@Repository
public interface WorkOrder10minSumMapper extends BaseMapper<WorkOrder10minSumEntity> {

    /**
     * 根据差值更新历史数据
     * @param dto 差值入参
     */
    long updateDelta(MetricsWorkOrder10minDeltaDTO dto);
}
