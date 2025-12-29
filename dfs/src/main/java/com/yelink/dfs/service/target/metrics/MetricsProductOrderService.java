package com.yelink.dfs.service.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.target.metrics.MetricsProductOrderEntity;

import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author shiqidi
 */
@DS(DsName.METRICS)
public interface MetricsProductOrderService extends IService<MetricsProductOrderEntity> {

    /**
     * 批量保存更新 -> 根据生产订单号
     * @param results 结果集
     */
    void saveOrUpdateBatchByProductOrderNumber(List<MetricsProductOrderEntity> results);
}
