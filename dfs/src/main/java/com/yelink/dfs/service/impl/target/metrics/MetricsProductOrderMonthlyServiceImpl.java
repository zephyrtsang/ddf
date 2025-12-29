package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsProductOrderDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsProductOrderMonthlyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsProductOrderMonthlyMapper;
import com.yelink.dfs.service.target.metrics.MetricsProductOrderMonthlyService;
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
public class MetricsProductOrderMonthlyServiceImpl extends ServiceImpl<MetricsProductOrderMonthlyMapper, MetricsProductOrderMonthlyEntity> implements MetricsProductOrderMonthlyService {

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByProductOrderNumber(List<MetricsProductOrderMonthlyEntity> results, Date month) {
        Map<String, MetricsProductOrderMonthlyEntity> productOrderNumberResultMap = results.stream().collect(Collectors.toMap(MetricsProductOrderMonthlyEntity::getProductOrderNumber, Function.identity()));
        List<MetricsProductOrderMonthlyEntity> oldResults = this.lambdaQuery()
                .in(MetricsProductOrderMonthlyEntity::getProductOrderNumber, productOrderNumberResultMap.keySet())
                .eq(MetricsProductOrderMonthlyEntity::getRecordMonth, month)
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            oldResults.forEach(oldResult -> {
                MetricsProductOrderMonthlyEntity newResult = productOrderNumberResultMap.get(oldResult.getProductOrderNumber());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            });
        }
        this.saveOrUpdateBatch(productOrderNumberResultMap.values());
    }
}
