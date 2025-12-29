package com.yelink.dfs.metrics.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * metrics中需要扫的mapper包
 * @author idea
 */
@MapperScan(basePackages = "com.yelink.dfs.metrics.mapper")
@Configuration
public class DfsMetricsConfig {
}
