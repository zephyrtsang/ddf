package com.yelink.dfs.config;

import cn.hutool.extra.spring.SpringUtil;
import com.yelink.dfs.schedule.ScheduleTask;
import jakarta.annotation.Resource;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.LifecycleException;
import org.flywaydb.core.Flyway;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.io.IOException;

/**
 * springboot 启动完, 执行同步、异步脚本
 * <p> 这里与主flyway隔离了， 因此执行顺序可能会意想不到 </p>
 * <p> 禁止有ddl的操作, 尽量只用来做数据迁移 </p>
 *
 * @author idea
 */
@Slf4j
@Component
public class DataMigrationRunner implements Filter {
    private final Environment env;
    /**
     * 是否已执行过数据迁移
     */
    private static boolean INITIALIZED = false;

    public DataMigrationRunner(Environment env) {
        this.env = env;
    }

    public boolean isFlywayEnabled() {
        // 检查显式配置或默认值（默认为 true）
        return env.getProperty("flyway.enabled", Boolean.class, true);
    }

    @Resource
    private DataSource dataSource;
    @Resource
    private RedisTemplate redisTemplate;
    @Resource
    private KafkaListenerEndpointRegistry registry;


    @Bean
    public Flyway flyway(DataSource dataSource) {
        Flyway flyway = Flyway.configure()
                .dataSource(dataSource)
                .encoding("UTF-8")
                // 指定脚本目录
                .locations("classpath:db/migration/exploit", "classpath:db/migration/maintain", "classpath:com/yelink/dfs/migration")
                .sqlMigrationPrefix("V")
                .sqlMigrationSeparator("__")
                .sqlMigrationSuffixes(".sql")
                .validateOnMigrate(true)
                // 防止空库异常，必要时开启
                .baselineOnMigrate(true)
                .cleanDisabled(true)
                .outOfOrder(true)
                //不在事务中执行，因为存储过程部分不会回滚，处理会比较麻烦
                .executeInTransaction(false)
                .load();
        return flyway;
    }

    @Order(2)
    @EventListener(classes = ApplicationStartedEvent.class)
    public void runDataMigration(ApplicationStartedEvent event) throws LifecycleException {
        if (!isFlywayEnabled()) {
            INITIALIZED = true;
            log.info("启动定时任务");
            ScheduleTask.startTask();
            log.info("启动接收kafka消息");
            registry.start();
            return;
        }
//        String flywayInitKey = RedisKeyPrefix.FLYWAY_INIT_KEY;
//        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(flywayInitKey, "", 1, TimeUnit.HOURS);
//        if (lockStatus == null || !lockStatus) {
//            log.info("flyway脚本获取redis同步锁失败");
//            return;
//        }
        log.info("flyway脚本-执行开始");
        try {
            Flyway flyway = SpringUtil.getBean(Flyway.class);
            flyway.migrate();
        } catch (Exception e) {
            log.error("flyway脚本，执行异常，重启dfs", e);
//            redisTemplate.delete(flywayInitKey);
            String[] cmds = {"/bin/sh", "-c", "docker restart dfs"};
            try {
                Runtime.getRuntime().exec(cmds);
            } catch (IOException ex) {
                log.error("执行重启命令失败", ex);
            }
            System.exit(1);
        } finally {
//            redisTemplate.delete(flywayInitKey);
        }
        log.info("flyway脚本-执行结束");
        INITIALIZED = true;
        log.info("启动定时任务");
        ScheduleTask.startTask();
        log.info("启动接收kafka消息");
        registry.start();
    }

    @Async
    @EventListener(ApplicationReadyEvent.class)
    public void runAsyncDataMigration() {
        if (!isFlywayEnabled()) {
            return;
        }
        log.info("springboot启动后异步脚本-执行开始");
        try {
            Flyway flyway = Flyway.configure()
                    .dataSource(dataSource)
                    // 指定脚本目录
                    .locations("classpath:db/migration/script/post_start_async")
                    // 防止空库异常，必要时开启
                    .baselineOnMigrate(true)
                    .table("flyway_async_schema_history")
                    .load();
            flyway.migrate();
        } catch (Exception e) {
            log.error("springboot启动后异步脚本，执行异常", e);
        }
        log.info("springboot启动后异步脚本-执行结束");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        // 检查是否已完成初始化
        if (!INITIALIZED) {
            // 未完成初始化，返回503服务不可用
            HttpServletResponse httpResponse = (HttpServletResponse) response;
            httpResponse.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            httpResponse.getWriter().write("Service is initializing, please try again later.");
            return;
        }

        // 初始化完成，继续处理请求
        chain.doFilter(request, response);
    }
}