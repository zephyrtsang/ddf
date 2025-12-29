package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsQualityLineMaterialDailyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsQualityLineMaterialDailyMapper;
import com.yelink.dfs.service.target.metrics.MetricsQualityLineMaterialDailyService;
import lombok.AllArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author shiqidi
 */
@Service
@AllArgsConstructor
public class MetricsQualityLineMaterialDailyServiceImpl extends ServiceImpl<MetricsQualityLineMaterialDailyMapper, MetricsQualityLineMaterialDailyEntity> implements MetricsQualityLineMaterialDailyService, ApplicationRunner {

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 为那些字段：uniCode 为空的历史数据赋值
        while (true) {
            List<MetricsQualityLineMaterialDailyEntity> list = this.lambdaQuery()
                    .isNull(MetricsQualityLineMaterialDailyEntity::getUniCode)
                    // 单次1w个, 减少压力
                    .last("limit 10000")
                    .list();
            if(CollUtil.isEmpty(list)) {
                break;
            }
            // 保留唯一的
            Map<String, MetricsQualityLineMaterialDailyEntity> uniMap = list.stream().collect(Collectors.toMap(MetricsQualityLineMaterialDailyEntity::getUniCode, Function.identity(), (v1, v2) -> v1));
            this.saveOrUpdateBatch(uniMap.values());
            // 删除掉脏数据（uni重复的）
            Set<Integer> saveIdSet = uniMap.values().stream().map(MetricsQualityLineMaterialDailyEntity::getId).collect(Collectors.toSet());
            List<Integer> removeIds = list.stream().map(MetricsQualityLineMaterialDailyEntity::getId).filter(e -> !saveIdSet.contains(e)).collect(Collectors.toList());
            this.removeByIds(removeIds);
        }
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsQualityLineMaterialDailyEntity> results) {
        Map<String, MetricsQualityLineMaterialDailyEntity> resultMap = results.stream().collect(Collectors.toMap(MetricsQualityLineMaterialDailyEntity::getUniCode, Function.identity()));
        List<MetricsQualityLineMaterialDailyEntity> oldResults = this.lambdaQuery()
                .in(MetricsQualityLineMaterialDailyEntity::getUniCode, resultMap.keySet())
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            oldResults.forEach(oldResult -> {
                MetricsQualityLineMaterialDailyEntity newResult = resultMap.get(oldResult.getUniCode());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            });
        }
        saveOrUpdateBatch(results);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public int removeByUniCodes(List<String> uniCodes) {
        if(CollUtil.isEmpty(uniCodes)) {
            return 0;
        }
        return baseMapper.delete(
                Wrappers.lambdaUpdate(MetricsQualityLineMaterialDailyEntity.class)
                        .in(MetricsQualityLineMaterialDailyEntity::getUniCode, uniCodes)
        );
    }
}
