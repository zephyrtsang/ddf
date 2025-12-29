package com.yelink.dfs.mapper.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrder10minEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsWorkOrder10minDeltaDTO;
import org.springframework.stereotype.Repository;

/**
 *
 * @author shiqidi
 */
@Repository
@DS(DsName.METRICS)
public interface MetricsWorkOrder10minMapper extends BaseMapper<MetricsWorkOrder10minEntity> {

    /**
     * 根据差值更新历史数据
     * @param dto 差值入参
     */
    long updateDelta(MetricsWorkOrder10minDeltaDTO dto);
}
