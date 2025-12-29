package com.yelink.dfs.config;

import com.yelink.dfs.service.impl.order.WorkOrderServiceImpl;
import com.yelink.dfs.service.order.WorkOrderService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 默认业务实现配置类
 *
 * @author xiong
 * @Date 2021/12/24 15:03
 */
@Configuration
public class DefaultImplConfig {
    /**
     * 判断扩展实现类是否加载，如果扩展实现类不加载则加载此默认实现
     *
     * @return
     */
    @Bean
    @ConditionalOnMissingBean(WorkOrderService.class)
    public WorkOrderService workOrderService() {
        return new WorkOrderServiceImpl();
    }

/*    @Bean
    @ConditionalOnMissingBean(AlarmService.class)
    public AlarmService alarmService() {
        return new AlarmServiceImpl();
    }*/

/*    @Bean
    @ConditionalOnMissingBean(ProductionLineService.class)
    public ProductionLineService productionLineService() {
        return new ProductionLineServiceImpl();
    }*/

    /*@Bean
    @ConditionalOnMissingBean(WorkOrderInputFinishCountService.class)
    public WorkOrderInputFinishCountService workOrderFinishCountService() {
        return new WorkOrderInputFinishCountServiceImpl();
    }*/

/*    @Bean(name = Constant.REPORT_LINE + Constant.MCA_SERVICE)
    @ConditionalOnMissingBean(name = Constant.REPORT_LINE + Constant.MCA_SERVICE)
    public ReportLineMcaServiceImpl reportLineMcaServiceImpl() {
        return new ReportLineMcaServiceImpl();
    }*/

/*    @Bean(name = Constant.UNQUALIFIED_LINE + Constant.MCA_SERVICE)
    @ConditionalOnMissingBean(name = Constant.UNQUALIFIED_LINE + Constant.MCA_SERVICE)
    public UnqualifiedLineMcaServiceImpl unqualifiedLineMcaServiceImpl() {
        return new UnqualifiedLineMcaServiceImpl();
    }*/

    /*@Bean(name = Constant.INPUT_RECORD + Constant.MCA_SERVICE)
    @ConditionalOnMissingBean(name = Constant.INPUT_RECORD + Constant.MCA_SERVICE)
    public InputMcaServiceImpl inputMcaServiceImpl() {
        return new InputMcaServiceImpl();
    }*/

}
