package com.yelink.dfs.service.impl.target.sys;

import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.event.PerMinute;
import com.yelink.dfs.event.listener.PerMinuteListener;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/1/23
 */
@Slf4j
@Service(MethodConst.DB_CONNECTION_DETECT)
public class DataBaseConnectionDetectImpl implements PerMinuteListener {

    private int i = 0;
    private int max = 5;

    @Value("${spring.datasource.dynamic.datasource.master.url}")
    private String url;
    @Value("${spring.datasource.dynamic.datasource.master.username}")
    private String username;
    @Value("${spring.datasource.dynamic.datasource.master.password}")
    private String password;
    @Resource
    ProductionLineService lineService;

    public void deal() {
        Connection connection = null;
        try {
            // 尝试建立数据库连接
            connection = DriverManager.getConnection(url, username, password);
            i = 0;
        } catch (SQLException e) {
            i++;
            log.info("已连续" + i + "次连接数据库失败");
            if (i == max) {
                log.info("正在重启dfs");
                String[] cmds = {"/bin/sh", "-c", "docker restart dfs"};
                try {
                    Runtime.getRuntime().exec(cmds);
                } catch (IOException ex) {
                    log.error("执行重启命令失败", ex);
                }
            }
        } finally {
            try {
                if (connection != null) {
                    connection.close();
                }
            } catch (SQLException e) {
                log.error("", e);
            }
        }
    }

    private void checkByApplication() {
        try {
            lineService.lambdaQuery().select(ProductionLineEntity::getProductionLineId).last(Constant.LIMIT_ONE).list();
        } catch (Exception e) {
            log.error("应用无法连接数据库，正在重启dfs:", e);
            String[] cmds = {"/bin/sh", "-c", "docker restart dfs"};
            try {
                Runtime.getRuntime().exec(cmds);
            } catch (IOException ex) {
                log.error("执行重启命令失败", ex);
            }
        }
    }

    @PostConstruct
    public void run() throws Exception {
        deal();
        while (i > 0) {
            Thread.sleep(60000);
            deal();
        }
    }

    @Override
    public void perMinuteTrigger(PerMinute event) {
        deal();
        checkByApplication();
    }
}
