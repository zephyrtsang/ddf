package com.yelink.dfs.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

@Slf4j
@Component
public class MongoDBInitializer {

    @Resource
    private MongoDBConfig mongoDBConfig;
    
    // 应用启动完成后异步初始化MongoDB连接
    @Order(1)
    @EventListener(ApplicationStartedEvent.class)
    public void initializeMongoDB() {
        log.info("应用启动完成，开始异步初始化MongoDB连接...");
        mongoDBConfig.initMongoDBConnection().whenComplete((success, ex) -> {
            if (success) {
                log.info("MongoDB异步初始化成功");
                // 可以在这里触发依赖MongoDB的后续操作
            } else {
                log.error("MongoDB异步初始化失败");
            }
        });
    }
}
