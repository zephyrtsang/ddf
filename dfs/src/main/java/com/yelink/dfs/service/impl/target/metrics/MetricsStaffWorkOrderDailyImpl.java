package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsStaffWorkOrderDailyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsStaffWorkOrderDailyMapper;
import com.yelink.dfs.service.target.metrics.MetricsStaffWorkOrderDailyService;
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
public class MetricsStaffWorkOrderDailyImpl extends ServiceImpl<MetricsStaffWorkOrderDailyMapper, MetricsStaffWorkOrderDailyEntity> implements MetricsStaffWorkOrderDailyService {


    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsStaffWorkOrderDailyEntity> results) {
        Map<String, MetricsStaffWorkOrderDailyEntity> usernameResultMap = results.stream().collect(Collectors.toMap(MetricsStaffWorkOrderDailyEntity::getUniCode, Function.identity()));
        List<MetricsStaffWorkOrderDailyEntity> oldResults = lambdaQuery()
                .in(MetricsStaffWorkOrderDailyEntity::getUniCode, usernameResultMap.keySet())
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            for(MetricsStaffWorkOrderDailyEntity oldResult: oldResults) {
                MetricsStaffWorkOrderDailyEntity newResult = usernameResultMap.get(oldResult.getUniCode());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            }
        }
        saveOrUpdateBatch(results);
    }
}
