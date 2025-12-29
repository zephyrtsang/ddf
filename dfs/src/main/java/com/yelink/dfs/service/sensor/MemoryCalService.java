package com.yelink.dfs.service.sensor;

import com.yelink.dfs.entity.target.CountEntity;

import java.util.List;


/**
 * @Description: 内存计算相关接口
 * @Author: zengzhengfu
 * @Date: 2022/3/17
 */
public interface MemoryCalService {

    /**
     * 内存计算累计值
     *
     * @param build
     * @param isTask
     */
    void calAccumulationInMemory(List<CountEntity> build, boolean isTask);

    /**
     * 通过定时任务触发内存计算
     *
     * @param eui
     */
    void calByTask(String eui, String targetName);
}
