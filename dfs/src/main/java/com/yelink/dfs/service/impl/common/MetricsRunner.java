package com.yelink.dfs.service.impl.common;

import com.yelink.dfs.mapper.common.MetricsMapper;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * @author idea
 */
@Component
public class MetricsRunner implements ApplicationRunner {

    @Resource
    private MetricsMapper metricsMapper;
    @Override
    public void run(ApplicationArguments args) {
        metricsMapper.refreshView();
    }
}
