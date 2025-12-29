package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitCountEntity;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2025/3/25
 */
public interface WorkOrderBasicUnitCountService extends IService<WorkOrderBasicUnitCountEntity> {

    /**
     * @param workOrder
     * @param deviceId
     * @param isMain
     */
    void addRecord(WorkOrderEntity workOrder, Integer deviceId, boolean isMain);
}
