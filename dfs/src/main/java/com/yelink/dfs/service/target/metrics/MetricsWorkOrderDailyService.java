package com.yelink.dfs.service.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.statement.dto.WorkOrderTotalStatisticsSelectDTO;
import com.yelink.dfs.entity.statement.vo.WorkOrderTotalStatisticsByCenterMaterialVO;
import com.yelink.dfs.entity.statement.vo.WorkOrderTotalStatisticsByMaterialVO;
import com.yelink.dfs.entity.statement.vo.WorkOrderTotalStatisticsByUnitMaterialVO;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderDailyEntity;

import java.util.Date;
import java.util.List;


/**
 * Service
 *
 * @author shiqidi
 */
@DS(DsName.METRICS)
public interface MetricsWorkOrderDailyService extends IService<MetricsWorkOrderDailyEntity> {

    /**
     * 保存或更新 -> 通过唯一性
     * @param results 保存的数据
     * @param recordDate 记录日期
     */
    void saveOrUpdateBatchByUnique(List<MetricsWorkOrderDailyEntity> results, Date recordDate);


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
     * @param metricsWorkOrderDailyEntities 记录
     * @return
     */
    void batchSaveTransactional(List<MetricsWorkOrderDailyEntity> metricsWorkOrderDailyEntities);


    Page<WorkOrderTotalStatisticsByUnitMaterialVO> listGroupUnitMaterial(WorkOrderTotalStatisticsSelectDTO params);

    Page<WorkOrderTotalStatisticsByMaterialVO> listGroupMaterial(WorkOrderTotalStatisticsSelectDTO params);

    Page<WorkOrderTotalStatisticsByCenterMaterialVO> listGroupCenterMaterial(WorkOrderTotalStatisticsSelectDTO params);
}
