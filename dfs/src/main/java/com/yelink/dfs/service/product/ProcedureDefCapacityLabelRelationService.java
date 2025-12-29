package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.ProcedureDefCapacityLabelRelationEntity;

import java.util.List;

/**
 * 工序定义和能力标签关联表Service接口
 */
public interface ProcedureDefCapacityLabelRelationService extends IService<ProcedureDefCapacityLabelRelationEntity> {

    /**
     * 根据工序定义编码查询关联的能力标签
     * @param procedureDefCode 工序定义编码
     * @return 关联的能力标签列表
     */
    List<ProcedureDefCapacityLabelRelationEntity> getByProcedureDefCode(String procedureDefCode);

    /**
     * 根据能力标签编码查询关联的工序定义
     * @param labelCode 能力标签编码
     * @return 关联的工序定义列表
     */
    List<ProcedureDefCapacityLabelRelationEntity> getByLabelCode(String labelCode);

    /**
     * 批量新增关联关系
     * @param entities 关联关系列表
     * @return 是否成功
     */
    boolean batchAdd(List<ProcedureDefCapacityLabelRelationEntity> entities);

    /**
     * 根据工序定义编码删除关联关系
     * @param procedureDefCode 工序定义编码
     * @return 是否成功
     */
    boolean deleteByProcedureDefCode(String procedureDefCode);

    /**
     * 根据能力标签编码删除关联关系
     * @param labelCode 能力标签编码
     * @return 是否成功
     */
    boolean deleteByLabelCode(String labelCode);
}