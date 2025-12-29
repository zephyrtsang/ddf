package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsSaleOrderSummaryDailyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsSaleOrderSummaryDailyMapper;
import com.yelink.dfs.service.target.metrics.MetricsSaleOrderSummaryDailyService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 销售订单-汇总每日统计 Service实现类
 * @author shiqidi
 */
@Service
@AllArgsConstructor
public class MetricsSaleOrderSummaryDailyServiceImpl extends ServiceImpl<MetricsSaleOrderSummaryDailyMapper, MetricsSaleOrderSummaryDailyEntity> implements MetricsSaleOrderSummaryDailyService {

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public void saveOrUpdateBatchByUnique(List<MetricsSaleOrderSummaryDailyEntity> results) {
        Map<Date, MetricsSaleOrderSummaryDailyEntity> resultMap = results.stream().collect(Collectors.toMap(MetricsSaleOrderSummaryDailyEntity::getRecordDate, Function.identity()));
        List<MetricsSaleOrderSummaryDailyEntity> oldResults = this.lambdaQuery()
                .in(MetricsSaleOrderSummaryDailyEntity::getRecordDate, resultMap.keySet())
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            oldResults.forEach(oldResult -> {
                MetricsSaleOrderSummaryDailyEntity newResult = resultMap.get(oldResult.getRecordDate());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            });
        }
        saveOrUpdateBatch(results);
    }
} 