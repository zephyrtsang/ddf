package com.yelink.dfs.service.impl.target.metrics.method.exception;

import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsExceptionClassifyDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsExceptionClassifyMonthlyEntity;
import com.yelink.dfs.service.target.metrics.MetricsExceptionClassifyMonthlyService;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 异常管理: 每月
 * @author shiqidi
 */
@Slf4j
@Service("exceptionClassifyMonthly")
public class ExceptionClassifyMonthlyImpl extends ExceptionClassifyDailyImpl {

    @Resource
    private MetricsExceptionClassifyMonthlyService metricsExceptionClassifyMonthlyService;
    @Override
    public void deal(TargetModelEntity targetModel) {
        List<MetricsExceptionClassifyDailyEntity> originResults = this.dealData(this.getMonthlyVO());
        // 表结构完全一样的，直接转
        List<MetricsExceptionClassifyMonthlyEntity> results = JacksonUtil.convertArray(originResults, MetricsExceptionClassifyMonthlyEntity.class);
        if(!results.isEmpty()) {
            metricsExceptionClassifyMonthlyService.saveOrUpdateBatchByUnique(results);
            targetAlarmService.triggerAlarmInner(targetModel, results);
        }
    }
}
