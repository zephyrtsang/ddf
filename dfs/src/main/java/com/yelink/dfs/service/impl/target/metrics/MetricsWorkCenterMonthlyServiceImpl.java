package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsWorkCenterMonthlyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsWorkCenterMonthlyMapper;
import com.yelink.dfs.service.target.metrics.MetricsWorkCenterMonthlyService;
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
public class MetricsWorkCenterMonthlyServiceImpl extends ServiceImpl<MetricsWorkCenterMonthlyMapper, MetricsWorkCenterMonthlyEntity> implements MetricsWorkCenterMonthlyService {

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsWorkCenterMonthlyEntity> results) {
        Map<String, MetricsWorkCenterMonthlyEntity> resultMap = results.stream().collect(Collectors.toMap(MetricsWorkCenterMonthlyEntity::getUniCode, Function.identity()));
        List<MetricsWorkCenterMonthlyEntity> oldResults = this.lambdaQuery()
                .in(MetricsWorkCenterMonthlyEntity::getUniCode, resultMap.keySet())
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            oldResults.forEach(oldResult -> {
                MetricsWorkCenterMonthlyEntity newResult = resultMap.get(oldResult.getUniCode());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            });
        }
        saveOrUpdateBatch(results);
    }
}
