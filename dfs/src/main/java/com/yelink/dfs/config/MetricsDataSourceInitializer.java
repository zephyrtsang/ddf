package com.yelink.dfs.config;

import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import com.baomidou.dynamic.datasource.ds.ItemDataSource;
import com.yelink.dfs.constant.DsName;
import com.zaxxer.hikari.HikariDataSource;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.Map;

@Slf4j
@Component
public class MetricsDataSourceInitializer implements BeanPostProcessor {

    private final MeterRegistry meterRegistry;

    public MetricsDataSourceInitializer(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    @Resource
    private DataSource dataSource;

    /**
     * 将metrics库注册到普鲁米修斯
     */
    @PostConstruct
    public void loadMetricsRegistry() {
        DynamicRoutingDataSource routingDataSource = (DynamicRoutingDataSource) dataSource;
        Map<String, DataSource> dataSourceMap = routingDataSource.getDataSources();
        DataSource targetDs = dataSourceMap.get(DsName.METRICS);
        DataSource realDataSource = ((ItemDataSource) targetDs).getRealDataSource();
        if (realDataSource instanceof HikariDataSource) {
            ((HikariDataSource) realDataSource).setMetricRegistry(meterRegistry);
        }
    }
}