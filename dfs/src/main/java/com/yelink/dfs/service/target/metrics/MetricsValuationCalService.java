package com.yelink.dfs.service.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.target.metrics.MetricsValuationCalEntity;

import java.util.List;


/**
 * @author idea
 */
@DS(DsName.METRICS)
public interface MetricsValuationCalService extends IService<MetricsValuationCalEntity> {

    /**
     * 查是否存在
     * @param wrapper 查询参数
     * @return 是否存在
     */
    boolean existTransactional(LambdaQueryWrapper<MetricsValuationCalEntity> wrapper);

    /**
     * 删除工单关联统计表
     *
     * @param workOrderNumber 工单号
     * @return
     */
    void removeTransactional(String workOrderNumber);

    /**
     * 批量新增
     *
     * @param metricsValuationCalEntities 记录
     * @return
     */
    void batchSaveTransactional(List<MetricsValuationCalEntity> metricsValuationCalEntities);
}
;