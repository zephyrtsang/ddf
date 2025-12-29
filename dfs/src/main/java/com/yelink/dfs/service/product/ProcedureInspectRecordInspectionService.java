package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.ProcedureInspectRecordEntity;
import com.yelink.dfs.entity.product.ProcedureInspectRecordInspectionEntity;

import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-03-24 10:40
 */
public interface ProcedureInspectRecordInspectionService extends IService<ProcedureInspectRecordInspectionEntity> {

    /**
     * 保存记录检验项
     * @param recordEntities
     */
    void add(List<ProcedureInspectRecordEntity> recordEntities);

    /**
     * 查询记录检验项
     * @param procedureInspectRecordIds
     * @return
     */
    Map<Integer, ProcedureInspectRecordInspectionEntity> getRecordInspectionMap(List<Integer> procedureInspectRecordIds);
}
