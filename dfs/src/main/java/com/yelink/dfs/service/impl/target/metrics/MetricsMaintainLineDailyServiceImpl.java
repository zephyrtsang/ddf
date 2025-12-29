package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsMaintainLineDailyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsMaintainLineDailyMapper;
import com.yelink.dfs.service.target.metrics.MetricsMaintainLineDailyService;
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
public class MetricsMaintainLineDailyServiceImpl extends ServiceImpl<MetricsMaintainLineDailyMapper, MetricsMaintainLineDailyEntity> implements MetricsMaintainLineDailyService {

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsMaintainLineDailyEntity> results) {
        Map<String, MetricsMaintainLineDailyEntity> resultMap = results.stream().collect(Collectors.toMap(MetricsMaintainLineDailyEntity::getUniCode, Function.identity()));
        List<MetricsMaintainLineDailyEntity> oldResults = this.lambdaQuery()
                .in(MetricsMaintainLineDailyEntity::getUniCode, resultMap.keySet())
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            oldResults.forEach(oldResult -> {
                MetricsMaintainLineDailyEntity newResult = resultMap.get(oldResult.getUniCode());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            });
        }
        saveOrUpdateBatch(results);
    }
}
