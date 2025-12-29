package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsEndMaterialEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsEndMaterialMapper;
import com.yelink.dfs.service.target.metrics.MetricsEndMaterialService;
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
public class MetricsEndMaterialServiceImpl extends ServiceImpl<MetricsEndMaterialMapper, MetricsEndMaterialEntity> implements MetricsEndMaterialService {
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsEndMaterialEntity> results) {
        Map<String, MetricsEndMaterialEntity> materialCodeResultMap = results.stream().collect(Collectors.toMap(MetricsEndMaterialEntity::getMaterialCode, Function.identity()));
        List<MetricsEndMaterialEntity> oldResults = this.lambdaQuery()
                .in(MetricsEndMaterialEntity::getMaterialCode, materialCodeResultMap.keySet())
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            oldResults.forEach(oldResult -> {
                MetricsEndMaterialEntity newResult = materialCodeResultMap.get(oldResult.getMaterialCode());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            });
        }
        saveOrUpdateBatch(results);
    }
}
