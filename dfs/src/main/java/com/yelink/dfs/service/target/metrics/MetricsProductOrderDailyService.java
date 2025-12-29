package com.yelink.dfs.service.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.target.metrics.MetricsProductOrderDailyEntity;

import java.util.Date;
import java.util.List;


/**
 * Service
 *
 * @author shiqidi
 */
@DS(DsName.METRICS)
public interface MetricsProductOrderDailyService extends IService<MetricsProductOrderDailyEntity> {

    /**
     * 批量保存更新 -> 根据生产订单号 + 日期
     * @param results 保存集
     * @param recordDate 记录日期
     */
    void saveOrUpdateBatchByProductOrderNumber(List<MetricsProductOrderDailyEntity> results, Date recordDate);
}
