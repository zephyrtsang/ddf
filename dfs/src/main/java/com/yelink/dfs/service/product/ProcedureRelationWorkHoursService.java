package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.ProcedureRelationWorkHoursEntity;
import com.yelink.dfs.entity.product.ProcessParameterConfigEntity;

import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-05-25 16:37
 */
public interface ProcedureRelationWorkHoursService extends IService<ProcedureRelationWorkHoursEntity> {
    /**
     * 更新工序工时(标准调试工时等3个)
     *
     * @param
     * @return
     */
    ProcedureRelationWorkHoursEntity updateEntityById(ProcedureRelationWorkHoursEntity entity);
    /**
     * 获取工序工时配置列表
     *
     * @param craftProcedureId 工艺工序id
     * @param craftId          工艺id
     * @return
     */
    List<ProcedureRelationWorkHoursEntity> getRelationWorkHours(Integer craftProcedureId, Integer craftId);
}
