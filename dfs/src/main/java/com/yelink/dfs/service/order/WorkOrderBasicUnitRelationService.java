package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitRelationEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfscommon.dto.dfs.WorkOrderBasicUnitInsertDTO;
import com.yelink.dfs.entity.order.dto.WorkOrderBasicUnitQueryDTO;

import java.util.List;
import java.util.Map;

/**
 * @author idea
 */
public interface WorkOrderBasicUnitRelationService extends IService<WorkOrderBasicUnitRelationEntity> {

    /**
     * 获取工单关联的的 基本生产单元
     * @param workOrderNumber 工单号
     * @return 多个关联的生产基本单元
     */
    List<WorkOrderBasicUnitRelationEntity> getByWorkOrderNumber(String workOrderNumber);
    List<WorkOrderBasicUnitRelationEntity> getDeviceRelations(String workOrderNumber, Boolean isProducing);
    List<WorkOrderBasicUnitRelationEntity> getTeamRelations(String workOrderNumber, Boolean isProducing);
    List<WorkOrderBasicUnitRelationEntity> getLineRelations(String workOrderNumber, Boolean isProducing);

    List<Integer> getDeviceIds(String workOrderNumber, Boolean isProducing);
    List<Integer> getTeamIds(String workOrderNumber, Boolean isProducing);

    /**
     * 获取工单列表关联的的 基本生产单元
     * @param workOrderNumbers 工单号集合
     * @return Map<工单号, 关联列表>
     */
    Map<String, List<WorkOrderBasicUnitRelationEntity>> groupByWorkOrderNumbers(List<String> workOrderNumbers);
    Map<String, List<WorkOrderBasicUnitRelationEntity>> groupDeviceRelations(List<String> workOrderNumbers);
    Map<String, List<WorkOrderBasicUnitRelationEntity>> groupTeamRelations(List<String> workOrderNumbers);
    Map<String, List<WorkOrderBasicUnitRelationEntity>> groupLineRelations(List<String> workOrderNumbers);


    /**
     * 获取隔离id集合
     * @param workOrder 工单号
     * @return 隔离id集合
     */
    List<String> getIsolation(WorkOrderEntity workOrder);

    /**
     * 查工单基本单元关系
     * @param dto 入参
     * @return 工单列表
     */
    List<WorkOrderBasicUnitRelationEntity> queryWorkOrderBasicUnit(WorkOrderBasicUnitQueryDTO dto);
    /**
     * 查工单列表
     * @param dto 入参
     * @return 工单列表
     */
    List<String> queryWorkOrderNumbers(WorkOrderBasicUnitQueryDTO dto);

    void batchSaveWorkOrderBasicUnits(List<WorkOrderBasicUnitInsertDTO> insertDTOS);

    /**
     * 查询正在被设备占用的工单号
     */
    String getOccupiedWorkOrderNumber(Integer workCenterId, Integer productionBasicUnitId);
}