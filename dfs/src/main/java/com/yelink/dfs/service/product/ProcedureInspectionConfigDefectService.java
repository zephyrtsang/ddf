package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfscommon.entity.dfs.productFlowCode.ProcedureInspectionConfigDefectEntity;
import com.yelink.dfscommon.entity.dfs.productFlowCode.ProcedureInspectionConfigEntity;

import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-03-24 10:40
 */
public interface ProcedureInspectionConfigDefectService extends IService<ProcedureInspectionConfigDefectEntity> {

    /**
     * 更新工序检验不良
     * @param configEntities
     */
    void updateDefectEntities(List<ProcedureInspectionConfigEntity> configEntities);
}
