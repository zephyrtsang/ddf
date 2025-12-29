package com.yelink.dfs.config.filter;

import com.yelink.dfs.config.DataMigrationRunner;
import com.yelink.dfs.service.common.OperationLogService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.keycloak.IAuthService;
import jakarta.servlet.Filter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author idea
 */
@Configuration
public class DfsFilterConfig {

    @Bean
    public FilterRegistrationBean<Filter> loginFilter(OperationLogService operationLogService, WorkPropertise workPropertise, IAuthService iAuthService) {
        FilterRegistrationBean<Filter> bean = new FilterRegistrationBean<>();
        bean.setFilter(new LoginFilter(operationLogService, workPropertise, iAuthService));
        bean.addUrlPatterns("/oauth/token");
        // 这个顺序需要在 EnvFilter 之后
        bean.setOrder(2);
        return bean;
    }

    @Bean
    public FilterRegistrationBean<DataMigrationRunner> requestBlockingFilter(DataMigrationRunner blockFilter) {
        FilterRegistrationBean<DataMigrationRunner> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(blockFilter);
        // 拦截所有请求
        registrationBean.addUrlPatterns("/*");
        // 设置最高优先级，确保最先执行
        registrationBean.setOrder(Integer.MIN_VALUE);
        return registrationBean;
    }

}
