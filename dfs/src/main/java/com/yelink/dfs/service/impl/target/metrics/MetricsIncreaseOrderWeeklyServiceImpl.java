package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsIncreaseOrderWeeklyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsIncreaseOrderWeeklyMapper;
import com.yelink.dfs.service.target.metrics.MetricsIncreaseOrderWeeklyService;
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
public class MetricsIncreaseOrderWeeklyServiceImpl extends ServiceImpl<MetricsIncreaseOrderWeeklyMapper, MetricsIncreaseOrderWeeklyEntity> implements MetricsIncreaseOrderWeeklyService{

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsIncreaseOrderWeeklyEntity> results) {
        Map<String, MetricsIncreaseOrderWeeklyEntity> resultMap = results.stream().collect(Collectors.toMap(MetricsIncreaseOrderWeeklyEntity::getUniCode, Function.identity()));
        List<MetricsIncreaseOrderWeeklyEntity> oldResults = this.lambdaQuery()
                .in(MetricsIncreaseOrderWeeklyEntity::getUniCode, resultMap.keySet())
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            oldResults.forEach(oldResult -> {
                MetricsIncreaseOrderWeeklyEntity newResult = resultMap.get(oldResult.getUniCode());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            });
        }
        saveOrUpdateBatch(results);
    }
}
