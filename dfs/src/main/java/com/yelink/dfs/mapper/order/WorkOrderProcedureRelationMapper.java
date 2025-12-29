package com.yelink.dfs.mapper.order;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderProcedureRelationEntity;

import java.util.List;

/**
 * WorkOrderProcedureRelationMapper
 *
 * @author zhuang
 * @Date 2022-04-21 12:04
 */
public interface WorkOrderProcedureRelationMapper extends BaseMapper<WorkOrderProcedureRelationEntity> {

    /**
     * 获取工单
     *
     * @param nextCpIds
     * @param state
     */
    Integer getWorkOrderCountByCirculationState(List<Integer> nextCpIds, Integer state);

    /**
     * 最小流转时长
     *
     * @param nextCpId
     * @return
     */
    WorkOrderEntity getMinCirculationDuration(Integer nextCpId, Integer orderId);
}
