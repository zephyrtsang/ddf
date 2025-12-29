package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderBasicUnitDailyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsWorkOrderBasicUnitDailyMapper;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrderBasicUnitDailyService;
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
public class MetricsWorkOrderBasicUnitDailyImpl extends ServiceImpl<MetricsWorkOrderBasicUnitDailyMapper, MetricsWorkOrderBasicUnitDailyEntity> implements MetricsWorkOrderBasicUnitDailyService {


    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsWorkOrderBasicUnitDailyEntity> results) {
        Map<String, MetricsWorkOrderBasicUnitDailyEntity> usernameResultMap = results.stream().collect(Collectors.toMap(MetricsWorkOrderBasicUnitDailyEntity::getUniCode, Function.identity()));
        List<MetricsWorkOrderBasicUnitDailyEntity> oldResults = lambdaQuery()
                .in(MetricsWorkOrderBasicUnitDailyEntity::getUniCode, usernameResultMap.keySet())
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            for(MetricsWorkOrderBasicUnitDailyEntity oldResult: oldResults) {
                MetricsWorkOrderBasicUnitDailyEntity newResult = usernameResultMap.get(oldResult.getUniCode());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            }
        }
        saveOrUpdateBatch(results);
    }
}
