package com.yelink.dfs.service.order;

import com.yelink.dfs.open.v1.workOrder.dto.WorkOrderUpdateInsertDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderBatchInsertDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderBatchOperationUpdateDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderDeleteDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderUpdateDTO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderBatchDeleteResultVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderBatchInsertResultVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderBatchUpdateResultVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderSyncResultVO;

import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/7/31
 */
public interface WorkOrderSubService {

    /**
     * 新增-更新工单
     *
     * @param workOrderUpdateDTO
     */
    void upsert(WorkOrderUpdateInsertDTO workOrderUpdateDTO);

    /**
     * 同步生产工单
     *
     * @param dtos 需要同步的生产工单列表
     * @return 同步结果，包含新增、更新和失败的详细信息
     */
    WorkOrderSyncResultVO sync(List<WorkOrderUpdateInsertDTO> dtos);

    /**
     * 批量新增生产工单
     * 注意：已存在的工单号会返回失败信息
     *
     * @param dto 包含工单列表的新增DTO
     * @return 批量新增结果，包含成功和失败的详细信息
     */
    WorkOrderBatchInsertResultVO batchInsertWorkOrders(WorkOrderBatchInsertDTO dto);

    /**
     * 批量删除生产工单
     * 注意：删除前会进行完整的业务校验，删除失败会返回失败信息
     *
     * @param dto 包含工单号列表的删除DTO
     * @return 批量删除结果，包含成功和失败的详细信息
     */
    WorkOrderBatchDeleteResultVO batchDeleteWorkOrders(WorkOrderDeleteDTO dto);
}
