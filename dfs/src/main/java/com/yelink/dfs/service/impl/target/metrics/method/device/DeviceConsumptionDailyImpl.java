package com.yelink.dfs.service.impl.target.metrics.method.device;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.energy.manage.DeviceCarbonConsumptionEntity;
import com.yelink.dfs.entity.energy.manage.DeviceEnergyConsumptionEntity;
import com.yelink.dfs.entity.energy.manage.DeviceGasConsumptionEntity;
import com.yelink.dfs.entity.energy.manage.DeviceTimePeriodEnergyConsumptionEntity;
import com.yelink.dfs.entity.energy.manage.DeviceWaterConsumptionEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.model.WorkCenterDeviceEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsDeviceConsumptionDailyEntity;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.energy.manage.DeviceCarbonConsumptionService;
import com.yelink.dfs.service.energy.manage.DeviceEnergyConsumptionService;
import com.yelink.dfs.service.energy.manage.DeviceGasConsumptionService;
import com.yelink.dfs.service.energy.manage.DeviceTimePeriodEnergyConsumptionService;
import com.yelink.dfs.service.energy.manage.DeviceWaterConsumptionService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.model.WorkCenterDeviceService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.target.metrics.MetricsDeviceConsumptionDailyService;
import com.yelink.dfscommon.constant.EnergyTimePeriodEnum;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import com.yelink.metrics.api.time.DailyVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 设备能耗-每日统计
 * @author shiqidi
 */
@Slf4j
@Service("deviceConsumptionDaily")
public class DeviceConsumptionDailyImpl extends AbstractMethodServiceImpl {

    @Resource
    private MetricsDeviceConsumptionDailyService metricsDeviceConsumptionDailyService;
    @Resource
    private DeviceCarbonConsumptionService deviceCarbonConsumptionService;
    @Resource
    private DeviceGasConsumptionService deviceGasConsumptionService;
    @Resource
    private DeviceWaterConsumptionService deviceWaterConsumptionService;
    @Resource
    private DeviceEnergyConsumptionService deviceEnergyConsumptionService;
    @Resource
    private WorkCenterDeviceService workCenterDeviceService;
    @Resource
    private GridService gridService;
    @Resource
    private DeviceService deviceService;
    @Resource
    private WorkCenterService workCenterService;
    @Resource
    private DeviceTimePeriodEnergyConsumptionService deviceTimePeriodEnergyConsumptionService;
    @Resource
    private ModelService modelService;
    @Resource
    private ProductionLineService productionLineService;
    @Resource
    private FacilitiesService facilitiesService;

