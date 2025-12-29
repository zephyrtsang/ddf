package com.yelink.dfs.service.common;

import java.util.concurrent.TimeUnit;

/**
 * 编码规则队列服务接口
 * 用于管理编码规则ID的并发访问，实现队列缓存机制
 *
 * @author system
 * @date 2025-01-17
 */
public interface NumberRuleQueueService {

    /**
     * 尝试获取编码规则锁（非阻塞）
     *
     * @param ruleId   编码规则ID
     * @param username 用户名
     * @param timeout  锁超时时间
     * @param timeUnit 时间单位
     * @return true-获取成功，false-需要排队
     */
    boolean tryAcquireRuleLock(Integer ruleId, String username, long timeout, TimeUnit timeUnit);

    /**
     * 等待并获取编码规则锁（阻塞等待）
     *
     * @param ruleId      编码规则ID
     * @param maxWaitTime 最大等待时间
     * @param timeUnit    时间单位
     * @param progressKey 进度key，用于更新等待状态
     * @return true-获取成功，false-等待超时
     */
    boolean waitAndAcquireRuleLock(Integer ruleId, long maxWaitTime, TimeUnit timeUnit, String progressKey);

    /**
     * 释放编码规则锁
     *
     * @param ruleId 编码规则ID
     */
    void releaseRuleLock(Integer ruleId);

    /**
     * 检查编码规则是否被占用
     *
     * @param ruleId 编码规则ID
     * @return true-被占用，false-可用
     */
    boolean isRuleInUse(Integer ruleId);

    /**
     * 获取当前使用编码规则的用户
     *
     * @param ruleId 编码规则ID
     * @return 用户名，如果没有被占用则返回null
     */
    String getCurrentUser(Integer ruleId);

    /**
     * 更新编码规则队列进度
     *
     * @param ruleId   编码规则ID
     * @param username 用户名
     * @param message  进度消息
     */
    void updateQueueProgress(Integer ruleId, String username, String message);

    /**
     * 获取队列进度信息
     *
     * @param ruleId   编码规则ID
     * @param username 用户名
     * @return 进度信息
     */
    String getQueueProgress(Integer ruleId, String username);

    /**
     * 清理过期的锁和进度信息
     */
    void cleanExpiredLocks();
}
