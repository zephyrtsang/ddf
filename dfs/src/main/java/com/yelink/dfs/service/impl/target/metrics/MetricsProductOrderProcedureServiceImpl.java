package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsProductOrderProcedureEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsProductOrderProcedureMapper;
import com.yelink.dfs.service.target.metrics.MetricsProductOrderProcedureService;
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
public class MetricsProductOrderProcedureServiceImpl extends ServiceImpl<MetricsProductOrderProcedureMapper, MetricsProductOrderProcedureEntity> implements MetricsProductOrderProcedureService {
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsProductOrderProcedureEntity> results) {
        Map<String, MetricsProductOrderProcedureEntity> resultMap = results.stream().collect(Collectors.toMap(MetricsProductOrderProcedureEntity::getUniCode, Function.identity()));
        List<MetricsProductOrderProcedureEntity> oldResults = this.lambdaQuery()
                .in(MetricsProductOrderProcedureEntity::getUniCode, resultMap.keySet())
                .list();
        if (CollUtil.isNotEmpty(oldResults)) {
            oldResults.forEach(oldResult -> {
                MetricsProductOrderProcedureEntity newResult = resultMap.get(oldResult.getUniCode());
                if (newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            });
        }
        saveOrUpdateBatch(results);
    }

}
