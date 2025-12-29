package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderSummaryMonthlyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsWorkOrderSummaryMonthlyMapper;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrderSummaryMonthlyService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author shiqidi
 */
@Service
@AllArgsConstructor
public class MetricsWorkOrderSummaryMonthlyServiceImpl extends ServiceImpl<MetricsWorkOrderSummaryMonthlyMapper, MetricsWorkOrderSummaryMonthlyEntity> implements MetricsWorkOrderSummaryMonthlyService {

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsWorkOrderSummaryMonthlyEntity> results) {
        Map<String, MetricsWorkOrderSummaryMonthlyEntity> resultMap = results.stream().collect(Collectors.toMap(MetricsWorkOrderSummaryMonthlyEntity::getUniCode, Function.identity()));
        List<MetricsWorkOrderSummaryMonthlyEntity> oldResults = this.lambdaQuery()
                .in(MetricsWorkOrderSummaryMonthlyEntity::getUniCode, resultMap.keySet())
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            oldResults.forEach(oldResult -> {
                MetricsWorkOrderSummaryMonthlyEntity newResult = resultMap.get(oldResult.getUniCode());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            });
        }
        saveOrUpdateBatch(results);
    }
}
