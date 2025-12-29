package com.yelink.dfscommon.common.unit.config;

import com.yelink.dfscommon.common.unit.service.DefaultUnitServiceImpl;
import com.yelink.dfscommon.common.unit.constant.UnitConstant;
import com.yelink.dfscommon.common.unit.service.UnitService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author idea
 */
@Configuration
public class UnitConfig {

    @Bean((UnitConstant.SERVER_NAME))
    @ConditionalOnMissingBean
    public UnitService getBean() {
        return new DefaultUnitServiceImpl();
    }
}
