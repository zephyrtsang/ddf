package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsStaffDailyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsStaffDailyMapper;
import com.yelink.dfs.service.target.metrics.MetricsStaffDailyService;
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
public class MetricsStaffDailyServiceImpl extends ServiceImpl<MetricsStaffDailyMapper, MetricsStaffDailyEntity> implements MetricsStaffDailyService {


    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsStaffDailyEntity> results, Date recordDate) {
        Map<String, MetricsStaffDailyEntity> usernameResultMap = results.stream().collect(Collectors.toMap(MetricsStaffDailyEntity::getUsername, Function.identity()));
        List<MetricsStaffDailyEntity> oldResults = lambdaQuery()
                .in(MetricsStaffDailyEntity::getUsername, usernameResultMap.keySet())
                .eq(MetricsStaffDailyEntity::getRecordDate, recordDate)
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            for(MetricsStaffDailyEntity oldResult: oldResults) {
                MetricsStaffDailyEntity newResult = usernameResultMap.get(oldResult.getUsername());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            }
        }
        saveOrUpdateBatch(results);
    }
}
