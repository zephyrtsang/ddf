package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.ProcedureDeviceTargetReferenceEntity;

import java.util.List;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-06-17 14:32
 */
public interface ProcedureDeviceTargetReferenceService extends IService<ProcedureDeviceTargetReferenceEntity> {
    /**
     * 单个批次获取详细信息
     *
     * @param craftId
     * @param procedureId
     * @param modelId
     * @param targetName
     * @return
     */
    ProcedureDeviceTargetReferenceEntity getReferenceValue(Integer craftId, Integer procedureId, Integer modelId, String targetName);

    /**
     * 多个批次获取详细信息
     *
     * @param modelId
     * @param targetName
     * @return
     */
    ProcedureDeviceTargetReferenceEntity getReferenceValueByMoreBatch(Integer modelId, String targetName);

    /**
     * 通过工艺id、工艺工序id、设备id查询工艺工序设备参数
     *
     * @param craftId       工艺id
     * @param procedureId   工艺工序id
     * @param deviceModelId 设备id
     * @return
     */
    List<ProcedureDeviceTargetReferenceEntity> getProcessEquipmentParameters(Integer craftId, Integer procedureId, Integer deviceModelId);

}
