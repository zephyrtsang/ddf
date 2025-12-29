package com.yelink.dfs.service.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.target.metrics.MetricsStaffWorkOrderDailyEntity;

import java.util.List;


/**
 * Service
 *
 * @author shiqidi
 */
@DS(DsName.METRICS)
public interface MetricsStaffWorkOrderDailyService extends IService<MetricsStaffWorkOrderDailyEntity> {

    /**
     * 通过唯一束缚 更新或新增
     * @param results 数据集
     */
    void saveOrUpdateBatchByUnique(List<MetricsStaffWorkOrderDailyEntity> results);
}
