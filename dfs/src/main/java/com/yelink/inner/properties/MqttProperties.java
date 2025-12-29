package com.yelink.inner.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @description: mqtt链接配置加载
 * @author: shuang
 * @time: 2020/6/8
 */
@Data
@ConfigurationProperties(prefix = "mqtt")
@Configuration
public class MqttProperties {

    /**
     * 主机地址
     */
    public String host;

    /**
     * 端口
     */
    public String port;

    /**
     * 用户名
     */
    public String username;

    /**
     * 密码
     */
    public String password;

    /**
     * 客户端id
     */
    public String clientId;

    /**
     * 订阅的topic
     */
    public String topic;

    /**
     * topic对应的消息通道
     */
    public int moteQos;
}
