package com.yelink.dfs.migration;

import com.yelink.dfs.entity.target.metrics.MetricsSaleOrderSummaryMonthlyEntity;
import com.yelink.dfs.service.target.metrics.MetricsSaleOrderSummaryMonthlyService;
import com.yelink.dfs.utils.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.List;


/**
 * 销售月度汇总表 赋值 uni_code
 *
 * @author ideanü
 */
@Slf4j
public class V3_25_1_100__JavaMigration extends BaseJavaMigration {

    @Override
    public void migrate(Context context) {
        try {
            log.info("销售月度汇总表 赋值 uni_code 开始");
            // 迁移数据
            setUniCode();
            log.info("销售月度汇总表 赋值 uni_code 完成");
        } catch (Exception e) {
            log.error("销售月度汇总表 赋值 uni_code 失败", e);
        }
    }

    /**
     * 销售月度汇总表 赋值 uni_code
     */
    private void setUniCode() {
        MetricsSaleOrderSummaryMonthlyService metricsSaleOrderSummaryMonthlyService = SpringUtil.getBean(MetricsSaleOrderSummaryMonthlyService.class);
        List<MetricsSaleOrderSummaryMonthlyEntity> saleOrderSummaryMonthlyEntities = metricsSaleOrderSummaryMonthlyService.list();
        saleOrderSummaryMonthlyEntities.forEach(saleOrderSummaryMonthly -> saleOrderSummaryMonthly.setUniCode(saleOrderSummaryMonthly.getUniCode()));
        metricsSaleOrderSummaryMonthlyService.saveOrUpdateBatch(saleOrderSummaryMonthlyEntities);
    }

}

