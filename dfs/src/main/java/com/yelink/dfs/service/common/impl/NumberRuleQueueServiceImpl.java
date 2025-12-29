package com.yelink.dfs.service.common.impl;

import com.alibaba.fastjson.JSON;
import com.yelink.dfs.service.common.NumberRuleQueueService;
import com.yelink.dfscommon.constant.RedisKeyPrefix;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 编码规则队列服务实现类
 * 使用Redis实现编码规则ID的并发访问控制和队列管理
 *
 * @author system
 * @date 2025-01-17
 */
@Slf4j
@Service
public class NumberRuleQueueServiceImpl implements NumberRuleQueueService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 默认锁超时时间（分钟）
     */
    private static final long DEFAULT_LOCK_TIMEOUT = 10;

    @Override
    public boolean tryAcquireRuleLock(Integer ruleId, String username, long timeout, TimeUnit timeUnit) {
        String lockKey = RedisKeyPrefix.NUMBER_RULE_QUEUE_LOCK + ruleId;

        try {
            // 尝试获取锁
            Boolean lockAcquired = redisTemplate.opsForValue().setIfAbsent(lockKey, username, timeout, timeUnit);

            if (lockAcquired != null && lockAcquired) {
                log.info("用户 {} 成功获取编码规则 {} 的锁", username, ruleId);
                return true;
            } else {
                String currentUser = getCurrentUser(ruleId);
                log.info("编码规则 {} 正在被用户 {} 使用，用户 {} 需要排队等待", ruleId, currentUser, username);

                // 更新排队进度
                updateQueueProgress(ruleId, username, "正在排队下推...请等待");
                return false;
            }
        } catch (Exception e) {
            log.error("获取编码规则 {} 锁时发生异常", ruleId, e);
            return false;
        }
    }

    @Override
    public boolean waitAndAcquireRuleLock(Integer ruleId, long maxWaitTime, TimeUnit timeUnit, String progressKey) {
        if (ruleId == null) {
            return false;
        }

        String lockKey = RedisKeyPrefix.NUMBER_RULE_QUEUE_LOCK + ruleId;
        long maxWaitMillis = timeUnit.toMillis(maxWaitTime);
        long startTime = System.currentTimeMillis();
        long checkInterval = 1000; // 每1秒检查一次
        String lockValue = "LOCK_" + System.currentTimeMillis(); // 使用时间戳作为锁值

        try {
            while (System.currentTimeMillis() - startTime < maxWaitMillis) {
                // 尝试获取锁
                Boolean lockAcquired = redisTemplate.opsForValue().setIfAbsent(lockKey, lockValue, maxWaitTime, timeUnit);

                if (lockAcquired != null && lockAcquired) {
                    log.info("等待后成功获取编码规则 {} 的锁", ruleId);
                    return true;
                }

                String message = "编码规则正在被占用，排队等待中...";
                // 构建进度信息
                ImportProgressDTO progressDTO = ImportProgressDTO.builder()
                        .progress(0.0)
                        .executionDescription(message)
                        .executionStatus(false) // 仍在等待中
                        .build();
                redisTemplate.opsForValue().set(progressKey, JSON.toJSONString(progressDTO), 1, TimeUnit.HOURS);

                long elapsedSeconds = (System.currentTimeMillis() - startTime) / 1000;
                log.debug("等待编码规则 {} 释放，已等待{}秒", ruleId, elapsedSeconds);

                // 等待一段时间后再次尝试
                Thread.sleep(checkInterval);
            }

            // 等待超时
            log.warn("等待编码规则 {} 超时，等待时间{}秒", ruleId, maxWaitTime);
            return false;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("等待编码规则 {} 时被中断", ruleId);
            return false;
        } catch (Exception e) {
            log.error("等待编码规则 {} 时发生异常", ruleId, e);
            return false;
        }
    }

    @Override
    public void releaseRuleLock(Integer ruleId) {
        if (ruleId == null) {
            return;
        }

        String lockKey = RedisKeyPrefix.NUMBER_RULE_QUEUE_LOCK + ruleId;
        try {
            // 直接释放锁
            redisTemplate.delete(lockKey);
            log.info("释放了编码规则 {} 的锁", ruleId);
        } catch (Exception e) {
            log.error("释放编码规则 {} 锁时发生异常", ruleId, e);
        }
    }

    @Override
    public boolean isRuleInUse(Integer ruleId) {
        if (ruleId == null) {
            return false;
        }

        String lockKey = RedisKeyPrefix.NUMBER_RULE_QUEUE_LOCK + ruleId;
        return Boolean.TRUE.equals(redisTemplate.hasKey(lockKey));
    }

    @Override
    public String getCurrentUser(Integer ruleId) {
        if (ruleId == null) {
            return null;
        }

        String lockKey = RedisKeyPrefix.NUMBER_RULE_QUEUE_LOCK + ruleId;
        Object user = redisTemplate.opsForValue().get(lockKey);
        return user != null ? user.toString() : null;
    }

    @Override
    public void updateQueueProgress(Integer ruleId, String username, String message) {
        if (ruleId == null || !StringUtils.hasText(username)) {
            return;
        }

        String progressKey = RedisKeyPrefix.NUMBER_RULE_QUEUE_PROGRESS + ruleId + "_" + username;
        
        try {
            // 设置进度信息，过期时间为30min
            redisTemplate.opsForValue().set(progressKey, message, 30, TimeUnit.MINUTES);
            log.debug("更新编码规则 {} 用户 {} 的队列进度: {}", ruleId, username, message);
        } catch (Exception e) {
            log.error("更新编码规则 {} 队列进度时发生异常", ruleId, e);
        }
    }

    @Override
    public String getQueueProgress(Integer ruleId, String username) {
        if (ruleId == null || !StringUtils.hasText(username)) {
            return null;
        }

        String progressKey = RedisKeyPrefix.NUMBER_RULE_QUEUE_PROGRESS + ruleId + "_" + username;
        Object progress = redisTemplate.opsForValue().get(progressKey);
        return progress != null ? progress.toString() : null;
    }

    @Override
    public void cleanExpiredLocks() {
        try {
            // 获取所有编码规则锁的key
            Set<String> lockKeys = redisTemplate.keys(RedisKeyPrefix.NUMBER_RULE_QUEUE_LOCK + "*");
            if (lockKeys != null && !lockKeys.isEmpty()) {
                for (String lockKey : lockKeys) {
                    // 检查key是否过期，如果过期则删除
                    Long ttl = redisTemplate.getExpire(lockKey);
                    if (ttl != null && ttl <= 0) {
                        redisTemplate.delete(lockKey);
                        log.info("清理过期的编码规则锁: {}", lockKey);
                    }
                }
            }

            // 获取所有进度信息的key
            Set<String> progressKeys = redisTemplate.keys(RedisKeyPrefix.NUMBER_RULE_QUEUE_PROGRESS + "*");
            if (progressKeys != null && !progressKeys.isEmpty()) {
                for (String progressKey : progressKeys) {
                    // 检查key是否过期，如果过期则删除
                    Long ttl = redisTemplate.getExpire(progressKey);
                    if (ttl != null && ttl <= 0) {
                        redisTemplate.delete(progressKey);
                        log.info("清理过期的队列进度信息: {}", progressKey);
                    }
                }
            }
        } catch (Exception e) {
            log.error("清理过期锁时发生异常", e);
        }
    }
}
