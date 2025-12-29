package com.yelink.dfs.service.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.target.metrics.MetricsProductOrderMonthlyEntity;

import java.util.Date;
import java.util.List;


/**
 * Service
 *
 * @author shiqidi
 */
@DS(DsName.METRICS)
public interface MetricsProductOrderMonthlyService extends IService<MetricsProductOrderMonthlyEntity> {


    /**
     * 批量保存更新 -> 根据生产订单号 + 月份
     * @param results 保存集
     * @param month 月份(yyyy-MM)
     */
    void saveOrUpdateBatchByProductOrderNumber(List<MetricsProductOrderMonthlyEntity> results, Date month);
}
