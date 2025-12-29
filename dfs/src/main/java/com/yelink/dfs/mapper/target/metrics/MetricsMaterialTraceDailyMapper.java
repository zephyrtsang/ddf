package com.yelink.dfs.mapper.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.target.metrics.MetricsLineDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsMaterialTraceDailyEntity;
import org.springframework.stereotype.Repository;

/**
 *
 * @author shiqidi
 */
@Repository
@DS(DsName.METRICS)
public interface MetricsMaterialTraceDailyMapper extends BaseMapper<MetricsMaterialTraceDailyEntity> {


}
