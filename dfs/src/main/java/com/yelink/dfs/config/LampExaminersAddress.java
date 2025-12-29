package com.yelink.dfs.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @Description: 灯检指标地址
 * @Author: zhuangwq
 * @Date: 2021/6/9
 */
@Data
@Component
@Configuration
@PropertySource(value = {"classpath:/sensor/lampExaminers.properties"}, encoding = "utf-8")
@ConfigurationProperties(prefix = "lamp")
public class LampExaminersAddress {
    private Map<String, String> mapping;
    private Map<String, String> alarm;

}
