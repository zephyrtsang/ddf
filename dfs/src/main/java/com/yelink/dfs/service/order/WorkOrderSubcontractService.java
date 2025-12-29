package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderSubcontractEntity;
import com.yelink.dfs.entity.order.dto.WorkOrderSubcontractCountDTO;
import com.yelink.dfs.entity.order.dto.WorkOrderSubcontractInsertDTO;
import com.yelink.dfs.entity.supplier.SupplierEntity;

import java.util.List;


/**
 *
 * @author idea
 */
public interface WorkOrderSubcontractService extends IService<WorkOrderSubcontractEntity> {

    /**
     * 新增 工单委外 标识
     * @param dto 入参
     */
    void add(WorkOrderSubcontractInsertDTO dto);

    /**
     * 展示 工单列表 委外信息
     * @param workOrders 工单列表
     */
    void showSubcontract(List<WorkOrderEntity> workOrders);

    Integer orderCount(WorkOrderSubcontractCountDTO dto);

    /**
     * 根据工单号获取委外供应商列表
     * @param workOrderNumber 工单
     * @return 委外供应商列表
     */
    List<WorkOrderSubcontractEntity> getSupplierByWorkOrderNumber(String workOrderNumber);
}
