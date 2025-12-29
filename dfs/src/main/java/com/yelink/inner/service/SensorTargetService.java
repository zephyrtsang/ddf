package com.yelink.inner.service;


import com.yelink.dfs.entity.sensor.SensorEntity;


/**
 * @Description: 传感器数据转化指标，暂存缓存，待定时任务将其转为目标对象的指标
 * @Author: zengzhengfu
 * @Date: 2021/3/1
 */
public interface SensorTargetService {

    /**
     * 机器手环转换成工作状态
     *
     * @param entity
     */
    void parseWristBandTarget(SensorEntity entity);

    /**
     * 计数器转换成工作状态
     *
     * @param eui
     * @param count
     * @param lastCount
     */
    void parseInnerCounterTarget(String eui, Double count, Double lastCount);

    /**
     * 放入缓存中
     *
     * @param entity
     */
    void pushIntoRedisQueue(SensorEntity entity);

}
