package com.yelink.dfs.service.sensor;

import com.yelink.dfscommon.entity.dfs.FacCalEuiEntity;

/**
 * @description:
 * @author: zengfu
 * @create: 2022-03-17 15:14
 **/
public interface MemoryCalApplyService {

    /**
     * 更新对象
     *
     * @param eui
     * @param currentCountId
     * @param count
     * @param entity
     */
    void deal(String eui, Integer currentCountId, double count, FacCalEuiEntity entity);

}
