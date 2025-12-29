package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsDeviceConsumptionDailyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsDeviceConsumptionDailyMapper;
import com.yelink.dfs.service.target.metrics.MetricsDeviceConsumptionDailyService;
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
public class MetricsDeviceConsumptionDailyServiceImpl extends ServiceImpl<MetricsDeviceConsumptionDailyMapper, MetricsDeviceConsumptionDailyEntity> implements MetricsDeviceConsumptionDailyService {

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsDeviceConsumptionDailyEntity> results) {
        Map<String, MetricsDeviceConsumptionDailyEntity> resultMap = results.stream().collect(Collectors.toMap(MetricsDeviceConsumptionDailyEntity::getUniCode, Function.identity()));
        List<MetricsDeviceConsumptionDailyEntity> oldResults = this.lambdaQuery()
                .in(MetricsDeviceConsumptionDailyEntity::getUniCode, resultMap.keySet())
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            oldResults.forEach(oldResult -> {
                MetricsDeviceConsumptionDailyEntity newResult = resultMap.get(oldResult.getUniCode());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            });
        }
        saveOrUpdateBatch(results);
    }
}
