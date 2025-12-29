package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderProcedureRelationEntity;
import com.yelink.dfs.entity.order.dto.ProcedureWorkOrderSelectDTO;
import com.yelink.dfs.entity.product.CraftProcedureEntity;

import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author zhuang
 * @Date 2022-04-21 12:04
 */
public interface WorkOrderProcedureRelationService extends IService<WorkOrderProcedureRelationEntity> {

    /**
     * 通过工序ID获取关联的工单列表
     *
     * @param procedureId 工序类型ID
     * @return
     */
    List<WorkOrderEntity> getWorkOrderListByProcedureId(Integer procedureId);

    /**
     * 通过工单号获取关联的工艺工序名称
     *
     * @param workOrderNumber 工单号
     * @return
     */
    List<String> getCraftProcedureNamesByWorkOrderNumber(String workOrderNumber);


    /**
     * 通过工单号获取关联的工艺工序对象
     *
     * @param workOrderNumber 工单号
     * @return
     */
    List<CraftProcedureEntity> getCraftProcedureListByWorkOrderNumber(String workOrderNumber);

    /**
     * 插入到工单工序关联表
     *
     * @param workOrderEntity 工单
     * @return
     */
    void insertWorkOrderProcedureRelation(WorkOrderEntity workOrderEntity);

    /**
     * 更新工单工序关联表
     *
     * @param workOrderEntity 工单
     * @return
     */
    void updateWorkOrderProcedureRelation(WorkOrderEntity workOrderEntity);

    /**
     * 根据工艺工序id 查询工单列表
     *
     * @param craftProcedureId 工艺工序id
     * @return
     */
    List<WorkOrderEntity> getWorkOrderListByCraftProcedureId(Integer craftProcedureId, String orderNumber, String username);

    /**
     * 根据工单获取工单工序关联对象列表
     *
     * @param workOrderNumber 工单号
     * @return
     */
    List<WorkOrderProcedureRelationEntity> getWorkOrderProcedureRelationEntities(String workOrderNumber);

    /**
     * 通过工艺工序id插询工单
     *
     * @param nextCpIds
     * @param workOrderCirculationState
     * @return
     */
    Integer getWorkOrderCountByCirculationState(List<Integer> nextCpIds, Integer workOrderCirculationState);

    /**
     * 获取最小流转时长
     *
     * @param nextCpId
     * @return
     */
    WorkOrderEntity getMinCirculationDuration(Integer nextCpId, Integer orderId);

    /**
     * 根据工艺工序名称模糊搜索 获取工单ids
     *
     * @param craftName
     * @return
     */
    List<Integer> getWorkOrderListByProcedureName(String craftName);

    /**
     * 获取工单绑定工艺工序Entity
     *
     * @param workOrderId 工单id
     * @param procedureId 工序id
     * @return
     */
    WorkOrderProcedureRelationEntity getOneByWorkOrderAndProcedureId(Integer workOrderId, Integer procedureId);

    /**
     * 根据工序id查询工单列表
     * @param dto 入参
     * @return 工单列表
     */
    List<WorkOrderEntity> getProcedureOrderList(ProcedureWorkOrderSelectDTO dto);

    /**
     * 根据id获取工单对应的工序id
     * @param workOrderId
     * @return
     */
    List<Integer> getProcedureIdsByWorkerOrderId(Integer workOrderId);

    /**
     * 获取 工单-工艺工序集合 Map
     * @param workOrderNumbers 工单列表
     * @return 分组
     */
    Map<String, List<CraftProcedureEntity>> workOrderCraftProceduresGroup(List<String> workOrderNumbers);

    /**
     * 获取关联的工序名称
     * @param
     * @return
     */
    Map<String, String> getProcedureNameMap(List<WorkOrderEntity> records);

    /**
     * 根据工单号分组，获取工艺工序ID字段，按英文逗号分隔
     * @param workOrderNumbers 工单号列表
     * @return Map<工单号, 工艺工序ID字符串>
     */
    Map<String, String> getCraftProcedureIdMap(List<String> workOrderNumbers);
}
