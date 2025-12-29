package com.yelink.dfs.service.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.target.metrics.MetricsLineDailyEntity;

import java.util.List;


/**
 * Service
 *
 * @author shiqidi
 */
@DS(DsName.METRICS)
public interface MetricsLineDailyService extends IService<MetricsLineDailyEntity> {

    /**
     * 保存或更新 -> 通过唯一性
     * @param results 保存的数据
     */
    void saveOrUpdateBatchByUnique(List<MetricsLineDailyEntity> results);
}
