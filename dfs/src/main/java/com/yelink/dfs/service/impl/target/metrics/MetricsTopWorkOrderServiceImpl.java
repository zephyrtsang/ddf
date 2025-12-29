package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsTopWorkOrderEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsTopWorkOrderMapper;
import com.yelink.dfs.service.target.metrics.MetricsTopWorkOrderService;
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
public class MetricsTopWorkOrderServiceImpl extends ServiceImpl<MetricsTopWorkOrderMapper, MetricsTopWorkOrderEntity> implements MetricsTopWorkOrderService {


    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsTopWorkOrderEntity> results) {
        Map<String, MetricsTopWorkOrderEntity> usernameResultMap = results.stream().collect(Collectors.toMap(MetricsTopWorkOrderEntity::getUniCode, Function.identity()));
        List<MetricsTopWorkOrderEntity> oldResults = lambdaQuery()
                .in(MetricsTopWorkOrderEntity::getUniCode, usernameResultMap.keySet())
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            for(MetricsTopWorkOrderEntity oldResult: oldResults) {
                MetricsTopWorkOrderEntity newResult = usernameResultMap.get(oldResult.getUniCode());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            }
        }
        saveOrUpdateBatch(results);
    }
}
