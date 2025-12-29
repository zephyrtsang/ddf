package com.yelink.dfscommon.common.config;

import com.yelink.dfscommon.common.GlobalExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author sunwu
 * @Date 2022/11/17 11:45
 */
@Configuration
public class SpringAutoConfig {
    /**
     * 全局异常处理类
     */
    @Bean
    public GlobalExceptionHandler globalExceptionHandler() {
        return new GlobalExceptionHandler();
    }
}
