package com.yelink.dfs.service.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.target.metrics.MetricsProductOrderProcedureEntity;

import java.util.List;


/**
 * Service
 *
 * @author shiqidi
 */
@DS(DsName.METRICS)
public interface MetricsProductOrderProcedureService extends IService<MetricsProductOrderProcedureEntity> {

    /**
     * 批量保存或更新 通过唯一键
     * @param results 数据
     */
    void saveOrUpdateBatchByUnique(List<MetricsProductOrderProcedureEntity> results);
}
