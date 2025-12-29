package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.tmp.TmpMaterialReadinessInspectionEntity;


/**
 * Service
 *
 * @author xiong
 * @Date 2021-08-24 15:48
 */
public interface TmpMaterialReadinessInspectionService extends IService<TmpMaterialReadinessInspectionEntity> {
    /**
     * 获取某个工单的物料扣减列表
     *
     * @param workOrderNumber
     * @param current
     * @param size
     * @return
     */
    Page<TmpMaterialReadinessInspectionEntity> getListByWorkOrderNumber(String workOrderNumber, Integer current, Integer size);

    /**
     * 通过原料以及工单号查到物料最新的扣减详情
     *
     * @param rawMaterialCode
     * @return
     */
    TmpMaterialReadinessInspectionEntity getEntityByMaterial(String rawMaterialCode);

    /**
     * 通过工单、物料coede、原料code查找对应的信息
     *
     * @param workOrderNumber
     * @param materialCode
     * @param rawMaterialCode
     * @return
     */
    TmpMaterialReadinessInspectionEntity getEntityByWorkOrderAndMaterial(String workOrderNumber, String materialCode, String rawMaterialCode);
}
