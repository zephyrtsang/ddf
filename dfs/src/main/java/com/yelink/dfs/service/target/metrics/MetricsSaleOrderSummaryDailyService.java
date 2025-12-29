package com.yelink.dfs.service.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.target.metrics.MetricsSaleOrderSummaryDailyEntity;

import java.util.Date;
import java.util.List;

/**
 * 销售订单-汇总每日统计 Service
 * @author shiqidi
 */
@DS(DsName.METRICS)
public interface MetricsSaleOrderSummaryDailyService extends IService<MetricsSaleOrderSummaryDailyEntity> {

    /**
     * 通过唯一约束更新或新增
     * @param results 数据集
     */
    void saveOrUpdateBatchByUnique(List<MetricsSaleOrderSummaryDailyEntity> results);
} 