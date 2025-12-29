package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsExceptionClassifyDailyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsExceptionClassifyDailyMapper;
import com.yelink.dfs.service.target.metrics.MetricsExceptionClassifyDailyService;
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
public class MetricsExceptionClassifyDailyServiceImpl extends ServiceImpl<MetricsExceptionClassifyDailyMapper, MetricsExceptionClassifyDailyEntity> implements MetricsExceptionClassifyDailyService {

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsExceptionClassifyDailyEntity> results) {
        Map<String, MetricsExceptionClassifyDailyEntity> resultMap = results.stream().collect(Collectors.toMap(MetricsExceptionClassifyDailyEntity::getUniCode, Function.identity()));
        List<MetricsExceptionClassifyDailyEntity> oldResults = this.lambdaQuery()
                .in(MetricsExceptionClassifyDailyEntity::getUniCode, resultMap.keySet())
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            oldResults.forEach(oldResult -> {
                MetricsExceptionClassifyDailyEntity newResult = resultMap.get(oldResult.getUniCode());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            });
        }
        saveOrUpdateBatch(results);
    }
}
