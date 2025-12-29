package com.yelink.dfs.config;

import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfscommon.constant.dfs.config.ConfigConstant;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.stream.Stream;

/**
 * @Description: redis 刷新的配置
 * @Author: shiqidi
 */
@Data
@Component
@AllArgsConstructor
public class RedisRefreshConfig implements CommandLineRunner {
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public void run(String... args) {
        // 固定的
        Stream.of(
                RedisKeyPrefix.getDefaultCapacityKey(),
                RedisKeyPrefix.getBusinessConfigKey(ConfigConstant.IOT_DATA_SAVE)
        ).forEach(e -> redisTemplate.delete(e));

        // 通配的
        Stream.of(
                redisTemplate.keys(RedisKeyPrefix.INSTANCE_TREE + "*"),
                redisTemplate.keys(RedisKeyPrefix.SCANNER_PRODUCT_FLOW_CODE + "*"),
                redisTemplate.keys(RedisKeyPrefix.SCANNER_FACILITIES + "*"),
                redisTemplate.keys(RedisKeyPrefix.SCANNER_CRAFT_PROCEDURE + "*"),
                redisTemplate.keys(RedisKeyPrefix.SCANNER_PROCEDURE_CONTROLLER_CONFIG + "*"),
                redisTemplate.keys(RedisKeyPrefix.SCANNER_RELEVANCE_CODES + "*"),
                redisTemplate.keys(RedisKeyPrefix.SCANNER_WORK_ORDER + "*"),
                redisTemplate.keys(RedisKeyPrefix.SCANNER_LAST_PROCEDURES + "*"),
                redisTemplate.keys(RedisKeyPrefix.SCANNER_KEY_PROCEDURE + "*")
        ).forEach(e -> redisTemplate.delete(e));
    }
}
