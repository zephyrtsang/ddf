package com.yelink.dfs.metrics.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import com.yelink.dfs.entity.alarm.AlarmDefinitionEntity;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.metrics.entity.MetricsAlarmBasicUnitMonthlyEntity;
import com.yelink.dfs.metrics.entity.dto.BasicUnitDTO;
import com.yelink.dfs.metrics.mapper.MetricsAlarmBasicUnitMonthlyMapper;
import com.yelink.dfs.metrics.service.CommonMetricsService;
import com.yelink.dfs.service.alarm.AlarmDefinitionService;
import com.yelink.dfs.service.alarm.AlarmService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import com.yelink.dfscommon.utils.NullableDouble;
import com.yelink.metrics.api.MetricsApi;
import com.yelink.metrics.api.time.MonthlyVO;
import com.yelink.metrics.core.domain.TargetModel;
import com.yelink.metrics.core.service.BaseMetricsService;
import com.yelink.metrics.core.service.BaseMetricsServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * @author idea
 */
@Slf4j
@Service
public class MetricsAlarmBasicUnitMonthlyServiceImpl extends BaseMetricsServiceImpl<MetricsAlarmBasicUnitMonthlyMapper, MetricsAlarmBasicUnitMonthlyEntity> implements BaseMetricsService<MetricsAlarmBasicUnitMonthlyEntity> {

    @Resource
    private MetricsApi metricsApi;

    @Resource
    private CommonMetricsService commonMetricsService;
    @Resource
    private DeviceService deviceService;
    @Resource
    private AlarmService alarmService;
    @Resource
    private AlarmDefinitionService alarmDefinitionService;
    @Resource
    private WorkCenterService workCenterService;
    @Resource
    private GridService gridService;
    private static final Integer NULL_UNIT_ID = -1;
    private static final String NULL_UNIT = "其他";



