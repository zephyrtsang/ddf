package com.yelink.dfs.service.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderEntity;

import java.util.List;


/**
 * Service
 *
 * @author shiqidi
 */
@DS(DsName.METRICS)
public interface MetricsWorkOrderService extends IService<MetricsWorkOrderEntity> {

    /**
     * 保存或更新 -> 通过唯一性
     * @param results 保存的数据
     */
    void saveOrUpdateBatchByUnique(List<MetricsWorkOrderEntity> results);

    /**
     * 批量新增
     *
     * @param recordWorkOrderStateEntities 记录
     * @return
     */
    void batchSaveTransactional(List<MetricsWorkOrderEntity> recordWorkOrderStateEntities);

    /**
     * 删除工单关联统计表
     *
     * @param workOrderNumber 工单号
     * @return
     */
    void removeTransactional(String workOrderNumber);

    void setInitWorkOrder();

}