    @Override
    public void deal(TargetModelEntity targetModel) {
        DailyVO dailyVO = getDailyVO();
        List<DeviceEnergyConsumptionEntity> energyConsumptions = deviceEnergyConsumptionService.lambdaQuery().eq(DeviceEnergyConsumptionEntity::getRecordDate, dailyVO.getRecordTime()).list();
        List<DeviceWaterConsumptionEntity> waterConsumptions = deviceWaterConsumptionService.lambdaQuery().eq(DeviceWaterConsumptionEntity::getRecordDate, dailyVO.getRecordTime()).list();
        List<DeviceGasConsumptionEntity> gasConsumptions = deviceGasConsumptionService.lambdaQuery().eq(DeviceGasConsumptionEntity::getRecordDate, dailyVO.getRecordTime()).list();
        List<DeviceCarbonConsumptionEntity> carbonConsumptions = deviceCarbonConsumptionService.lambdaQuery().eq(DeviceCarbonConsumptionEntity::getRecordDate, dailyVO.getRecordTime()).list();
        // 获取需要统计的设备
        List<Integer> deviceIds = Stream.of(
                energyConsumptions.stream().map(DeviceEnergyConsumptionEntity::getDeviceId).collect(Collectors.toList()),
                waterConsumptions.stream().map(DeviceWaterConsumptionEntity::getDeviceId).collect(Collectors.toList()),
                gasConsumptions.stream().map(DeviceGasConsumptionEntity::getDeviceId).collect(Collectors.toList()),
                carbonConsumptions.stream().map(DeviceCarbonConsumptionEntity::getDeviceId).collect(Collectors.toList())
        ).flatMap(Collection::stream).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if(deviceIds.isEmpty()) {
            log.info("本次[设备能耗-每日统计]无需统计");
            return;
        }
        List<DeviceEntity> devices = deviceService.listByIds(deviceIds);
        // 设备类型
        List<Integer> modelIds = devices.stream().map(DeviceEntity::getModelId).distinct().collect(Collectors.toList());
        Map<Integer, ModelEntity> modelIdMap = modelService.getModelIdMap(modelIds);
        // 关联产线
        List<Integer> lineIds = devices.stream().map(DeviceEntity::getProductionLineId).distinct().collect(Collectors.toList());
        Map<Integer, String> lineIdNameMap = productionLineService.getIdNameMap(lineIds);
        // 工位
        List<Integer> fids = devices.stream().map(DeviceEntity::getFid).distinct().collect(Collectors.toList());
        Map<Integer, FacilitiesEntity> facIdMap = facilitiesService.facIdMap(fids);
        //
        Map<Integer, List<DeviceEnergyConsumptionEntity>> deviceIdEnergyGroup = energyConsumptions.stream().collect(Collectors.groupingBy(DeviceEnergyConsumptionEntity::getDeviceId));
        Map<Integer, List<DeviceWaterConsumptionEntity>> deviceIdWaterGroup = waterConsumptions.stream().collect(Collectors.groupingBy(DeviceWaterConsumptionEntity::getDeviceId));
        Map<Integer, List<DeviceGasConsumptionEntity>> deviceIdGasGroup = gasConsumptions.stream().collect(Collectors.groupingBy(DeviceGasConsumptionEntity::getDeviceId));
        Map<Integer, List<DeviceCarbonConsumptionEntity>> deviceIdCarbonGroup = carbonConsumptions.stream().collect(Collectors.groupingBy(DeviceCarbonConsumptionEntity::getDeviceId));
        // 附属信息 - 车间
        List<Integer> gids = devices.stream().map(DeviceEntity::getGid).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Integer, String> gidNameMap = gridService.getIdNameMap(gids);
        // 附属信息 - 工作中心
        List<WorkCenterDeviceEntity> workCenterDevices = workCenterDeviceService.lambdaQuery().in(WorkCenterDeviceEntity::getDeviceId, deviceIds).list();
        Map<Integer, Integer> deviceIdWorkCenterIdMap = workCenterDevices.stream().collect(Collectors.toMap(WorkCenterDeviceEntity::getDeviceId, WorkCenterDeviceEntity::getWorkCenterId, (v1, v2) -> v1));
        Collection<Integer> workCenterIds = deviceIdWorkCenterIdMap.values();
        List<WorkCenterEntity> workCenters = CollUtil.isEmpty(workCenterIds)? Collections.emptyList() : workCenterService.listByIds(workCenterIds);
        Map<Integer, String> workCenterIdNameMap = workCenters.stream().filter(e -> e.getName() != null).collect(Collectors.toMap(WorkCenterEntity::getId, WorkCenterEntity::getName));
        //
        List<DeviceTimePeriodEnergyConsumptionEntity> allTimePeriodEnergyConsumptions = deviceTimePeriodEnergyConsumptionService.lambdaQuery().eq(DeviceTimePeriodEnergyConsumptionEntity::getRecordDate, dailyVO.getRecordTime()).list();
        Map<Integer, List<DeviceTimePeriodEnergyConsumptionEntity>> timePeriodEnergyConsumptionGroup = allTimePeriodEnergyConsumptions.stream().collect(Collectors.groupingBy(DeviceTimePeriodEnergyConsumptionEntity::getDeviceId));

        List<MetricsDeviceConsumptionDailyEntity> results = devices.stream().map(device -> {
            Integer deviceId = device.getDeviceId();
            Integer gid = device.getGid();
            ModelEntity model = modelIdMap.get(device.getModelId());
            FacilitiesEntity facilities = facIdMap.get(device.getFid());
            Integer workCenterId = deviceIdWorkCenterIdMap.get(deviceId);
            String workCenterName = workCenterIdNameMap.get(workCenterId);
            double energyConsumption = deviceIdEnergyGroup.getOrDefault(deviceId, Collections.emptyList()).stream().map(DeviceEnergyConsumptionEntity::getConsumption).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
            double waterConsumption = deviceIdWaterGroup.getOrDefault(deviceId, Collections.emptyList()).stream().map(DeviceWaterConsumptionEntity::getConsumption).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
            double gasConsumption = deviceIdGasGroup.getOrDefault(deviceId, Collections.emptyList()).stream().map(DeviceGasConsumptionEntity::getConsumption).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
            double carbonConsumption = deviceIdCarbonGroup.getOrDefault(deviceId, Collections.emptyList()).stream().map(DeviceCarbonConsumptionEntity::getConsumption).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
            // 尖峰平谷
            List<DeviceTimePeriodEnergyConsumptionEntity> timePeriodEnergyConsumptions = timePeriodEnergyConsumptionGroup.getOrDefault(deviceId, Collections.emptyList());
            double energySharpConsumption = timePeriodEnergyConsumptions.stream().filter(e -> EnergyTimePeriodEnum.SHARP.getCode().equals(e.getNameType()) && e.getConsumption() != null)
                    .map(DeviceTimePeriodEnergyConsumptionEntity::getConsumption).reduce(Double::sum).orElse(0d);
            double energyPeakConsumption = timePeriodEnergyConsumptions.stream().filter(e -> EnergyTimePeriodEnum.PEAK.getCode().equals(e.getNameType()) && e.getConsumption() != null)
                    .map(DeviceTimePeriodEnergyConsumptionEntity::getConsumption).reduce(Double::sum).orElse(0d);
            double energyShoulderConsumption = timePeriodEnergyConsumptions.stream().filter(e -> EnergyTimePeriodEnum.SHOULDER.getCode().equals(e.getNameType()) && e.getConsumption() != null)
                    .map(DeviceTimePeriodEnergyConsumptionEntity::getConsumption).reduce(Double::sum).orElse(0d);
            double energyOffPeakConsumption = timePeriodEnergyConsumptions.stream().filter(e -> EnergyTimePeriodEnum.OFF_PEAK.getCode().equals(e.getNameType()) && e.getConsumption() != null)
                    .map(DeviceTimePeriodEnergyConsumptionEntity::getConsumption).reduce(Double::sum).orElse(0d);
            double energyDeepOffPeakConsumption = timePeriodEnergyConsumptions.stream().filter(e -> EnergyTimePeriodEnum.DEEP_OFF_PEAK.getCode().equals(e.getNameType()) && e.getConsumption() != null)
                    .map(DeviceTimePeriodEnergyConsumptionEntity::getConsumption).reduce(Double::sum).orElse(0d);
            return MetricsDeviceConsumptionDailyEntity.builder()
                    .deviceId(deviceId)
                    .deviceCode(device.getDeviceCode())
                    .deviceName(device.getDeviceName())
                    .deviceModelType(Optional.ofNullable(model).map(ModelEntity::getName).orElse(null))
                    .relateLineName(lineIdNameMap.get(device.getProductionLineId()))
                    .relateFacName(Optional.ofNullable(facilities).map(FacilitiesEntity::getFname).orElse(null))
                    .time(dailyVO.getNow())
                    .recordTime(dailyVO.getRecordTime())
                    .energyConsumption(energyConsumption)
                    .waterConsumption(waterConsumption)
                    .gasConsumption(gasConsumption)
                    .carbonConsumption(carbonConsumption)
                    .energySharpConsumption(energySharpConsumption)
                    .energyPeakConsumption(energyPeakConsumption)
                    .energyShoulderConsumption(energyShoulderConsumption)
                    .energyOffPeakConsumption(energyOffPeakConsumption)
                    .energyDeepOffPeakConsumption(energyDeepOffPeakConsumption)
                    .gid(gid)
                    .gname(gidNameMap.get(gid))
                    .workCenterId(workCenterId)
                    .workCenterName(workCenterName)
                    .build();
        }).collect(Collectors.toList());

        metricsDeviceConsumptionDailyService.saveOrUpdateBatchByUnique(results);
        targetAlarmService.triggerAlarmInner(targetModel, results);
    }
}
