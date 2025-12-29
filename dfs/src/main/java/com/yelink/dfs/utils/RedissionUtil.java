package com.yelink.dfs.utils;

import com.yelink.dfs.service.impl.common.WorkPropertise;
import jakarta.annotation.Resource;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Component
public class RedissionUtil {

    @Resource
    private WorkPropertise workPropertise;

    @Configuration
    public class RedissonConfig {
        @Bean
        public RedissonClient redissonClient() {
            String redisHost = workPropertise.getRedisHost();
            String redisPort = workPropertise.getRedisPort();
            Config config = new Config();
            config.useSingleServer()
                    .setAddress("redis://" + redisHost + ":" + redisPort);
            RedissonClient redisson = Redisson.create(config);
            return redisson;
        }
    }
}
