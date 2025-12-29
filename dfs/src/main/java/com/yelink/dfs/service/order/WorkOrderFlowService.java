package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.WorkOrderFlowEntity;

import java.util.List;


/**
 * Service
 *
 * @author Chensn
 * @Date 2022-06-21 09:59
 */
public interface WorkOrderFlowService extends IService<WorkOrderFlowEntity> {

    /**
     * 生成工单流转记录
     *
     * @param entity 流转记录
     * @return
     */
    boolean saveWorkOrderFlow(WorkOrderFlowEntity entity, String username);


    /**
     * 获取工单流转记录
     * @param workOrderNumber 工单号
     * @return
     */
    List<WorkOrderFlowEntity> getWorkOrderFlowList(String workOrderNumber);
}
