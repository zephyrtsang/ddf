package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsProductOrderDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsProductOrderEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsProductOrderDailyMapper;
import com.yelink.dfs.service.target.metrics.MetricsProductOrderDailyService;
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
public class MetricsProductOrderDailyServiceImpl extends ServiceImpl<MetricsProductOrderDailyMapper, MetricsProductOrderDailyEntity> implements MetricsProductOrderDailyService {

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByProductOrderNumber(List<MetricsProductOrderDailyEntity> results, Date recordDate) {
        Map<String, MetricsProductOrderDailyEntity> productOrderNumberResultMap = results.stream().collect(Collectors.toMap(MetricsProductOrderDailyEntity::getProductOrderNumber, Function.identity()));
        List<MetricsProductOrderDailyEntity> oldResults = this.lambdaQuery()
                .in(MetricsProductOrderDailyEntity::getProductOrderNumber, productOrderNumberResultMap.keySet())
                .eq(MetricsProductOrderDailyEntity::getRecordDate, recordDate)
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            oldResults.forEach(oldResult -> {
                MetricsProductOrderDailyEntity newResult = productOrderNumberResultMap.get(oldResult.getProductOrderNumber());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            });
        }
        this.saveOrUpdateBatch(productOrderNumberResultMap.values());
    }
}
