package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.order.WorkOrder10minSumEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsWorkOrder10minDeltaDTO;
import com.yelink.dfs.mapper.order.WorkOrder10minSumMapper;
import com.yelink.dfs.service.order.WorkOrder10minSumService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author shiqidi
 */
@Service
@AllArgsConstructor
public class WorkOrder10minSumServiceImpl extends ServiceImpl<WorkOrder10minSumMapper, WorkOrder10minSumEntity> implements WorkOrder10minSumService {
    @Override
    public void updateDelta(MetricsWorkOrder10minDeltaDTO dto) {
        baseMapper.updateDelta(dto);
    }
}
