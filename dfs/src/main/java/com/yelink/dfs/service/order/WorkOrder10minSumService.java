package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.WorkOrder10minSumEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsWorkOrder10minDeltaDTO;


/**
 * Service
 *
 * @author shiqidi
 */
public interface WorkOrder10minSumService extends IService<WorkOrder10minSumEntity> {

    /**
     * <p>根据差值更新历史数据</p>
     * 只更新满足条件的最后两条（这部分还要用于计算），减少性能损耗
     * @param dto 差值入参
     */
    void updateDelta(MetricsWorkOrder10minDeltaDTO dto);
}