    @Override
    public List<MetricsAlarmBasicUnitMonthlyEntity> deal(TargetModel targetModel) {
        MonthlyVO monthly = metricsApi.getMonthly();
        // 告警
        List<AlarmEntity> allAlarms = alarmService.lambdaQuery()
                .between(AlarmEntity::getAlarmTime, monthly.getStartTime(), monthly.getEndTime())
                .isNotNull(AlarmEntity::getAlarmDefinitionCode)
                .list();
        if(CollUtil.isEmpty(allAlarms)) {
            return Collections.emptyList();
        }
        // 查告警定义
        List<String> alarmDefinitionCodes = allAlarms.stream().map(AlarmEntity::getAlarmDefinitionCode).distinct().collect(Collectors.toList());
        List<AlarmDefinitionEntity> alarmDefinitions = alarmDefinitionService.lambdaQuery().in(AlarmDefinitionEntity::getAlarmDefinitionCode, alarmDefinitionCodes).list();
        Map<String, AlarmDefinitionEntity> alarmDefinitionCodeMap = alarmDefinitions.stream().collect(Collectors.toMap(AlarmDefinitionEntity::getAlarmDefinitionCode, Function.identity(), (v1, v2) -> v1));

        // 先转成按生产基本单元分组的
        HashBasedTable<String, Integer, List<AlarmEntity>>basicUnitTable = HashBasedTable.create();
        // 带设备的
        List<AlarmEntity> deviceAlarms = allAlarms.stream().filter(e -> e.getDeviceId() != null).collect(Collectors.toList());
        List<Integer> deviceIds = deviceAlarms.stream().map(AlarmEntity::getDeviceId).distinct().collect(Collectors.toList());
        Map<Integer, DeviceEntity> deviceIdMap = deviceService.getIdMap(deviceIds);
        List<Integer> gids = deviceIdMap.values().stream().map(DeviceEntity::getGid).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Integer, GridEntity> gidMap = gridService.getIdMap(gids);
        // 设备的工作中心
        Map<Integer, WorkCenterEntity> deviceIdWorkCenterMap = workCenterService.deviceIdWorkCenterMap(deviceIds);
        for (AlarmEntity deviceAlarm : deviceAlarms) {
            List<AlarmEntity> alarms = basicUnitTable.get(WorkCenterTypeEnum.DEVICE.getCode(), deviceAlarm.getDeviceId());
            if(alarms == null) {
                alarms = new ArrayList<>();
            }
            alarms.add(deviceAlarm);
            basicUnitTable.put(WorkCenterTypeEnum.DEVICE.getCode(), deviceAlarm.getDeviceId(), alarms);
        }

        // 不带设备的
        List<AlarmEntity> commonAlarms = allAlarms.stream().filter(e -> e.getDeviceId() == null).collect(Collectors.toList());
        for (AlarmEntity commonAlarm : commonAlarms) {
            List<AlarmEntity> alarms = basicUnitTable.get(NULL_UNIT, NULL_UNIT_ID);
            if(alarms == null) {
                alarms = new ArrayList<>();
            }
            alarms.add(commonAlarm);
            basicUnitTable.put(NULL_UNIT, NULL_UNIT_ID, alarms);
        }
        // 生产基本单元：模型名称 Map
        HashBasedTable<String, Integer, String> modelType = commonMetricsService.getModelType(
                basicUnitTable.cellSet().stream().map(e -> BasicUnitDTO.builder().workCenterType(e.getRowKey()).productionBasicUnitId(e.getColumnKey()).build()).collect(Collectors.toList())
        );


        // 构建
        List<MetricsAlarmBasicUnitMonthlyEntity> results = new ArrayList<>();
        // 分产基本单元分组
        for (Table.Cell<String, Integer, List<AlarmEntity>> basicUnitCell : basicUnitTable.cellSet()) {
            List<AlarmEntity> basicUnitalarms = basicUnitCell.getValue();
            if(basicUnitalarms == null) {
                continue;
            }
            String workCenterType = basicUnitCell.getRowKey();
            Integer productionBasicUnitId = basicUnitCell.getColumnKey();
            String productionBasicUnitCode = null;
            String productionBasicUnitName = null;
            WorkCenterEntity workCenter = null;
            GridEntity grid = null;
            // 设备类型
            if(WorkCenterTypeEnum.DEVICE.getCode().equals(workCenterType)) {
                DeviceEntity device = deviceIdMap.get(productionBasicUnitId);
                productionBasicUnitCode = device.getDeviceCode();
                productionBasicUnitName = device.getDeviceName();
                workCenter = deviceIdWorkCenterMap.get(productionBasicUnitId);
                grid = gidMap.get(device.getGid());
            }
            // 按定义分组
            Map<String, List<AlarmEntity>> definitionGroup = basicUnitalarms.stream().collect(Collectors.groupingBy(AlarmEntity::getAlarmDefinitionCode));
            for (Map.Entry<String, List<AlarmEntity>> definitionEntry : definitionGroup.entrySet()) {
                String alarmDefinitionCode = definitionEntry.getKey();
                AlarmDefinitionEntity alarmDefinition = alarmDefinitionCodeMap.get(alarmDefinitionCode);
                //
                List<AlarmEntity> alarms = definitionEntry.getValue();
                int alarmCount = alarms.size();
                double alarmResponseDurationH = alarms.stream().map(AlarmEntity::getResponseDurationH).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
                double alarmDealDurationH = alarms.stream().map(AlarmEntity::getDealDurationH).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
                double alarmRecoverDurationH = alarms.stream().map(AlarmEntity::getOccurDurationH).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
                // 结果集
                MetricsAlarmBasicUnitMonthlyEntity result = MetricsAlarmBasicUnitMonthlyEntity.builder()
                        // 维度
                        .recordTime(monthly.getRecordTime())
                        .alarmDefinitionCode(alarmDefinitionCode)
                        .workCenterType(workCenterType)
                        .productionBasicUnitId(productionBasicUnitId)
                        // 附属信息
                        .alarmClassifyName(alarmDefinition.getAlarmClassifyName())
                        .alarmName(alarmDefinition.getAlarmDefinitionName())
                        .alarmLevel(alarmDefinition.getAlarmLevel())
                        .gname(Optional.ofNullable(grid).map(GridEntity::getGname).orElse(null))
                        .workCenterName(Optional.ofNullable(workCenter).map(WorkCenterEntity::getName).orElse(null))
                        .productionBasicUnitCode(productionBasicUnitCode)
                        .productionBasicUnitName(Optional.ofNullable(productionBasicUnitName).orElse(NULL_UNIT))
                        .productionBasicUnitModelType(modelType.get(workCenterType, productionBasicUnitId))
                        // 指标
                        .averageAlarmResponseDurationH(NullableDouble.of(alarmResponseDurationH).div(alarmCount).cal())
                        .averageAlarmDealDurationH(NullableDouble.of(alarmDealDurationH).div(alarmCount).cal())
                        .averageAlarmRecoverDurationH(NullableDouble.of(alarmRecoverDurationH).div(alarmCount).cal())
                        .alarmDealDurationH(alarmDealDurationH)
                        .alarmRecoverDurationH(alarmRecoverDurationH)
                        .alarmCount(alarmCount)
                        .build();
                results.add(result);

            }

        }
        return results;
    }
}
