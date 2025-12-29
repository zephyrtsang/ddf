package com.yelink.dfs.service.impl.target.metrics.method.exception;

import com.yelink.dfs.entity.alarm.AlarmDefinitionEntity;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.entity.event.EventClassifyEntity;
import com.yelink.dfs.entity.event.EventRecordEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsExceptionClassifyDailyEntity;
import com.yelink.dfs.service.alarm.AlarmDefinitionService;
import com.yelink.dfs.service.alarm.AlarmService;
import com.yelink.dfs.service.event.EventClassifyService;
import com.yelink.dfs.service.event.EventRecordService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.target.metrics.MetricsExceptionClassifyDailyService;
import com.yelink.metrics.api.time.BaseTime;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 异常管理: 每日
 * @author shiqidi
 */
@Slf4j
@Service("exceptionClassifyDaily")
public class ExceptionClassifyDailyImpl extends AbstractMethodServiceImpl {

    @Resource
    private AlarmService alarmService;
    @Resource
    private AlarmDefinitionService alarmDefinitionService;
    @Resource
    private EventRecordService eventService;
    @Resource
    private EventClassifyService eventClassifyService;
    @Resource
    private MetricsExceptionClassifyDailyService metricsExceptionClassifyDailyService;
    @Override
    public void deal(TargetModelEntity targetModel) {
        List<MetricsExceptionClassifyDailyEntity> results = dealData(this.getDailyVO());
        if(!results.isEmpty()) {
            metricsExceptionClassifyDailyService.saveOrUpdateBatchByUnique(results);
            targetAlarmService.triggerAlarmInner(targetModel, results);
        }
    }

    protected List<MetricsExceptionClassifyDailyEntity> dealData(BaseTime baseTime) {
        List<MetricsExceptionClassifyDailyEntity> results = new ArrayList<>();

        // 告警
        List<AlarmEntity> alarms = alarmService.lambdaQuery()
                .ge(AlarmEntity::getAlarmTime, baseTime.getStartTime())
                .le(AlarmEntity::getAlarmTime, baseTime.getEndTime())
                .list();
        // 告警定义
        Map<String, List<AlarmEntity>> alarmDefinitionGroup = alarms.stream().filter(e -> StringUtil.isNotBlank(e.getAlarmDefinitionCode()))
                .collect(Collectors.groupingBy(AlarmEntity::getAlarmDefinitionCode));
        Set<String> alarmDefinitionCodes = alarmDefinitionGroup.keySet();
        if(!alarmDefinitionCodes.isEmpty()) {
            Map<String, AlarmDefinitionEntity> alarmDefinitionCodeMap = alarmDefinitionService.lambdaQuery().in(AlarmDefinitionEntity::getAlarmDefinitionCode, alarmDefinitionCodes).list()
                    .stream().collect(Collectors.toMap(AlarmDefinitionEntity::getAlarmDefinitionCode, Function.identity()));
            // 构造数据
            List<MetricsExceptionClassifyDailyEntity> results1 = alarmDefinitionGroup.values().stream().map(definitionAlarms -> {
                // 基础数据
                AlarmEntity baseAlarm = definitionAlarms.get(0);
                String alarmDefinitionCode = baseAlarm.getAlarmDefinitionCode();
                AlarmDefinitionEntity alarmDefinition = alarmDefinitionCodeMap.get(alarmDefinitionCode);
                // 指标
                double stopHour = definitionAlarms.stream().filter(e -> e.getInfluenceWorkHour() != null && Boolean.TRUE.equals(e.getIsStopLine()))
                        .map(AlarmEntity::getInfluenceWorkHour).reduce(Double::sum).orElse(0d);
                double influenceHour = definitionAlarms.stream().map(AlarmEntity::getInfluenceWorkHour).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
                return MetricsExceptionClassifyDailyEntity.builder()
                        .type("alarm")
                        .classifyCode(baseAlarm.getAlarmClassifyCode())
                        .classifyName(baseAlarm.getAlarmClassifyName())
                        .definitionCode(alarmDefinitionCode)
                        .definitionName(Optional.ofNullable(alarmDefinition).map(AlarmDefinitionEntity::getAlarmDefinitionName).orElse(null))
                        .count(definitionAlarms.size())
                        .influenceHour(influenceHour)
                        .stopHour(stopHour)
                        .recordTime(baseTime.getRecordTime())
                        .time(baseTime.getNow())
                        .build();
            }).collect(Collectors.toList());
            results.addAll(results1);
        }

        // 事件
        List<EventRecordEntity> events = eventService.lambdaQuery()
                .ge(EventRecordEntity::getTime, baseTime.getStartTime())
                .le(EventRecordEntity::getTime, baseTime.getEndTime())
                .list();
        // 事件定义
        List<EventRecordEntity> filterEvents = events.stream().filter(e -> StringUtil.isNotBlank(e.getEventDefinitionCode())).collect(Collectors.toList());
        Map<String, List<EventRecordEntity>> eventDefinitionGroup = filterEvents.stream().collect(Collectors.groupingBy(EventRecordEntity::getEventDefinitionCode));
        if(!eventDefinitionGroup.isEmpty()) {
            // 事件类型
            List<Integer> eventClassifyIds = filterEvents.stream().map(EventRecordEntity::getEventClassifyId).collect(Collectors.toList());
            Map<Integer, EventClassifyEntity> eventClassifyIdMap = eventClassifyService.listByIds(eventClassifyIds)
                    .stream().collect(Collectors.toMap(EventClassifyEntity::getId, Function.identity()));
            List<MetricsExceptionClassifyDailyEntity> results2 = eventDefinitionGroup.values().stream().map(definitionEvents -> {
                EventRecordEntity baseEvent = definitionEvents.get(0);
                EventClassifyEntity eventClassify = eventClassifyIdMap.get(baseEvent.getEventClassifyId());
                // 指标
                double influenceHour = definitionEvents.stream().map(EventRecordEntity::getInfluenceWorkHour).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
                double stopHour = definitionEvents.stream().filter(e -> e.getInfluenceWorkHour() != null && Boolean.TRUE.equals(e.getIsStopLine()))
                        .map(EventRecordEntity::getInfluenceWorkHour).reduce(Double::sum).orElse(0d);
                return MetricsExceptionClassifyDailyEntity.builder()
                        .type("event")
                        .classifyCode(Optional.ofNullable(eventClassify).map(EventClassifyEntity::getEventClassifyCode).orElse(null))
                        .classifyName(baseEvent.getEventClassifyName())
                        .definitionCode(baseEvent.getEventDefinitionCode())
                        .definitionName(baseEvent.getEventDefinitionName())
                        .count(definitionEvents.size())
                        .influenceHour(influenceHour)
                        .stopHour(stopHour)
                        .recordTime(baseTime.getRecordTime())
                        .time(baseTime.getNow())
                        .build();
            }).collect(Collectors.toList());
            results.addAll(results2);
        }
        return results;
    }
}
