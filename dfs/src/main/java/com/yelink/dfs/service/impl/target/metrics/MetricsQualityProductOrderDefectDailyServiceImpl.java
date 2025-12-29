package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsQualityProductOrderDefectDailyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsQualityProductOrderDefectDailyMapper;
import com.yelink.dfs.service.target.metrics.MetricsQualityProductOrderDefectDailyService;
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
public class MetricsQualityProductOrderDefectDailyServiceImpl extends ServiceImpl<MetricsQualityProductOrderDefectDailyMapper, MetricsQualityProductOrderDefectDailyEntity> implements MetricsQualityProductOrderDefectDailyService {


    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsQualityProductOrderDefectDailyEntity> results) {
        Map<String, MetricsQualityProductOrderDefectDailyEntity> resultMap = results.stream().collect(Collectors.toMap(MetricsQualityProductOrderDefectDailyEntity::getUniCode, Function.identity()));
        List<MetricsQualityProductOrderDefectDailyEntity> oldResults = this.lambdaQuery()
                .in(MetricsQualityProductOrderDefectDailyEntity::getUniCode, resultMap.keySet())
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            oldResults.forEach(oldResult -> {
                MetricsQualityProductOrderDefectDailyEntity newResult = resultMap.get(oldResult.getUniCode());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            });
        }
        saveOrUpdateBatch(results);
    }

}
