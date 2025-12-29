package com.yelink.dfs.service.node;


import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfscommon.entity.ams.PurchaseEntity;

/**
 * 自动上报节点数据处理
 *
 * @author yejiarun
 * @Date 2022-04-25 15:49
 */
public interface NodeAutoReportService {


    /**
     * 处理采购自动上报消息-》dfs
     * @param purchaseEntity
     */
    void purchaseAutoReport(PurchaseEntity purchaseEntity);

    /**
     * 处理工单自动上报消息-》dfs
     * @param workOrderEntity
     */
    void workOrderAutoReport(WorkOrderEntity workOrderEntity);


}
