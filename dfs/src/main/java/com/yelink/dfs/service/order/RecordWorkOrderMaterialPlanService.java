package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.RecordWorkOrderMaterialPlanEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;


/**
 * Service
 *
 * @author xiong
 * @Date 2021-08-26 15:14
 */
public interface RecordWorkOrderMaterialPlanService extends IService<RecordWorkOrderMaterialPlanEntity> {

    /**
     * 更新计划数量对应得重量记录
     *
     * @param workOrderEntity
     */
    void updateMaterialPlan(WorkOrderEntity workOrderEntity);

    /**
     * 保存计划数量对应得重量记录
     *
     * @param workOrderEntity
     */
    void addMaterialPlan(WorkOrderEntity workOrderEntity);
}
