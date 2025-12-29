package com.yelink.dfs.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * 视频appId配置类
 * @Author: shuang
 * @Date: 2022/01/20
 */

@Configuration
@Getter
public class VideoConfig {

    /**
     * AccessKey信息
     */
    @Value(value = "${video.accessKey}")
    private String accessKey;
    @Value(value = "${video.accessKeySecret}")
    private String accessKeySecret;
    public final static String CHARSET_UTF8 = "utf8";

}