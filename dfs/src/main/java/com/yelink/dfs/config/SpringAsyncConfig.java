package com.yelink.dfs.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * @Description: 支持异步
 * @Author: zengzhengfu
 * @Date: 2020/12/16
 */
@Configuration
@EnableAsync(proxyTargetClass = true)
public class SpringAsyncConfig {

}
