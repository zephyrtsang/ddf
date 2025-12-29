package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsTopDailyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsTopDailyMapper;
import com.yelink.dfs.service.target.metrics.MetricsTopDailyService;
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
public class MetricsTopDailyServiceImpl extends ServiceImpl<MetricsTopDailyMapper, MetricsTopDailyEntity> implements MetricsTopDailyService {


    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsTopDailyEntity> results) {
        Map<String, MetricsTopDailyEntity> usernameResultMap = results.stream().collect(Collectors.toMap(MetricsTopDailyEntity::getUniCode, Function.identity()));
        List<MetricsTopDailyEntity> oldResults = lambdaQuery()
                .in(MetricsTopDailyEntity::getUniCode, usernameResultMap.keySet())
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            for(MetricsTopDailyEntity oldResult: oldResults) {
                MetricsTopDailyEntity newResult = usernameResultMap.get(oldResult.getUniCode());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            }
        }
        saveOrUpdateBatch(results);
    }
}
