package com.yelink.dfs.service.impl.target.metrics.method.increase;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsIncreaseOrderWeeklyEntity;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.target.metrics.MetricsIncreaseOrderWeeklyService;
import com.yelink.dfs.service.task.TaskService;
import com.yelink.dfs.entity.task.TaskEntity;
import com.yelink.metrics.api.time.WeeklyVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * 增长单据-每周统计
 * @author idea
 */
@Slf4j
@Service("increaseOrderWeekly")
public class IncreaseOrderWeeklyImpl extends AbstractMethodServiceImpl {
    @Resource
    private TaskService taskService;
    @Resource
    private MetricsIncreaseOrderWeeklyService metricsIncreaseOrderWeeklyService;

    @Override
    public void deal(TargetModelEntity entity) {
        WeeklyVO weeklyVO = getWeeklyVO();
        List<TaskEntity> allTasks = taskService.lambdaQuery()
                .ge(TaskEntity::getCreateTime, weeklyVO.getStartTime())
                .le(TaskEntity::getCreateTime, weeklyVO.getEndTime())
                .select(TaskEntity::getOrderCategory, TaskEntity::getOrderNumber, TaskEntity::getMaterialLineId)
                .list();
        Map<String, List<TaskEntity>> group = allTasks.stream().collect(Collectors.groupingBy(TaskEntity::getOrderCategory));
        Date now = new Date();
        List<MetricsIncreaseOrderWeeklyEntity> results = group.entrySet().stream().map(entry -> {
            // 按照 单号 + 物料行 区分
            long increaseCount = entry.getValue().stream().map(TaskEntity::getUniCode).distinct().count();
            return MetricsIncreaseOrderWeeklyEntity.builder()
                        .category(entry.getKey())
                         // 本周第一天
                        .recordTime(weeklyVO.getRecordTime())
                         // 今年第几周
                        .weekOfYear(weeklyVO.getWeekOfYear())
                        .createIncreaseCount((int)increaseCount)
                        .time(now)
                        .build();
        }).collect(Collectors.toList());
        if(CollUtil.isNotEmpty(results)) {
            metricsIncreaseOrderWeeklyService.saveOrUpdateBatchByUnique(results);
            targetAlarmService.triggerAlarmInner(entity, results);
        }
    }

}
