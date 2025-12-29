package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsMaterialTraceDailyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsMaterialTraceDailyMapper;
import com.yelink.dfs.service.target.metrics.MetricsMaterialTraceDailyService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 物料追踪
 * @author shiqidi
 */
@Service
@AllArgsConstructor
public class MetricsMaterialTraceDailyServiceImpl extends ServiceImpl<MetricsMaterialTraceDailyMapper, MetricsMaterialTraceDailyEntity> implements MetricsMaterialTraceDailyService {

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsMaterialTraceDailyEntity> results) {
        Map<String, MetricsMaterialTraceDailyEntity> resultMap = results.stream().collect(Collectors.toMap(MetricsMaterialTraceDailyEntity::getUniCode, Function.identity()));
        List<MetricsMaterialTraceDailyEntity> oldResults = this.lambdaQuery()
                .in(MetricsMaterialTraceDailyEntity::getUniCode, resultMap.keySet())
                .list();
        if (CollUtil.isNotEmpty(oldResults)) {
            oldResults.forEach(oldResult -> {
                MetricsMaterialTraceDailyEntity newResult = resultMap.get(oldResult.getUniCode());
                if (newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            });
        }
        saveOrUpdateBatch(results);
    }
}
