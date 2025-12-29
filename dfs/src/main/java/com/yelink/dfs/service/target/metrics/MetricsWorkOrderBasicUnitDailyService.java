package com.yelink.dfs.service.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderBasicUnitDailyEntity;

import java.util.List;


/**
 * Service
 *
 * @author shiqidi
 */
@DS(DsName.METRICS)
public interface MetricsWorkOrderBasicUnitDailyService extends IService<MetricsWorkOrderBasicUnitDailyEntity> {

    /**
     * 通过唯一束缚 更新或新增
     * @param results 数据集
     */
    void saveOrUpdateBatchByUnique(List<MetricsWorkOrderBasicUnitDailyEntity> results);
}
