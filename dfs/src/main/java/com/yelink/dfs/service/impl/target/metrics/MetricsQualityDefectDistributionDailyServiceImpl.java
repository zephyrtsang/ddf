package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsQualityDefectDistributionDailyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsQualityDefectDistributionDailyMapper;
import com.yelink.dfs.service.target.metrics.MetricsQualityDefectDistributionDailyService;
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
 * @author shiqidi
 */
@Service
@AllArgsConstructor
public class MetricsQualityDefectDistributionDailyServiceImpl extends ServiceImpl<MetricsQualityDefectDistributionDailyMapper, MetricsQualityDefectDistributionDailyEntity> implements MetricsQualityDefectDistributionDailyService {

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsQualityDefectDistributionDailyEntity> results, Date recordDate) {
        Map<Double, MetricsQualityDefectDistributionDailyEntity> resultMap = results.stream().collect(Collectors.toMap(MetricsQualityDefectDistributionDailyEntity::getUnqualifiedItemCount, Function.identity()));
        List<MetricsQualityDefectDistributionDailyEntity> oldResults = this.lambdaQuery()
                .in(MetricsQualityDefectDistributionDailyEntity::getUnqualifiedItemCount, resultMap.keySet())
                .eq(MetricsQualityDefectDistributionDailyEntity::getRecordDate, recordDate)
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            oldResults.forEach(oldResult -> {
                MetricsQualityDefectDistributionDailyEntity newResult = resultMap.get(oldResult.getUnqualifiedItemCount());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            });
        }
        saveOrUpdateBatch(results);
    }
}
