package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.WorkOrderDeviceRelevanceEntity;

import java.util.List;


/**
 * Service
 *
 * @author zhengfu
 * @Date 2020-12-03 11:14
 */
public interface WorkOrderDeviceRelevanceService extends IService<WorkOrderDeviceRelevanceEntity> {

    /**
     * 工单设备关联查询
     * @param workOrderId
     * @return
     */
    List<WorkOrderDeviceRelevanceEntity> getByWorkOrderIdFromRedis(Integer workOrderId);
}
