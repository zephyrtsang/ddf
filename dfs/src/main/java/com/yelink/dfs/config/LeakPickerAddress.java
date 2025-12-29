package com.yelink.dfs.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @Description: 捡漏机指标地址
 * @Author: zhuangwq
 * @Date: 2021/7/1
 */
@Data
@Component
@Configuration
@PropertySource(value = {"classpath:/sensor/leakPicker.properties"}, encoding = "utf-8")
@ConfigurationProperties(prefix = "leak")
public class LeakPickerAddress {
    private Map<String, String> mapping;
    private Map<String, String> alarm;

}
