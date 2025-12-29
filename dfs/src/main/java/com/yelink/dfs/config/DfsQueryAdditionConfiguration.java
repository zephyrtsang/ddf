package com.yelink.dfs.config;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.addition.QueryAdditionInfo;
import com.yelink.filter.addition.QueryAdditionRegistry;
import com.yelink.filter.addition.annotation.QueryAdditionConfigurator;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DFS模块Query Addition配置器
 * 注册DFS模块各种模型类型支持的query addition
 *
 * @author cwp
 * @date 2025/8/23
 */
@QueryAdditionConfigurator(value = "DFSQueryAdditionConfig", description = "DFS模块Query Addition配置")
@Slf4j
@RequiredArgsConstructor
public class DfsQueryAdditionConfiguration {
    
    private final QueryAdditionRegistry queryAdditionRegistry;
    
    /**
     * Addition配置定义 - 可以考虑后续移到配置文件或数据库
     */
    private static final Map<String, List<QueryAdditionInfo>> MODEL_ADDITION_CONFIGS = new HashMap<>();
    
    static {
        // 生产工单additions配置


    }
    
    @PostConstruct
    public void initializeAdditions() {
        log.info("开始初始化DFS模块Query Addition配置...");
        
        // 基于配置进行注册
        MODEL_ADDITION_CONFIGS.forEach(this::safeRegisterAdditions);
        
        log.info("DFS模块Query Addition配置初始化完成，共注册{}个模型", 
            queryAdditionRegistry.getAllModelNames().size());
    }
    
    /**
     * 安全注册additions，包含校验和日志
     */
    private void safeRegisterAdditions(String modelName, List<QueryAdditionInfo> additions) {
        if (CollectionUtils.isEmpty(additions)) {
            log.warn("模型 {} 的additions为空，跳过注册", modelName);
            return;
        }
        
        queryAdditionRegistry.registerAdditions(modelName, additions);
        log.debug("已为模型 {} 注册 {} 个additions: {}", modelName, additions.size(),
            additions.stream().map(QueryAdditionInfo::getKey).toArray());
    }
}