package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsLineDailyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsLineDailyMapper;
import com.yelink.dfs.service.target.metrics.MetricsLineDailyService;
import lombok.AllArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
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
public class MetricsLineDailyServiceImpl extends ServiceImpl<MetricsLineDailyMapper, MetricsLineDailyEntity> implements MetricsLineDailyService, ApplicationRunner {

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 为那些字段：uniCode 为空的历史数据赋值
        List<MetricsLineDailyEntity> list = this.lambdaQuery().isNull(MetricsLineDailyEntity::getUniCode).list();
        this.saveOrUpdateBatch(list);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsLineDailyEntity> results) {
        Map<String, MetricsLineDailyEntity> resultMap = results.stream().collect(Collectors.toMap(MetricsLineDailyEntity::getUniCode, Function.identity()));
        List<MetricsLineDailyEntity> oldResults = this.lambdaQuery()
                .in(MetricsLineDailyEntity::getUniCode, resultMap.keySet())
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            oldResults.forEach(oldResult -> {
                MetricsLineDailyEntity newResult = resultMap.get(oldResult.getUniCode());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            });
        }
        saveOrUpdateBatch(results);
    }
}
