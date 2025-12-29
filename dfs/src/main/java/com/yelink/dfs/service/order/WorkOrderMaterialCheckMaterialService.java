package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderMaterialCheckMaterialEntity;

import java.util.List;


/**
 * Service
 *
 * @author xiong
 * @Date 2021-03-11 10:18
 */
public interface WorkOrderMaterialCheckMaterialService extends IService<WorkOrderMaterialCheckMaterialEntity> {

    /**
     * 保存工单上料防错物料信息
     *
     * @param workOrderEntity
     */
    List<WorkOrderMaterialCheckMaterialEntity> add(WorkOrderEntity workOrderEntity);

    /**
     * 更新工单上料防错物料信息
     *
     * @param workOrderEntity
     */
    void update(WorkOrderEntity workOrderEntity);

    /**
     * 查询上料防错物料信息
     * @param workOrderEntity
     * @return
     */
    List<WorkOrderMaterialCheckMaterialEntity> getCheckMaterials(WorkOrderEntity workOrderEntity);
}
