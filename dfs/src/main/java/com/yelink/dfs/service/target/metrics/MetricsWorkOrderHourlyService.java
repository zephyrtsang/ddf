package com.yelink.dfs.service.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderHourlyEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsWorkOrderHourlyDeltaDTO;

import java.util.List;


/**
 * Service
 *
 * @author shiqidi
 */
@DS(DsName.METRICS)
public interface MetricsWorkOrderHourlyService extends IService<MetricsWorkOrderHourlyEntity> {

    /**
     * 更新差值
     * @param newDelta 变量
     */
    void updateDelta(MetricsWorkOrderHourlyDeltaDTO newDelta);

    /**
     * 删除工单关联统计表
     *
     * @param workOrderNumber 工单号
     */
    void removeTransactional(String workOrderNumber);

    /**
     * 批量新增
     *
     * @param metricsWorkOrderHourlyEntities 记录
     */
    void batchSaveTransactional(List<MetricsWorkOrderHourlyEntity> metricsWorkOrderHourlyEntities);
}
