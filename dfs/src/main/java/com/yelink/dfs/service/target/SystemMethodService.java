package com.yelink.dfs.service.target;


import com.yelink.dfs.entity.target.TargetModelEntity;

/**
 * 系统指标监控
 *
 * @author zengzhengfu
 * @Date 2021-03-03 15:47
 */
public interface SystemMethodService {
    /**
     * 系统指标监控
     *
     * @param entity
     */
    void diskCapacity(TargetModelEntity entity);

}
