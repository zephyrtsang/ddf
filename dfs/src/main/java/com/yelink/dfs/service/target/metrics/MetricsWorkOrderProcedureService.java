package com.yelink.dfs.service.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderProcedureEntity;

import java.util.List;


/**
 * Service
 *
 * @author shiqidi
 */
@DS(DsName.METRICS)
public interface MetricsWorkOrderProcedureService extends IService<MetricsWorkOrderProcedureEntity> {

    /**
     * 通过唯一束缚 更新或新增
     * @param results 数据集
     */
    void saveOrUpdateBatchByUnique(List<MetricsWorkOrderProcedureEntity> results);


}
