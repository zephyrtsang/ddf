package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsEndMaterialDailyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsEndMaterialDailyMapper;
import com.yelink.dfs.service.target.metrics.MetricsEndMaterialDailyService;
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
public class MetricsEndMaterialDailyServiceImpl extends ServiceImpl<MetricsEndMaterialDailyMapper, MetricsEndMaterialDailyEntity> implements MetricsEndMaterialDailyService {

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsEndMaterialDailyEntity> results, Date recordDate) {
        Map<String, MetricsEndMaterialDailyEntity> materialCodeResultMap = results.stream().collect(Collectors.toMap(MetricsEndMaterialDailyEntity::getMaterialCode, Function.identity()));
        List<MetricsEndMaterialDailyEntity> oldResults = this.lambdaQuery()
                .in(MetricsEndMaterialDailyEntity::getMaterialCode, materialCodeResultMap.keySet())
                .eq(MetricsEndMaterialDailyEntity::getRecordDate, recordDate)
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            oldResults.forEach(oldResult -> {
                MetricsEndMaterialDailyEntity newResult = materialCodeResultMap.get(oldResult.getMaterialCode());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            });
        }
        saveOrUpdateBatch(results);
    }
}
