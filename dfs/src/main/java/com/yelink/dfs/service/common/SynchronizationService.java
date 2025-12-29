package com.yelink.dfs.service.common;

import com.yelink.dfs.entity.common.SynchronizationVo;

/**
 * @author xiong
 * @Date 2021/9/6 10:58
 */
public interface SynchronizationService {
    /**
     * 页面加锁
     *
     * @param key
     * @param username
     * @return
     */
    String addLock(SynchronizationVo key, String username);

    /**
     * 释放锁
     *
     * @param key
     * @return
     */
    boolean releaseLock(SynchronizationVo key);
}
