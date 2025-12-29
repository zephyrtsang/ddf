package com.yelink.dfs.service.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.statement.dto.WorkOrderTotalStatisticsSelectDTO;
import com.yelink.dfs.entity.statement.vo.WorkOrderTotalStatisticsByCenterMaterialVO;
import com.yelink.dfs.entity.statement.vo.WorkOrderTotalStatisticsByMaterialVO;
import com.yelink.dfs.entity.statement.vo.WorkOrderTotalStatisticsByUnitMaterialVO;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderEntity;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderTotalEntity;

import java.util.List;


/**
 * Service
 *
 * @author shiqidi
 */
public interface MetricsWorkOrderTotalService extends IService<MetricsWorkOrderTotalEntity> {

    /**
     * 批量新增
     *
     * @param recordWorkOrderStateEntities 记录
     * @return
     */
    void batchSaveTransactional(List<MetricsWorkOrderTotalEntity> recordWorkOrderStateEntities);

    /**
     * 删除工单关联统计表
     *
     * @param workOrderNumber 工单号
     * @return
     */
    void removeTransactional(String workOrderNumber);

    void setInitWorkOrder();

    Page<WorkOrderTotalStatisticsByUnitMaterialVO> listGroupUnitMaterial(WorkOrderTotalStatisticsSelectDTO params);

    Page<WorkOrderTotalStatisticsByMaterialVO> listGroupMaterial(WorkOrderTotalStatisticsSelectDTO params);

    Page<WorkOrderTotalStatisticsByCenterMaterialVO> listGroupCenterMaterial(WorkOrderTotalStatisticsSelectDTO params);

}
