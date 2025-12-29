package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsSaleOrderMaterialEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsSaleOrderMaterialMapper;
import com.yelink.dfs.service.target.metrics.MetricsSaleOrderMaterialService;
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
public class MetricsSaleOrderMaterialServiceImpl extends ServiceImpl<MetricsSaleOrderMaterialMapper, MetricsSaleOrderMaterialEntity> implements MetricsSaleOrderMaterialService {


    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsSaleOrderMaterialEntity> results) {
        Map<Integer, MetricsSaleOrderMaterialEntity> materialIdResultMap = results.stream().collect(Collectors.toMap(MetricsSaleOrderMaterialEntity::getSaleOrderMaterialId, Function.identity()));
        List<MetricsSaleOrderMaterialEntity> oldResults = lambdaQuery()
                .in(MetricsSaleOrderMaterialEntity::getSaleOrderMaterialId, materialIdResultMap.keySet())
                .list();
        // 将已经存在的更新
        if(CollUtil.isNotEmpty(oldResults)) {
            for(MetricsSaleOrderMaterialEntity oldResult: oldResults) {
                MetricsSaleOrderMaterialEntity newResult = materialIdResultMap.get(oldResult.getSaleOrderMaterialId());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            }
        }
        saveOrUpdateBatch(results);
    }

}
