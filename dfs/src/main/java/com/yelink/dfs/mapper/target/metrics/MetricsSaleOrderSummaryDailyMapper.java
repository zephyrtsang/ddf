package com.yelink.dfs.mapper.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.target.metrics.MetricsSaleOrderSummaryDailyEntity;
import org.springframework.stereotype.Repository;

/**
 * 销售订单-汇总每日统计 Mapper
 * @author shiqidi
 */
@Repository
@DS(DsName.METRICS)
public interface MetricsSaleOrderSummaryDailyMapper extends BaseMapper<MetricsSaleOrderSummaryDailyEntity> {

} 