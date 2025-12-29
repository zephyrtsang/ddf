package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.ProcedureDefInspectionConfigDefectEntity;
import com.yelink.dfs.entity.product.ProcedureDefInspectionConfigEntity;

import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-03-24 10:40
 */
public interface ProcedureDefInspectionConfigDefectService extends IService<ProcedureDefInspectionConfigDefectEntity> {

    /**
     * 更新工序定义检验不良
     * @param procedureCode
     * @param inspectionConfigEntities
     */
    void updateDefectEntities(String procedureCode, List<ProcedureDefInspectionConfigEntity> inspectionConfigEntities);

}
