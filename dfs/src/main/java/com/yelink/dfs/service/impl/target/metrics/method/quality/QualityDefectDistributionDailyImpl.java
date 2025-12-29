package com.yelink.dfs.service.impl.target.metrics.method.quality;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsQualityDefectDistributionDailyEntity;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfs.service.target.metrics.MetricsQualityDefectDistributionDailyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 每日质量： 不良分布
 * @author shiqidi
 */
@Slf4j
@Service("qualityDefectDistributionDaily")
public class QualityDefectDistributionDailyImpl extends AbstractMethodServiceImpl  {

    @Resource
    private MetricsQualityDefectDistributionDailyService metricsQualityDefectDistributionDailyService;

    @Resource
    private RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService;


    @Resource
    private DictService dictService;

    @Override
    public void deal(TargetModelEntity entity) {
        // 记录日期
        Date now = new Date();
        Date recordDate = dictService.getRecordDate(now);
        // 不良记录
        List<RecordWorkOrderUnqualifiedEntity> unqualifiedRecords = recordWorkOrderUnqualifiedService.lambdaQuery()
                // 剔除合格的
                .ne(RecordWorkOrderUnqualifiedEntity::getDefectType, Constant.QUALIFIED_CODE)
                .eq(RecordWorkOrderUnqualifiedEntity::getRecordDate, recordDate)
                .list();
        if(CollUtil.isEmpty(unqualifiedRecords)) {
            return;
        }
        // --> 物料：不良记录集合 分组数据
        Map<String, List<RecordWorkOrderUnqualifiedEntity>> materialCodeUnqualifiedRecordsMap = unqualifiedRecords.stream().collect(Collectors.groupingBy(RecordWorkOrderUnqualifiedEntity::getMaterialCode));

        // --> entry的value"不良个数"作为 Map2-key, 出现的次数为Map2-value
        Map<Integer, Long> counterMap = materialCodeUnqualifiedRecordsMap.values().stream().collect(Collectors.groupingBy(List::size, Collectors.counting()));

        List<MetricsQualityDefectDistributionDailyEntity> results = counterMap.entrySet().stream().map(counter ->
                MetricsQualityDefectDistributionDailyEntity.builder()
                        .unqualifiedItemCount(Double.valueOf(counter.getKey()))
                        .unqualifiedItemCountQuantity(Double.valueOf(counter.getValue()))
                        .recordDate(recordDate)
                        .time(now)
                        .build()
        ).collect(Collectors.toList());
        if(CollUtil.isNotEmpty(results)) {
            metricsQualityDefectDistributionDailyService.saveOrUpdateBatchByUnique(results, recordDate);
            targetAlarmService.triggerAlarmInner(entity, results);
        }
    }

}
