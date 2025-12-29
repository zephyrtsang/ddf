package com.yelink.dfs.service.target;

import com.yelink.dfs.entity.target.TargetModelEntity;

/**
 * @author yejiarun
 * @date 2021/3/13 10:33
 */
public interface MethodService {

    /**
     * 指标处理方法
     *
     * @param entity
     */
    void deal(TargetModelEntity entity);
}
