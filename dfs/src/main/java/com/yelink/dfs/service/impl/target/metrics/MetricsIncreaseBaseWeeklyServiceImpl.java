package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsIncreaseBaseWeeklyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsIncreaseBaseWeeklyMapper;
import com.yelink.dfs.service.target.metrics.MetricsIncreaseBaseWeeklyService;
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
public class MetricsIncreaseBaseWeeklyServiceImpl extends ServiceImpl<MetricsIncreaseBaseWeeklyMapper, MetricsIncreaseBaseWeeklyEntity> implements MetricsIncreaseBaseWeeklyService {

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsIncreaseBaseWeeklyEntity> results) {
        Map<String, MetricsIncreaseBaseWeeklyEntity> resultMap = results.stream().collect(Collectors.toMap(MetricsIncreaseBaseWeeklyEntity::getUniCode, Function.identity()));
        List<MetricsIncreaseBaseWeeklyEntity> oldResults = this.lambdaQuery()
                .in(MetricsIncreaseBaseWeeklyEntity::getUniCode, resultMap.keySet())
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            oldResults.forEach(oldResult -> {
                MetricsIncreaseBaseWeeklyEntity newResult = resultMap.get(oldResult.getUniCode());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            });
        }
        saveOrUpdateBatch(results);
    }
}
