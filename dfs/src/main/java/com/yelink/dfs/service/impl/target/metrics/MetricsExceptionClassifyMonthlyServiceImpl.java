package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsExceptionClassifyMonthlyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsExceptionClassifyMonthlyMapper;
import com.yelink.dfs.service.target.metrics.MetricsExceptionClassifyMonthlyService;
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
public class MetricsExceptionClassifyMonthlyServiceImpl extends ServiceImpl<MetricsExceptionClassifyMonthlyMapper, MetricsExceptionClassifyMonthlyEntity> implements MetricsExceptionClassifyMonthlyService {

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsExceptionClassifyMonthlyEntity> results) {
        Map<String, MetricsExceptionClassifyMonthlyEntity> resultMap = results.stream().collect(Collectors.toMap(MetricsExceptionClassifyMonthlyEntity::getUniCode, Function.identity()));
        List<MetricsExceptionClassifyMonthlyEntity> oldResults = this.lambdaQuery()
                .in(MetricsExceptionClassifyMonthlyEntity::getUniCode, resultMap.keySet())
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            oldResults.forEach(oldResult -> {
                MetricsExceptionClassifyMonthlyEntity newResult = resultMap.get(oldResult.getUniCode());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            });
        }
        saveOrUpdateBatch(results);
    }
}
