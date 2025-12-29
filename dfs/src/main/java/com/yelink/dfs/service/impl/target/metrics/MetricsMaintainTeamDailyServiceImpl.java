package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsMaintainLineDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsMaintainTeamDailyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsMaintainTeamDailyMapper;
import com.yelink.dfs.service.target.metrics.MetricsMaintainTeamDailyService;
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
public class MetricsMaintainTeamDailyServiceImpl extends ServiceImpl<MetricsMaintainTeamDailyMapper, MetricsMaintainTeamDailyEntity> implements MetricsMaintainTeamDailyService {

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsMaintainTeamDailyEntity> results) {
        Map<String, MetricsMaintainTeamDailyEntity> resultMap = results.stream().collect(Collectors.toMap(MetricsMaintainTeamDailyEntity::getUniCode, Function.identity()));
        List<MetricsMaintainTeamDailyEntity> oldResults = this.lambdaQuery()
                .in(MetricsMaintainTeamDailyEntity::getUniCode, resultMap.keySet())
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            oldResults.forEach(oldResult -> {
                MetricsMaintainTeamDailyEntity newResult = resultMap.get(oldResult.getUniCode());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            });
        }
        saveOrUpdateBatch(results);
    }
}
