package com.yelink;

import com.asyncexcel.springboot.EnableAsyncExcel;
import com.yelink.oplog.annotation.EnableOpLog;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * @author shuang
 */
@SpringBootApplication
@EnableCaching
@EnableScheduling
@EnableTransactionManagement
@MapperScan({"com.yelink.dfs.mapper", "com.yelink.dfscommon.mapper", "com.asyncexcel.springboot.context.mapper"})
@ServletComponentScan
@EnableRetry
//@NacosPropertySource(dataId = "dfs", autoRefreshed = true)
@EnableDiscoveryClient
@EnableAsyncExcel
@EnableFeignClients(basePackages = {"com.yelink.dfscommon.api","com.yelink.dfs.manager","com.yelink.inner.manager","com.yelink.oplog.api"})
@EnableOpLog
public class DfsApplication {

    public static void main(String[] args) {
        SpringApplication.run(DfsApplication.class, args);
    }

}
