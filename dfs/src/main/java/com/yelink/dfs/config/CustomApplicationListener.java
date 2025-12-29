package com.yelink.dfs.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringApplicationRunListener;
import org.springframework.context.ConfigurableApplicationContext;

import java.io.IOException;

/**
 * @Description: spring启动监听器，启动失败则重启调用docker命令重启
 * @Author: zengzhengfu
 * @Date: 2024/5/21
 */
@Slf4j
public class CustomApplicationListener implements SpringApplicationRunListener {


    public CustomApplicationListener(SpringApplication application, String[] args) {
        super();
    }

    @Override
    public void failed(ConfigurableApplicationContext context, Throwable exception) {
        log.error("应用启动失败:", exception);
        log.info("正在重启dfs");
        String[] cmds = {"/bin/sh", "-c", "docker restart dfs"};
        try {
            Runtime.getRuntime().exec(cmds);
        } catch (IOException ex) {
            log.error("执行重启命令失败", ex);
        }
    }

}
