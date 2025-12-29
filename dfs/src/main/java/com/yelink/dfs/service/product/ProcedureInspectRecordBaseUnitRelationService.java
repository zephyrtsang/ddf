package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.ProcedureInspectRecordBaseUnitRelationEntity;

import java.util.List;

/**
 * 工序基本单元关联表 服务接口
 *
 * @author assistant
 * @Date 2024-03-13
 */
public interface ProcedureInspectRecordBaseUnitRelationService extends IService<ProcedureInspectRecordBaseUnitRelationEntity> {

    /**
     * 根据工序检验记录ID查询关联的生产基本单元
     *
     * @param procedureInspectRecordId 工序检验记录ID
     * @return 生产基本单元列表
     */
    List<ProcedureInspectRecordBaseUnitRelationEntity> getByProcedureInspectRecordId(Integer procedureInspectRecordId);

}