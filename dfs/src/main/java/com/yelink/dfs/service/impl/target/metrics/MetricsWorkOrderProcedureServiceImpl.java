package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderProcedureEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsWorkOrderProcedureMapper;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrderProcedureService;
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
public class MetricsWorkOrderProcedureServiceImpl extends ServiceImpl<MetricsWorkOrderProcedureMapper, MetricsWorkOrderProcedureEntity> implements MetricsWorkOrderProcedureService {


    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsWorkOrderProcedureEntity> results) {
        Map<String, MetricsWorkOrderProcedureEntity> resultMap = results.stream().collect(Collectors.toMap(MetricsWorkOrderProcedureEntity::getUniCode, Function.identity()));
        List<MetricsWorkOrderProcedureEntity> oldResults = lambdaQuery()
                .in(MetricsWorkOrderProcedureEntity::getUniCode, resultMap.keySet())
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            for(MetricsWorkOrderProcedureEntity oldResult: oldResults) {
                MetricsWorkOrderProcedureEntity newResult = resultMap.get(oldResult.getUniCode());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            }
        }
        saveOrUpdateBatch(results);
    }

}
