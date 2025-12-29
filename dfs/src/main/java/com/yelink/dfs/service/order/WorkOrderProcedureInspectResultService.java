package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.WorkOrderProcedureInspectResultEntity;
import com.yelink.dfs.entity.order.vo.WorkOrderProcedureInspectResultVO;
import com.yelink.dfs.entity.product.ProcedureInspectRecordBaseUnitRelationEntity;
import com.yelink.dfs.entity.product.ProcedureInspectRecordEntity;

import java.util.List;


/**
 * Service
 *
 * @author yijx
 * @Date 2021-09-26 15:28
 */
public interface WorkOrderProcedureInspectResultService extends IService<WorkOrderProcedureInspectResultEntity> {

    /**
     * 查询工单的工序检验项结果列表
     *
     * @param workOrderNumber
     * @return
     */
    WorkOrderProcedureInspectResultVO getProcedureInspectResultList(String workOrderNumber, String username);

    /**
     * 更新工单的工序检验项结果列表
     *
     * @param
     * @return
     */
    void updateProcedureInspectResultList(WorkOrderProcedureInspectResultVO dto, String username);

    void saveOrUpdateRecords(List<ProcedureInspectRecordEntity> recordEntities, String username, String workOrderNumber, String flowCode, ProcedureInspectRecordBaseUnitRelationEntity build);
}
