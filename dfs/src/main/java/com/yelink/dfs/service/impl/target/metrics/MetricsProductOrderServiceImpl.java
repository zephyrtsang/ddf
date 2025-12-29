package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsProductOrderEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsProductOrderMapper;
import com.yelink.dfs.service.target.metrics.MetricsProductOrderService;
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
public class MetricsProductOrderServiceImpl extends ServiceImpl<MetricsProductOrderMapper, MetricsProductOrderEntity> implements MetricsProductOrderService {

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByProductOrderNumber(List<MetricsProductOrderEntity> results) {
        Map<String, MetricsProductOrderEntity> productOrderNumberResultMap = results.stream().collect(Collectors.toMap(MetricsProductOrderEntity::getProductOrderNumber, Function.identity()));
        List<MetricsProductOrderEntity> oldResults = this.lambdaQuery()
                .in(MetricsProductOrderEntity::getProductOrderNumber, productOrderNumberResultMap.keySet())
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            oldResults.forEach(oldResult -> {
                MetricsProductOrderEntity newResult = productOrderNumberResultMap.get(oldResult.getProductOrderNumber());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            });
        }
        this.saveOrUpdateBatch(productOrderNumberResultMap.values());
    }
}
