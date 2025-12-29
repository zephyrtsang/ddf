package com.yelink.dfs.mapper.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.target.metrics.MetricsDeviceStateDailyEntity;
import org.springframework.stereotype.Repository;

/**
 * MetricsDeviceStateDailyMapper
 *
 * @author zengzhengfu
 * @Date 2021-03-13 16:24
 */
@Repository
@DS(DsName.METRICS)
public interface MetricsDeviceStateDailyMapper extends BaseMapper<MetricsDeviceStateDailyEntity> {

}
