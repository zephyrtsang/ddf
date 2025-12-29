package com.yelink.dfs.service.defect;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.defect.MaintainSchemeFaultEntity;
import com.yelink.dfs.entity.maintain.MaintainSchemeEntity;

import java.util.List;

/**
 * 质检方案和故障类型定义
 */
public interface MaintainSchemeFaultService extends IService<MaintainSchemeFaultEntity> {
    /**
     * 根据故障类型id进行删除
     */
    List<MaintainSchemeFaultEntity> getById(Integer faultTypeId);

    /**
     * 新增质检返工方案和故障类型关联
     * @param entity
     */
    void saveSchemeFault(MaintainSchemeEntity entity);

    /**
     * 根据质检返工方案删除
     * @param schemeId
     */
    void deleteBySchemeFault(Integer schemeId);
}
