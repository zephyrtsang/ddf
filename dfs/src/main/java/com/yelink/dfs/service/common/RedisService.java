package com.yelink.dfs.service.common;


import java.util.List;

/**
 * 公共方法
 *
 * @author zhuangweiqin
 * @Date 2021-06-10 15:37
 */
public interface RedisService {

    /**
     * 初始化进度并加锁
     *
     * @param progressKey   进度锁
     * @param lockKeyPrefix 下推单据的lockKey前缀
     */
    void initProgress(String progressKey, String lockKeyPrefix);

    /**
     * 释放锁
     *
     * @param lockKeyPrefix
     */
    void releaseLock(String lockKeyPrefix);

    /**
     * 推送数据, key为deviceId
     *
     * @param key
     * @param sensorValue
     */
    void pushData(String key, String sensorValue);

    /**
     * 获取最新的数据
     *
     * @param key
     * @return
     */
    String popData(String key);

    /**
     * 获取全部数据
     *
     * @param key
     * @return
     */
    List<String> popAllData(String key);

    /**
     * 获取值
     */
    String getData(String key);

    /**
     * 更新or新增
     *
     * @param key
     * @param value
     */
    void setOrUpdateData(String key, String value);

    /**
     * 批量删除
     *
     * @param key 前缀
     */
    void deleteData(String key);
}
