package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsIncomingInspectionDailyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsIncomingInspectionDailyMapper;
import com.yelink.dfs.service.target.metrics.MetricsIncomingInspectionDailyService;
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
public class MetricsIncomingInspectionDailyServiceImpl extends ServiceImpl<MetricsIncomingInspectionDailyMapper, MetricsIncomingInspectionDailyEntity> implements MetricsIncomingInspectionDailyService {

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsIncomingInspectionDailyEntity> results) {
        Map<String, MetricsIncomingInspectionDailyEntity> resultMap = results.stream().collect(Collectors.toMap(MetricsIncomingInspectionDailyEntity::getUniCode, Function.identity()));
        List<MetricsIncomingInspectionDailyEntity> oldResults = this.lambdaQuery()
                .in(MetricsIncomingInspectionDailyEntity::getUniCode, resultMap.keySet())
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            oldResults.forEach(oldResult -> {
                MetricsIncomingInspectionDailyEntity newResult = resultMap.get(oldResult.getUniCode());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            });
        }
        saveOrUpdateBatch(results);
    }
}
