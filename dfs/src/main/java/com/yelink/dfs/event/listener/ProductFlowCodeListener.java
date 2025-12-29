package com.yelink.dfs.event.listener;

import com.yelink.dfs.constant.target.TargetConst;
import com.yelink.dfs.entity.code.dto.ProductFlowCodeEndDTO;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.device.progress.DeviceProgressParamDetailDocument;
import com.yelink.dfs.entity.device.progress.DeviceProgressParamDocument;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.TargetDictEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsDeviceOeeEntity;
import com.yelink.dfs.event.ProductFlowCodeEndEvent;
import com.yelink.dfs.mapper.device.IndicatorMapper;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.device.IndicatorService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.target.TargetDictService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfs.service.target.metrics.MetricsDeviceOeeService;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.MathUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.context.ApplicationListener;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * @author idea
 */
@Slf4j
@Component
public class ProductFlowCodeListener implements ApplicationListener<ProductFlowCodeEndEvent> {

    @Resource
    private MongoTemplate mongoTemplate;
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private ProductionLineService productionLineService;
    @Resource
    private DeviceService deviceService;
    @Resource
    private TargetModelService targetModelService;
    @Resource
    private TargetDictService targetDictService;
    @Resource
    private IndicatorService indicatorService;
    @Resource
    private IndicatorMapper indicatorMapper;
    @Resource
    private MetricsDeviceOeeService metricsDeviceOeeService;
    @Resource
    private WorkOrderBasicUnitRelationService workOrderBasicUnitRelationService;

