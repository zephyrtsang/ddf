package com.yelink.dfs.open.v2.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.order.WorkOrderDeviceRelevanceEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderLineRelevanceEntity;
import com.yelink.dfs.entity.order.WorkOrderTeamRelevanceEntity;
import com.yelink.dfs.open.v2.order.dto.WorkOrderDetailQueryDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderListQueryDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderStateChangeDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderUpdateDTO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderBatchUpdateResultVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderDetailVO;

import java.util.List;
import java.util.Map;

public interface WorkOrderOpenService {

    /**
     * 获取工单详情接口（简化出入参）
     * @param
     * @return
     */
    WorkOrderDetailVO getWorkOrderDetailInfo(WorkOrderDetailQueryDTO dto);

    /**
     * 转成DetailVO
     * @param workOrderEntity
     * @return
     */
    WorkOrderDetailVO getDetailVO(WorkOrderEntity workOrderEntity);

    /**
     * 查询工单列表
     *
     * @param dto
     * @return
     */
    Page<WorkOrderDetailVO> getList(WorkOrderListQueryDTO dto);

    List<WorkOrderDetailVO> getWorkOrderDetailVOS(List<String> queryAddition, List<WorkOrderEntity> workOrders);

    void getResourceVos(WorkOrderEntity workOrderEntity, Map<Integer, List<WorkOrderDeviceRelevanceEntity>> relevanceDeviceMap, Map<Integer, String> deviceMap, Map<Integer, List<WorkOrderTeamRelevanceEntity>> relevanceTeamMap, Map<Integer, String> teamMap, Map<Integer, List<WorkOrderLineRelevanceEntity>> relevanceLineMap, Map<Integer, String> lineMap);

    /**
     * 工单状态变更
     *
     * @param list
     */
    void changeWorkOrderState(List<WorkOrderStateChangeDTO> list);

    /**
     * 批量更新生产工单
     */
    void batchUpdate(List<WorkOrderUpdateDTO> updateList);

    /**
     * 批量更新生产工单
     * 注意：只更新已存在的工单号，不存在的工单号会返回失败信息
     *
     * @return 批量更新结果，包含成功和失败的详细信息
     */
    WorkOrderBatchUpdateResultVO batchUpdateWorkOrders(List<WorkOrderUpdateDTO> updateList);
}
