package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsMaintainMonthlyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsMaintainMonthlyMapper;
import com.yelink.dfs.service.target.metrics.MetricsMaintainMonthlyService;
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
public class MetricsMaintainMonthlyServiceImpl extends ServiceImpl<MetricsMaintainMonthlyMapper, MetricsMaintainMonthlyEntity> implements MetricsMaintainMonthlyService {

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsMaintainMonthlyEntity> results) {
        Map<String, MetricsMaintainMonthlyEntity> resultMap = results.stream().collect(Collectors.toMap(MetricsMaintainMonthlyEntity::getUniCode, Function.identity()));
        List<MetricsMaintainMonthlyEntity> oldResults = this.lambdaQuery()
                .in(MetricsMaintainMonthlyEntity::getUniCode, resultMap.keySet())
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            oldResults.forEach(oldResult -> {
                MetricsMaintainMonthlyEntity newResult = resultMap.get(oldResult.getUniCode());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            });
        }
        saveOrUpdateBatch(results);
    }
}