    @Override
    @Async("device-exec")
    public void onApplicationEvent(ProductFlowCodeEndEvent event) {
        ProductFlowCodeEndDTO flowCode = event.getDto();
        Date startTime = flowCode.getStartTime();
        Date endTime = flowCode.getEndTime();
        if(startTime == null || endTime == null) {
            log.warn("'过站记录'不满足'设备加工参数', 本次放弃操作");
            return;
        }
        String workOrderNumber = flowCode.getRelationNumber();
        WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
        // 找到设备
        WorkCenterTypeEnum centerTypeEnum = WorkCenterTypeEnum.getByCode(workOrder.getWorkCenterType());
        if(centerTypeEnum == null) {
            log.warn("生产基本单元类型有误, 本次放弃操作");
            return;
        }
        List<DeviceEntity> devices;
        switch (centerTypeEnum) {
            case LINE:
                devices = productionLineService.getWorkOrderDeviceList(workOrderNumber);
                break;
            case DEVICE:
                List<Integer> deviceIds = workOrderBasicUnitRelationService.getDeviceIds(workOrderNumber, null);
                devices = CollectionUtils.isEmpty(deviceIds)? Collections.emptyList() : deviceService.listByIds(deviceIds);
                break;
            default:
                log.warn("工单关联的工作中心类型不为设备或产线， 本次不计算");
                return;
        }

        if(CollectionUtils.isEmpty(devices)) {
            log.warn("工单:{} 下没有相关设备, 本次放弃操作", workOrderNumber);
            return;
        }
        Date now = new Date();
        // 找指标
        List<TargetDictEntity> dictEntities = targetDictService.lambdaQuery().eq(TargetDictEntity::getModelType, ModelEnum.DEVICE.getType()).list();
        List<String> targetNames = dictEntities.stream().map(TargetDictEntity::getTargetName).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(targetNames)) {
            log.warn("工单:{}, 设备组:{} 下没有相关指标定义, 本次放弃操作", workOrderNumber, devices);
            return;
        }
        List<Integer> modelIds = devices.stream().map(DeviceEntity::getModelId).distinct().collect(Collectors.toList());
        List<TargetModelEntity> allTargets = targetModelService.lambdaQuery()
                .in(TargetModelEntity::getTargetName, targetNames)
                .in(TargetModelEntity::getModelId, modelIds)
                .list();
        if(CollectionUtils.isEmpty(allTargets)) {
            log.warn("工单:{}, 设备组:{} 下没有相关指标, 本次放弃操作", workOrderNumber, devices);
            return;
        }
        Map<Integer, List<TargetModelEntity>> modelIdGroup = allTargets.stream().collect(Collectors.groupingBy(TargetModelEntity::getModelId));
        for (DeviceEntity device: devices) {
            List<TargetModelEntity> targets = modelIdGroup.get(device.getModelId());
            String starTimeStr = DateUtil.dateTimeStr(startTime);
            String endTimeStr = DateUtil.dateTimeStr(endTime);
            for(TargetModelEntity target: targets) {
                String targetName = target.getTargetName();
                IndicatorEntityDTO tableParam = indicatorService.getFieldNameAndTableName(targetName);
                if(tableParam == null) {
                    log.warn("工单:{}, 设备:{} ,指标:{} 不存在指标记录表, 本次放弃操作", workOrderNumber, device, targetName);
                    continue;
                }
                List<IndicatorEntityDTO> records = getTargetValue(device, starTimeStr, endTimeStr, tableParam);
                if(CollectionUtils.isEmpty(records)) {
                    log.warn("工单:{}, 设备:{} ,指标:{} 在当前时间内：{}-{}没有指标值, 本次放弃操作", workOrderNumber, device, targetName, starTimeStr, endTimeStr);
                    continue;
                }
                DeviceProgressParamDocument param = DeviceProgressParamDocument.builder()
                        .productFlowCode(flowCode.getProductFlowCode())
                        .produreId(flowCode.getProdureId())
                        .deviceId(device.getDeviceId())
                        .deviceCode(device.getDeviceCode())
                        .deviceModelId(device.getModelId())
                        .materialCode(flowCode.getMaterialCode())
                        .materialName(flowCode.getMaterialName())
                        .workOrderNumber(workOrderNumber)
                        .productOrderNumber(workOrder.getProductOrderNumber())
                        .saleOrderNumber(workOrder.getSaleOrderNumber())
                        .workCenterId(workOrder.getWorkCenterId())
                        .workCenterName(workOrder.getWorkCenterName())
                        .targetName(targetName)
                        .startTime(startTime)
                        .endTime(endTime)
                        .createTime(now)
                        .build();
                List<Double> calList = null;
                try {
                    calList = records.stream().map(IndicatorEntityDTO::getDataVal)
                            .filter(Objects::nonNull)
                            .map(Double::parseDouble)
                            .collect(Collectors.toList());
                }catch (Exception e) {
                    log.warn("指标值转换数值异常, 当前不记录计算值");
                }
                if(CollectionUtils.isNotEmpty(calList)) {
                    double max = calList.stream().reduce(Double::max).orElse(0d);
                    double min = calList.stream().reduce(Double::min).orElse(0d);
                    double average = calList.stream().mapToDouble(Double::doubleValue).average().orElse(0d);
                    double median = MathUtil.calculateMedian(calList);
                    param.setMax(max);
                    param.setMin(min);
                    param.setAverage(average);
                    param.setMedian(median);
                }
                DeviceProgressParamDocument mainRaw = mongoTemplate.insert(param);
                List<DeviceProgressParamDetailDocument> attachRows = records.stream().map(e -> DeviceProgressParamDetailDocument.builder()
                        .parentId(mainRaw.getId())
                        .targetName(targetName)
                        .value(e.getDataVal())
                        .recordTime(DateUtil.parse(e.getTime(), DateUtil.DATETIME_FORMAT))
                        .build()
                ).collect(Collectors.toList());
                mongoTemplate.insertAll(attachRows);
            }
        }

    }

    private List<IndicatorEntityDTO> getTargetValue(DeviceEntity device, String starTimeStr, String endTimeStr, IndicatorEntityDTO tableParam) {
        if(TargetConst.DEVICE_OEE.equals(tableParam.getTableName())) {
            List<MetricsDeviceOeeEntity> deviceOeeList = metricsDeviceOeeService.lambdaQuery()
                    .eq(MetricsDeviceOeeEntity::getDeviceId, device.getDeviceId())
                    .ge(MetricsDeviceOeeEntity::getCreateTime, starTimeStr)
                    .ge(MetricsDeviceOeeEntity::getCreateTime, endTimeStr)
                    .list();
            return deviceOeeList.stream().map(e -> IndicatorEntityDTO.builder()
                    .time(DateUtil.dateTimeStr(e.getCreateTime()))
                    .dataVal(e.getOee().toString())
                    .build()
            ).collect(Collectors.toList());

        }else {
            return indicatorMapper.getRecords(device.getDeviceId(), tableParam.getTableName(), tableParam.getFieldName(), starTimeStr, endTimeStr, null);
        }
    }


}
