package com.yelink.dfs.open.v1.ocs.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Maps;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.code.MaintainTypeEnum;
import com.yelink.dfs.constant.screen.TimeRangeEnum;
import com.yelink.dfs.constant.target.TargetAlarmLevelEnum;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.entity.capacity.CapacityEntity;
import com.yelink.dfs.entity.capacity.dto.CapacityGetDTO;
import com.yelink.dfs.entity.capacity.dto.ProductionResourceDTO;
import com.yelink.dfs.entity.capacity.vo.CapacityVO;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.WorkCenterDeviceEntity;
import com.yelink.dfs.entity.model.WorkCenterDeviceRelevanceEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitRelationEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.WorkOrderOpenSelectExtendDTO;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.screen.dto.UnqualifiedSummaryDTO;
import com.yelink.dfs.entity.screen.vo.LineDirectAccessHourlyItemVO;
import com.yelink.dfs.entity.screen.vo.LineDirectAccessHourlyVO;
import com.yelink.dfs.entity.screen.vo.LineProductionVO;
import com.yelink.dfs.entity.screen.vo.MaterialDefectSummaryItemVO;
import com.yelink.dfs.entity.screen.vo.MaterialDefectSummaryVO;
import com.yelink.dfs.entity.screen.vo.UnqualifiedVO;
import com.yelink.dfs.entity.screen.vo.WorkOrderDeviceVO;
import com.yelink.dfs.entity.screen.vo.WorkOrderProductionPlanVO;
import com.yelink.dfs.entity.target.metrics.MetricsDeviceOeeEntity;
import com.yelink.dfs.entity.target.metrics.MetricsLineDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsLineMaterialDefectDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsQualityLineMaterialDefectDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderHourlyEntity;
import com.yelink.dfs.manager.cube.CubeDTO;
import com.yelink.dfs.manager.cube.CubeQueryDTO;
import com.yelink.dfs.manager.cube.YelinkCubeJsInterface;
import com.yelink.dfs.mapper.order.WorkOrderMapper;
import com.yelink.dfs.open.v1.aksk.ams.ExtProductOrderInterface;
import com.yelink.dfs.open.v1.ocs.constant.DeviceProductionEnum;
import com.yelink.dfs.open.v1.ocs.dto.LineProductionDTO;
import com.yelink.dfs.open.v1.ocs.dto.LineProductionSelectDTO;
import com.yelink.dfs.open.v1.ocs.dto.LineUnqualifiedSelectDTO;
import com.yelink.dfs.open.v1.ocs.dto.MaintainCountSelectDTO;
import com.yelink.dfs.open.v1.ocs.dto.WorkOrderScreenListDTO;
import com.yelink.dfs.open.v1.ocs.dto.WorkOrderScreenPageDTO;
import com.yelink.dfs.open.v1.ocs.dto.WorkOrderScreenSelectDTO;
import com.yelink.dfs.service.alarm.AlarmService;
import com.yelink.dfs.service.capacity.CapacityService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.maintain.MaintainRecordService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.AreaService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.model.WorkCenterDeviceRelevanceService;
import com.yelink.dfs.service.model.WorkCenterDeviceService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfs.service.order.WorkOrderExtendService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.target.metrics.MetricsDeviceOeeService;
import com.yelink.dfs.service.target.metrics.MetricsLineDailyService;
import com.yelink.dfs.service.target.metrics.MetricsLineMaterialDefectDailyService;
import com.yelink.dfs.service.target.metrics.MetricsQualityLineMaterialDefectDailyService;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrderDailyService;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrderHourlyService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.dto.MyPage;
import com.yelink.dfscommon.entity.ams.ProductOrderEntity;
import com.yelink.dfscommon.entity.ams.ProductOrderMaterialEntity;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.MathUtil;
import com.yelink.dfscommon.utils.NullableDouble;
import com.yelink.dfscommon.vo.TopItemVO;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
@Slf4j
@Service
@AllArgsConstructor
public class WorkOrderScreenServiceImpl implements WorkOrderScreenService {

    private YelinkCubeJsInterface cubeJsInterface;
    private WorkOrderService workOrderService;
    private MaterialService materialService;
    private CapacityService capacityService;
    private DictService dictService;
    private FacilitiesService facilitiesService;
    private RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService;
    private ExtProductOrderInterface extProductOrderInterface;
    private MetricsWorkOrderDailyService metricsWorkOrderDailyService;
    private final MetricsDeviceOeeService metricsDeviceOeeService;
    private final MetricsLineDailyService metricsLineDailyService;
    private final MetricsQualityLineMaterialDefectDailyService metricsQualityLineMaterialDefectDailyService;
    private final DeviceService deviceService;
    private final ProductionLineService productionLineService;
    private final AlarmService alarmService;
    private final MaintainRecordService maintainRecordService;
    private final MetricsLineMaterialDefectDailyService metricsLineMaterialDefectDailyService;
    private final MetricsWorkOrderHourlyService metricsWorkOrderHourlyService;
    private final WorkCenterDeviceService workCenterDeviceService;
    private final WorkCenterDeviceRelevanceService workCenterDeviceRelevanceService;
    private final WorkOrderBasicUnitRelationService workOrderBasicUnitRelationService;
    private final WorkCenterService workCenterService;
    private final AreaService areaService;
    private WorkOrderExtendService workOrderExtendService;



    /**
     * 查询列表数据
     *
     * @param selectDTO
     * @return
     */
    @Override
    public WorkOrderScreenListDTO getWorkOrderList(WorkOrderScreenSelectDTO selectDTO) {
        List<String> workOrderNumbers = new ArrayList<>();
        if (StringUtils.isNotBlank(selectDTO.getLineIds()) || StringUtils.isNotBlank(selectDTO.getStates())) {
            workOrderNumbers = workOrderService.lambdaQuery()
                    .select(WorkOrderEntity::getWorkOrderNumber)
                    .in(StringUtils.isNotBlank(selectDTO.getStates()), WorkOrderEntity::getState, StringUtils.isNotBlank(selectDTO.getStates()) ? Arrays.stream(selectDTO.getStates().split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList()) : null)
                    .in(StringUtils.isNotBlank(selectDTO.getLineIds()), WorkOrderEntity::getLineId, StringUtils.isNotBlank(selectDTO.getLineIds()) ? Arrays.stream(selectDTO.getLineIds().split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList()) : null)
                    .list()
                    .stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(workOrderNumbers)) {
                return WorkOrderScreenListDTO.builder().page(new Page<>()).build();
            }
        }
        String nowDate = LocalDateTime.of(LocalDate.now(), LocalTime.MIN).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
        //筛选条件
        List<CubeQueryDTO.Filter> filters = CubeQueryDTO.Filter.queryBuilder()
                .equals(!CollectionUtils.isEmpty(workOrderNumbers), MetricsWorkOrderDailyEntity::getWorkOrderNumber, workOrderNumbers.toArray())
                .equals(true, MetricsWorkOrderDailyEntity::getRecordDate, nowDate)
                .notEquals(true, MetricsWorkOrderDailyEntity::getPlanQuantity, 0)
                .queryBuild();
        //查询维度
        List<String> dimensions = new ArrayList<>();
        dimensions.add(ColumnUtil.getTableNameJoinFieldName(MetricsWorkOrderDailyEntity::getWorkOrderNumber));
        dimensions.add(ColumnUtil.getTableNameJoinFieldName(MetricsWorkOrderDailyEntity::getRecordDate));
        //衡量字段
        List<String> measures = new ArrayList<>();
        measures.add(ColumnUtil.getTableNameJoinFieldName(MetricsWorkOrderDailyEntity::getPlanQuantity));
        measures.add(ColumnUtil.getTableNameJoinFieldName(MetricsWorkOrderDailyEntity::getProduceQuantity));
        measures.add(ColumnUtil.getTableNameJoinFieldName(MetricsWorkOrderDailyEntity::getUnqualifiedQuantity));
        measures.add(ColumnUtil.getTableNameJoinFieldName(MetricsWorkOrderDailyEntity::getDirectAccessQuantity));
//        measures.add(ColumnUtil.getTableNameJoinFieldName(MetricsWorkOrderDailyEntity::getWorkingPeopleQuantity));
//        measures.add(ColumnUtil.getTableNameJoinFieldName(MetricsWorkOrderDailyEntity::getActualWorkingHour));
        measures.add(ColumnUtil.getTableNameJoinFieldName(MetricsWorkOrderDailyEntity::getTheoryWorkingHour));
//        measures.add(ColumnUtil.getTableNameJoinFieldName(MetricsWorkOrderDailyEntity::getProductEfficiencyRate));
//        measures.add(ColumnUtil.getTableNameJoinFieldName(MetricsWorkOrderDailyEntity::getAchievements));
        //排序
        List<String> orders = getOrders(MetricsWorkOrderDailyEntity::getRecordDate, "desc");
        //构造入参
        CubeQueryDTO queryDTO = new CubeQueryDTO(measures, dimensions, filters, Collections.singletonList(orders),
                selectDTO.getCurrent(), selectDTO.getSize());
        //请求接口
        CubeDTO data = cubeJsInterface.getData(queryDTO);
        List<CubeDTO.CuberResultDTO> results = data.getResults();
        //处理分页
        Page<WorkOrderScreenPageDTO> page = selectDTO.getCurrent() == null || selectDTO.getSize() == null ?
                new Page<>() : new Page<>(selectDTO.getCurrent(), selectDTO.getSize());
        List<WorkOrderScreenPageDTO> entities = new ArrayList<>();
        for (CubeDTO.CuberResultDTO resultDTO : results) {
            List<JSONObject> result = resultDTO.getData();
            if (!CollectionUtils.isEmpty(result)) {
                entities = result.stream().map(o -> CubeDTO.convertToEntity(o, WorkOrderScreenPageDTO.class)).collect(Collectors.toList());
            }
            if (resultDTO.getTotal() != null) {
                page.setTotal(resultDTO.getTotal());
            }
        }
        setFiledValuesForList(entities);
        page.setRecords(entities);
        // 今日工单
        return WorkOrderScreenListDTO.builder()
                .page(page)
                .todayOrderCount((int) page.getTotal())
                .build();
    }

    /**
     * 处理字段
     *
     * @param list
     */
    private void setFiledValuesForList(List<WorkOrderScreenPageDTO> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        // 产品名称，产品编号
        Map<String, CapacityEntity> orderCapacityMap = new HashMap<>();
        List<String> workOrderNumbers = list.stream().map(WorkOrderScreenPageDTO::getWorkOrderNumber).distinct().collect(Collectors.toList());
        List<WorkOrderEntity> workOrderEntities = workOrderService.lambdaQuery().in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers).list();
        Map<String, String> orderMaterialMap = workOrderEntities.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, WorkOrderEntity::getMaterialCode));
        Map<String, WorkOrderEntity> workOrderMap = workOrderEntities.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, o -> o));
        List<String> productOrders = workOrderEntities.stream().map(WorkOrderEntity::getProductOrderNumber).distinct().filter(Objects::nonNull).collect(Collectors.toList());
        //查找生产工单关联的生产订单
        List<ProductOrderEntity> listByProductOrderNumbers = extProductOrderInterface.getListByProductOrderNumbers(productOrders);
        Map<String, ProductOrderEntity> productOrderEntityMap = listByProductOrderNumbers.stream().collect(Collectors.toMap(ProductOrderEntity::getProductOrderNumber, p -> p));
        // 获取工单关联的生产基本单元
        Map<String, List<ProductionResourceDTO>> basicUnitMap = workOrderBasicUnitRelationService.lambdaQuery()
                .in(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber, workOrderNumbers)
                .list().stream()
                .collect(Collectors.groupingBy(
                        WorkOrderBasicUnitRelationEntity::getWorkOrderNumber,
                        Collectors.mapping(
                                entity -> ProductionResourceDTO.builder()
                                        .workCenterType(entity.getWorkCenterType())
                                        .productionBasicUnitId(entity.getProductionBasicUnitId())
                                        .build(),
                                Collectors.toList()
                        )
                ));
        // 查询工单关联的关联资源
        Map<Integer, List<ProductionResourceDTO>> relatedResourceMap = capacityService.getRelatedResourceByWorkOrder(workOrderNumbers);
        for (WorkOrderEntity workOrderEntity : workOrderEntities) {
            CapacityGetDTO selectDTO = CapacityGetDTO.builder()
                    .materialCode(workOrderEntity.getMaterialCode())
                    .workCenterId(workOrderEntity.getWorkCenterId())
                    .mainResourceDTOS(basicUnitMap.get(workOrderEntity.getWorkOrderNumber()))
                    .relatedResourceDTOS(relatedResourceMap.get(workOrderEntity.getWorkOrderId()))
                    .build();
            CapacityEntity capacity = capacityService.getCapacity(selectDTO);
            orderCapacityMap.put(workOrderEntity.getWorkOrderNumber(), capacity);
        }
        Map<String, String> materialMap = new HashMap<>();
        // 物料名称
        if (!CollectionUtils.isEmpty(orderMaterialMap)) {
            List<MaterialEntity> materialEntities = materialService.lambdaQuery().in(MaterialEntity::getCode, orderMaterialMap.values()).list();
            materialMap = materialEntities.stream().collect(Collectors.toMap(MaterialEntity::getCode, MaterialEntity::getName));
        }
        for (WorkOrderScreenPageDTO dto : list) {
            String workOrderNumber = dto.getWorkOrderNumber();
            if (orderMaterialMap.containsKey(workOrderNumber)) {
                WorkOrderEntity workOrderEntity = workOrderMap.get(workOrderNumber);
                dto.setMaterialCode(workOrderEntity.getMaterialCode());
                dto.setProductOrderNumber(workOrderEntity.getProductOrderNumber());
                dto.setState(workOrderEntity.getState());
                dto.setStateName(WorkOrderStateEnum.getNameByCode(workOrderEntity.getState()));
                //物料名称
                if (materialMap.containsKey(workOrderEntity.getMaterialCode())) {
                    dto.setMaterialName(materialMap.get(workOrderEntity.getMaterialCode()));
                }
                //产能
                CapacityEntity capacityEntity = orderCapacityMap.get(workOrderNumber);
                if (capacityEntity != null) {
                    dto.setCapacity(capacityEntity.getCapacity());
                    dto.setTheoryStaffNum(capacityEntity.getTheoryStaffNum());
                }
                //新增字段： 产线   生产订单号  计划完成日期 实际开始日期 备注  订单进度（生产数量/计划生产数量）
                dto.setLineName(workOrderEntity.getLineName());
                ProductOrderEntity productOrderEntity = productOrderEntityMap.get(dto.getProductOrderNumber());
                if (Objects.nonNull(productOrderEntity)) {
                    ProductOrderMaterialEntity productOrderMaterial = productOrderEntity.getProductOrderMaterial();
                    if (Objects.nonNull(productOrderMaterial)) {
                        dto.setActualProductStartTime(productOrderMaterial.getActualProductStartTime());
                        dto.setPlanProductEndTime(productOrderMaterial.getPlanProductEndTime());
                        dto.setRemark(productOrderMaterial.getRemark());
                        Double planQuantity = productOrderMaterial.getPlanQuantity();
                        Double finishCount = productOrderMaterial.getFinishCount();
                        if (planQuantity != 0) {
                            dto.setOrderFulfillmentRate(MathUtil.divideDouble(finishCount, planQuantity, 3));
                        }
                    }
                }
            }
            //计划达成率=今日完成/今日计划 不良数 直通率=今日完成/(今日完成+直通率)
            Double planQuantity = dto.getPlanQuantity();
            double produceQuantity = dto.getProduceQuantity() + (dto.getUnqualifiedQuantity() == null ? 0 : dto.getUnqualifiedQuantity());
            Double completeRate = 0.0;
            Double throughRate = 0.0;
            if (planQuantity != null && planQuantity != 0) {
                completeRate = MathUtil.divideDouble(produceQuantity, planQuantity, 4, RoundingMode.HALF_UP);
            }
            Double directAccessQuantity = dto.getDirectAccessQuantity();
            if (produceQuantity != 0 && directAccessQuantity != null) {
                throughRate = MathUtil.divideDouble(directAccessQuantity, produceQuantity, 4, RoundingMode.HALF_UP);
            }
            dto.setCompleteRate(completeRate);
            dto.setThroughRate(throughRate);
        }
    }

    private List<String> getOrders(SFunction<MetricsWorkOrderDailyEntity, ?> function, String sort) {
        List<String> orders = new ArrayList<>();
        orders.add(ColumnUtil.getTableNameJoinFieldName(function));
        orders.add(sort);
        return orders;
    }


    /**
     * 当天达成率
     *
     * @param lineIds
     * @param lineCodes
     * @return
     */
    @Override
    public WorkOrderScreenPageDTO todayCompleteRate(String lineIds, String lineCodes) {
        List<String> workOrderNumbers = new ArrayList<>();
        List<Integer> lineId = new ArrayList<>();
        if (StringUtils.isNotBlank(lineCodes)) {
            List<ProductionLineEntity> productionLineEntities = productionLineService.lambdaQuery().in(ProductionLineEntity::getProductionLineCode, Arrays.asList(lineCodes.split(Constant.SEP))).list();
            if (!CollectionUtils.isEmpty(productionLineEntities)) {
                lineId = productionLineEntities.stream().map(ProductionLineEntity::getProductionLineId).collect(Collectors.toList());
            }
        }
        if (StringUtils.isNotBlank(lineIds)) {
            lineId.addAll(Arrays.asList(lineIds.split(Constant.SEP)).stream().map(Integer::valueOf).collect(Collectors.toList()));
        }
        if (!CollectionUtils.isEmpty(lineId)) {
            List<WorkOrderEntity> orderEntities = workOrderService.lambdaQuery()
                    .select(WorkOrderEntity::getWorkOrderNumber)
                    .in(WorkOrderEntity::getLineId, lineId)
                    .list();
            workOrderNumbers = orderEntities.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(workOrderNumbers)) {
                return null;
            }
        }
        String nowDate = LocalDateTime.of(LocalDate.now(), LocalTime.MIN).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
        //筛选条件
        List<CubeQueryDTO.Filter> filters = CubeQueryDTO.Filter.queryBuilder()
                .equals(!CollectionUtils.isEmpty(workOrderNumbers), MetricsWorkOrderDailyEntity::getWorkOrderNumber, workOrderNumbers.toArray())
                .equals(true, MetricsWorkOrderDailyEntity::getRecordDate, nowDate)
                .notEquals(true, MetricsWorkOrderDailyEntity::getPlanQuantity, 0)
                .queryBuild();
        //查询维度
        List<String> dimensions = new ArrayList<>();
        dimensions.add(ColumnUtil.getTableNameJoinFieldName(MetricsWorkOrderDailyEntity::getRecordDate));
        //衡量字段
        List<String> measures = new ArrayList<>();
        measures.add(ColumnUtil.getTableNameJoinFieldName(MetricsWorkOrderDailyEntity::getPlanQuantity));
        measures.add(ColumnUtil.getTableNameJoinFieldName(MetricsWorkOrderDailyEntity::getProduceQuantity));
        //构造入参
        CubeQueryDTO queryDTO = new CubeQueryDTO(measures, dimensions, filters, new ArrayList<>());
        //请求接口
        CubeDTO data = cubeJsInterface.getData(queryDTO);
        List<CubeDTO.CuberResultDTO> results = data.getResults();
        List<WorkOrderScreenPageDTO> dtos = new ArrayList<>();
        for (CubeDTO.CuberResultDTO resultDTO : results) {
            List<JSONObject> result = resultDTO.getData();
            if (!CollectionUtils.isEmpty(result)) {
                dtos = result.stream().map(o -> CubeDTO.convertToEntity(o, WorkOrderScreenPageDTO.class)).collect(Collectors.toList());
            }
        }
        for (WorkOrderScreenPageDTO dto : dtos) {
            Double planQuantity = dto.getPlanQuantity();
            Double produceQuantity = dto.getProduceQuantity();
            Double completeRate = null;
            if (planQuantity != null && planQuantity != 0 && produceQuantity != null) {
                completeRate = MathUtil.divideDouble(produceQuantity, planQuantity, 4, RoundingMode.HALF_UP);
            }
            dto.setCompleteRate(completeRate);
        }
        return CollectionUtils.isEmpty(dtos) ? null : dtos.get(0);
    }

    /**
     * 当天直通率率
     *
     * @param lineIds
     * @param lineCodes
     * @return
     */
    @Override
    public WorkOrderScreenPageDTO todayThroughRate(String lineIds, String lineCodes) {
        List<String> workOrderNumbers = new ArrayList<>();
        List<Integer> lineId = new ArrayList<>();
        if (StringUtils.isNotBlank(lineCodes)) {
            List<ProductionLineEntity> productionLineEntities = productionLineService.lambdaQuery().in(ProductionLineEntity::getProductionLineCode, Arrays.asList(lineCodes.split(Constant.SEP))).list();
            if (!CollectionUtils.isEmpty(productionLineEntities)) {
                lineId = productionLineEntities.stream().map(ProductionLineEntity::getProductionLineId).collect(Collectors.toList());
            }
        }
        if (StringUtils.isNotBlank(lineIds)) {
            lineId.addAll(Arrays.asList(lineIds.split(Constant.SEP)).stream().map(Integer::valueOf).collect(Collectors.toList()));
        }
        if (!CollectionUtils.isEmpty(lineId)) {
            List<WorkOrderEntity> orderEntities = workOrderService.lambdaQuery()
                    .select(WorkOrderEntity::getWorkOrderNumber)
                    .in(WorkOrderEntity::getLineId, lineId)
                    .list();
            workOrderNumbers = orderEntities.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(workOrderNumbers)) {
                return null;
            }
        }
        String nowDate = LocalDateTime.of(LocalDate.now(), LocalTime.MIN).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
        //筛选条件
        List<CubeQueryDTO.Filter> filters = CubeQueryDTO.Filter.queryBuilder()
                .equals(!CollectionUtils.isEmpty(workOrderNumbers), MetricsWorkOrderDailyEntity::getWorkOrderNumber, workOrderNumbers.toArray())
                .equals(true, MetricsWorkOrderDailyEntity::getRecordDate, nowDate)
                .queryBuild();
        //查询维度
        List<String> dimensions = new ArrayList<>();
        dimensions.add(ColumnUtil.getTableNameJoinFieldName(MetricsWorkOrderDailyEntity::getRecordDate));
        //衡量字段
        List<String> measures = new ArrayList<>();
        measures.add(ColumnUtil.getTableNameJoinFieldName(MetricsWorkOrderDailyEntity::getProduceQuantity));
        measures.add(ColumnUtil.getTableNameJoinFieldName(MetricsWorkOrderDailyEntity::getUnqualifiedQuantity));
        measures.add(ColumnUtil.getTableNameJoinFieldName(MetricsWorkOrderDailyEntity::getDirectAccessQuantity));
        //构造入参
        CubeQueryDTO queryDTO = new CubeQueryDTO(measures, dimensions, filters, new ArrayList<>());
        //请求接口
        CubeDTO data = cubeJsInterface.getData(queryDTO);
        List<CubeDTO.CuberResultDTO> results = data.getResults();
        List<WorkOrderScreenPageDTO> dtos = new ArrayList<>();
        for (CubeDTO.CuberResultDTO resultDTO : results) {
            List<JSONObject> result = resultDTO.getData();
            if (!CollectionUtils.isEmpty(result)) {
                dtos = result.stream().map(o -> CubeDTO.convertToEntity(o, WorkOrderScreenPageDTO.class)).collect(Collectors.toList());
            }
        }
        for (WorkOrderScreenPageDTO dto : dtos) {
            Double produceQuantity = dto.getProduceQuantity() + (dto.getUnqualifiedQuantity() == null ? 0 : dto.getUnqualifiedQuantity());
            Double throughRate = 0.0;
            Double directAccessQuantity = dto.getDirectAccessQuantity();
            if (produceQuantity != 0 && directAccessQuantity != null) {
                throughRate = MathUtil.divideDouble(directAccessQuantity, produceQuantity, 4, RoundingMode.HALF_UP);
            }
            dto.setThroughRate(throughRate);
        }
        return CollectionUtils.isEmpty(dtos) ? null : dtos.get(0);
    }

    /**
     * 七日产量&直通率
     *
     * @param lineIds
     * @return
     */
    @Override
    public List<WorkOrderScreenPageDTO> sevenDaysThroughRate(String lineIds) {
        List<String> workOrderNumbers = new ArrayList<>();
        if (StringUtils.isNotBlank(lineIds)) {
            List<WorkOrderEntity> orderEntities = workOrderService.lambdaQuery()
                    .select(WorkOrderEntity::getWorkOrderNumber)
                    .in(WorkOrderEntity::getLineId, Arrays.asList(lineIds.split(Constant.SEP)))
                    .list();
            workOrderNumbers = orderEntities.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(workOrderNumbers)) {
                return new ArrayList<>();
            }
        }
        String nowDate = LocalDateTime.of(LocalDate.now(), LocalTime.MIN).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
        String lastSevenDay = LocalDateTime.of(LocalDate.now().minusDays(6), LocalTime.MIN).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
        //筛选条件
        List<CubeQueryDTO.Filter> filters = CubeQueryDTO.Filter.queryBuilder()
                .equals(!CollectionUtils.isEmpty(workOrderNumbers), MetricsWorkOrderDailyEntity::getWorkOrderNumber, workOrderNumbers.toArray())
                .inDateRange(true, MetricsWorkOrderDailyEntity::getRecordDate, lastSevenDay, nowDate)
                .queryBuild();
        //查询维度
        List<String> dimensions = new ArrayList<>();
        dimensions.add(ColumnUtil.getTableNameJoinFieldName(MetricsWorkOrderDailyEntity::getRecordDate));
        //衡量字段
        List<String> measures = new ArrayList<>();
        measures.add(ColumnUtil.getTableNameJoinFieldName(MetricsWorkOrderDailyEntity::getProduceQuantity));
        measures.add(ColumnUtil.getTableNameJoinFieldName(MetricsWorkOrderDailyEntity::getDirectAccessQuantity));
        measures.add(ColumnUtil.getTableNameJoinFieldName(MetricsWorkOrderDailyEntity::getUnqualifiedQuantity));
        //排序
        List<String> orders = getOrders(MetricsWorkOrderDailyEntity::getRecordDate, "asc");
        //构造入参
        CubeQueryDTO queryDTO = new CubeQueryDTO(measures, dimensions, filters, Collections.singletonList(orders));
        //请求接口
        CubeDTO data = cubeJsInterface.getData(queryDTO);
        List<CubeDTO.CuberResultDTO> results = data.getResults();
        List<WorkOrderScreenPageDTO> dtos = new ArrayList<>();
        for (CubeDTO.CuberResultDTO resultDTO : results) {
            List<JSONObject> result = resultDTO.getData();
            if (!CollectionUtils.isEmpty(result)) {
                dtos = result.stream().map(o -> CubeDTO.convertToEntity(o, WorkOrderScreenPageDTO.class)).collect(Collectors.toList());
            }
        }
        for (WorkOrderScreenPageDTO dto : dtos) {
            Double produceQuantity = dto.getProduceQuantity() + (dto.getUnqualifiedQuantity() == null ? 0 : dto.getUnqualifiedQuantity());
            Double directAccessQuantity = dto.getDirectAccessQuantity();
            Double throughRate = 0.0;
            if (produceQuantity != 0 && directAccessQuantity != null) {
                throughRate = MathUtil.divideDouble(directAccessQuantity, produceQuantity, 4, RoundingMode.HALF_UP);
            }
            dto.setThroughRate(throughRate);
        }
        return dtos;
    }

    /**
     * @return
     */
    @Override
    public Page<LineProductionDTO> todayLineProduction(LineProductionSelectDTO selectDTO) {
        Date startDate = TimeRangeEnum.getStartTime(selectDTO.getTimeRange());
        Date endDate = TimeRangeEnum.getEndTime(selectDTO.getTimeRange());

        List<MetricsWorkOrderDailyEntity> dtos = metricsWorkOrderDailyService.lambdaQuery()
                .between(MetricsWorkOrderDailyEntity::getRecordDate, startDate, endDate)
                .and(queryWrapper -> queryWrapper.ne(MetricsWorkOrderDailyEntity::getPlanQuantity, 0)
                        .or()
                        .ne(MetricsWorkOrderDailyEntity::getProduceQuantity, 0))
                .list();
        //根据工单查找产线
        List<String> workOrderNumbers = dtos.stream().map(MetricsWorkOrderDailyEntity::getWorkOrderNumber).distinct().collect(Collectors.toList());
        Map<String, Integer> workOrderLineMap = new HashMap<>();
        Map<Integer, String> lineNameMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(workOrderNumbers)) {
            List<WorkOrderEntity> list = workOrderService.lambdaQuery().in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers).list();
            workOrderLineMap = list.stream().filter(o -> o.getLineId() != null).collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, WorkOrderEntity::getLineId));
            lineNameMap = list.stream().filter(o -> o.getLineId() != null).collect(Collectors.toMap(WorkOrderEntity::getLineId, WorkOrderEntity::getLineName, (o1, o2) -> o2));
        }
        if (CollectionUtils.isEmpty(workOrderLineMap)) {
            return new Page<>();
        }
        //统计计划数，产量
        Map<Integer, Double> linePlanQuantityMap = new HashMap<>(), lineProduceQuantityMap = new HashMap<>();
        for (MetricsWorkOrderDailyEntity dto : dtos) {
            String workOrderNumber = dto.getWorkOrderNumber();
            if (workOrderLineMap.containsKey(workOrderNumber)) {
                Integer lineId = workOrderLineMap.get(workOrderNumber);
                linePlanQuantityMap.merge(lineId, dto.getPlanQuantity(), Double::sum);
                lineProduceQuantityMap.merge(lineId, dto.getProduceQuantity(), Double::sum);
            }
        }
        List<LineProductionDTO> dtos1 = new ArrayList<>();
        Set<Map.Entry<Integer, Double>> entries = linePlanQuantityMap.entrySet();
        for (Map.Entry<Integer, Double> entry : entries) {
            Integer lineId = entry.getKey();
            dtos1.add(LineProductionDTO.builder()
                    .lineId(lineId)
                    .lineName(lineNameMap.get(lineId))
                    .planQuantity(linePlanQuantityMap.get(lineId))
                    .produceQuantity(lineProduceQuantityMap.get(lineId))
                    .build());
        }
        //对产线进行过滤
        if (StringUtils.isNotBlank(selectDTO.getLineIds())) {
            List<String> lines = Arrays.asList(selectDTO.getLineIds().split(Constant.SEP));
            dtos1 = dtos1.stream().filter(o -> lines.contains(o.getLineId().toString())).collect(Collectors.toList());
        }
        //排序
        dtos1.sort(Comparator.comparing(LineProductionDTO::getLineId));
        //分页
        Page<LineProductionDTO> dtoPage = selectDTO.getCurrent() == null || selectDTO.getSize() == null
                ? new Page<>() : new Page<>(selectDTO.getCurrent(), selectDTO.getSize());
        dtoPage.setTotal(dtos1.size());
        List<LineProductionDTO> collect = dtos1.stream().skip((dtoPage.getCurrent() - 1) * dtoPage.getSize()).limit(dtoPage.getSize()).collect(Collectors.toList());
        dtoPage.setRecords(collect);
        return dtoPage;
    }

    @Override
    public Page<LineProductionDTO> productProduction(LineProductionSelectDTO selectDTO) {
        Date startDate = TimeRangeEnum.getStartTime(selectDTO.getTimeRange());
        Date endDate = TimeRangeEnum.getEndTime(selectDTO.getTimeRange());

        List<MetricsWorkOrderDailyEntity> workOrderDailyRecords = metricsWorkOrderDailyService.lambdaQuery()
                .between(MetricsWorkOrderDailyEntity::getRecordDate, startDate, endDate)
                .and(queryWrapper -> queryWrapper.ne(MetricsWorkOrderDailyEntity::getPlanQuantity, 0)
                        .or()
                        .ne(MetricsWorkOrderDailyEntity::getProduceQuantity, 0))
                .list();
        //根据工单查找产线
        Set<String> workOrderNumbers = workOrderDailyRecords.stream().map(MetricsWorkOrderDailyEntity::getWorkOrderNumber).collect(Collectors.toSet());
        Map<String, String> workOrderMaterialCodeMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(workOrderNumbers)) {
            List<WorkOrderEntity> list = workOrderService.lambdaQuery()
                    .select(WorkOrderEntity::getWorkOrderNumber, WorkOrderEntity::getMaterialCode)
                    .in(StringUtils.isNotBlank(selectDTO.getLineIds()), WorkOrderEntity::getLineId, StringUtils.isNotBlank(selectDTO.getLineIds()) ? Arrays.stream(selectDTO.getLineIds().split(Constants.SEP)).map(Integer::valueOf).collect(Collectors.toList()) : null)
                    .in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers)
                    .list();
            workOrderMaterialCodeMap = list.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, WorkOrderEntity::getMaterialCode));
        }
        if (CollectionUtils.isEmpty(workOrderMaterialCodeMap)) {
            return new Page<>();
        }
        // 物料名称
        List<MaterialEntity> materialEntities = materialService.lambdaQuery().in(MaterialEntity::getCode, workOrderMaterialCodeMap.values()).list();
        Map<String, String> materialCodeNameMap = materialEntities.stream().collect(Collectors.toMap(MaterialEntity::getCode, MaterialEntity::getName));
        //统计计划数，产量
        Map<String, Double> codePlanQuantityMap = new HashMap<>(), codeProduceQuantityMap = new HashMap<>();
        for (MetricsWorkOrderDailyEntity dto : workOrderDailyRecords) {
            String workOrderNumber = dto.getWorkOrderNumber();
            if (workOrderMaterialCodeMap.containsKey(workOrderNumber)) {
                String materialCode = workOrderMaterialCodeMap.get(workOrderNumber);
                codePlanQuantityMap.merge(materialCode, dto.getPlanQuantity(), Double::sum);
                codeProduceQuantityMap.merge(materialCode, dto.getProduceQuantity(), Double::sum);
            }
        }
        List<LineProductionDTO> rets = new ArrayList<>();
        for (Map.Entry<String, Double> entry : codePlanQuantityMap.entrySet()) {
            String materialCode = entry.getKey();
            rets.add(LineProductionDTO.builder()
                    .materialCode(materialCode)
                    .materialName(materialCodeNameMap.get(materialCode))
                    .planQuantity(entry.getValue())
                    .produceQuantity(codeProduceQuantityMap.get(materialCode))
                    .build());
        }
        //分页
        Page<LineProductionDTO> dtoPage = selectDTO.getCurrent() == null || selectDTO.getSize() == null ? new Page<>() : new Page<>(selectDTO.getCurrent(), selectDTO.getSize());
        dtoPage.setTotal(rets.size());
        List<LineProductionDTO> collect = rets.stream().skip((dtoPage.getCurrent() - 1) * dtoPage.getSize()).limit(dtoPage.getSize()).collect(Collectors.toList());
        dtoPage.setRecords(collect);
        return dtoPage;
    }

    /**
     * 今日不良类型分布
     *
     * @param lineIds
     * @param showCount
     * @return
     */
    @Override
    public List<UnqualifiedVO> todayUnqualifiedTypes(String lineIds, Integer showCount, Integer countDay,String workOrderNumber) {
        List<Integer> fids = new ArrayList<>();
        if (StringUtils.isNotBlank(lineIds)) {
            List<String> lineIdList = Arrays.asList(lineIds.split(com.yelink.dfscommon.constant.Constant.SEP));
            List<FacilitiesEntity> facilitiesEntities = facilitiesService.lambdaQuery()
                    .select(FacilitiesEntity::getFid)
                    .in(FacilitiesEntity::getProductionLineId, lineIdList)
                    .list();
            fids = facilitiesEntities.stream().map(FacilitiesEntity::getFid).collect(Collectors.toList());
        }
        //获取当前首班时间
        Date date = dictService.getRecordDate(new Date());
        int num = Objects.isNull(countDay) ? 0 : -countDay;
        Date countDate = DateUtil.addDate(date, num);
        SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATE_FORMAT);
        String dateStr = format.format(date);
        String countStr = format.format(countDate);
        List<RecordWorkOrderUnqualifiedEntity> list = recordWorkOrderUnqualifiedService.lambdaQuery()
                .in(!CollectionUtils.isEmpty(fids), RecordWorkOrderUnqualifiedEntity::getFid, fids)
                .eq(StringUtils.isNotBlank(workOrderNumber),RecordWorkOrderUnqualifiedEntity::getWorkOrderNumber,workOrderNumber)
                .between(RecordWorkOrderUnqualifiedEntity::getRecordDate, countStr, dateStr)
                .list();
        Map<String, List<RecordWorkOrderUnqualifiedEntity>> countMap = list.stream().collect(Collectors.groupingBy(RecordWorkOrderUnqualifiedEntity::getAbnormalName));
        List<UnqualifiedVO> vos = new ArrayList<>();
        Set<Map.Entry<String, List<RecordWorkOrderUnqualifiedEntity>>> entries = countMap.entrySet();
        for (Map.Entry<String, List<RecordWorkOrderUnqualifiedEntity>> entry : entries) {
            String unqualifiedName = entry.getKey();
            List<RecordWorkOrderUnqualifiedEntity> value = entry.getValue();
            //同一个不良类型对流水号去重
            long count = value.stream().map(RecordWorkOrderUnqualifiedEntity::getSequenceId).distinct().count();
            vos.add(UnqualifiedVO.builder().unqualifiedName(unqualifiedName).num(count).build());
        }
        //排序
        vos.sort(Comparator.comparing(UnqualifiedVO::getNum).reversed());
        showCount = showCount == null ? 5 : showCount;
        if (vos.size() > showCount) {
            List<UnqualifiedVO> top5 = vos.stream().limit(showCount).collect(Collectors.toList());
            vos.removeAll(top5);
            long sum = vos.stream().mapToLong(UnqualifiedVO::getNum).sum();
            top5.add(UnqualifiedVO.builder().unqualifiedName("其他").num(sum).build());
            return top5;
        }
        return vos;
    }

    @Override
    public Page<WorkOrderDeviceVO> workOrderDeviceProduction(WorkOrderScreenSelectDTO selectDTO) {
        //2.28需求: 改成以设备为基准进行分页
        if (StringUtils.isEmpty(selectDTO.getIds())) {
            return new Page<>();
        }
        List<Integer> ids = Arrays.stream(selectDTO.getIds().split(Constants.SEP)).map(Integer::valueOf).collect(Collectors.toList());
        // 设备数据
        Page<DeviceEntity> devicePage = new Page<>(selectDTO.getCurrent(), selectDTO.getSize());
        String type = selectDTO.getType();
        if (DeviceProductionEnum.GRID.getCode().equals(type)) {
            deviceService.lambdaQuery().in(DeviceEntity::getGid, ids).page(devicePage);
        } else if (DeviceProductionEnum.WORK_CENTER.getCode().equals(type)) {
            List<Integer> deviceIds = workCenterDeviceService.lambdaQuery().in(WorkCenterDeviceEntity::getWorkCenterId, ids).list()
                    .stream().map(WorkCenterDeviceEntity::getDeviceId).collect(Collectors.toList());
            List<Integer> deviceIds2 = workCenterDeviceRelevanceService.lambdaQuery().in(WorkCenterDeviceRelevanceEntity::getWorkCenterId, ids).list()
                    .stream().map(WorkCenterDeviceRelevanceEntity::getDeviceId).collect(Collectors.toList());
            deviceIds.addAll(deviceIds2);
            if (CollectionUtils.isEmpty(deviceIds)) {
                return new Page<>();
            }
            deviceService.lambdaQuery().in(DeviceEntity::getDeviceId, deviceIds).page(devicePage);
        } else if (DeviceProductionEnum.LINE.getCode().equals(type)) {
            deviceService.lambdaQuery().in(DeviceEntity::getProductionLineId, ids).page(devicePage);
        } else if (DeviceProductionEnum.DEVICE_MODEL.getCode().equals(type)) {
            deviceService.lambdaQuery().in(DeviceEntity::getModelId, ids).page(devicePage);
        }
        List<DeviceEntity> devices = devicePage.getRecords();
        if(CollectionUtils.isEmpty(devices)) {
            return new Page<>();
        }
        List<Integer> deviceIds = devices.stream().map(DeviceEntity::getDeviceId).collect(Collectors.toList());

        // 工单状态： 定死了
        List<Integer> states = Stream.of(WorkOrderStateEnum.INVESTMENT, WorkOrderStateEnum.HANG_UP, WorkOrderStateEnum.FINISHED).map(WorkOrderStateEnum::getCode).collect(Collectors.toList());
        // 工单直接关联设备 或 工单关联资源为设备(可以关联多个设备) 的工单
        List<WorkOrderEntity> allWorkOrders = ((WorkOrderMapper) workOrderService.getBaseMapper()).pageRelateDeviceWorkOrder(states, deviceIds);
        // 按照设备分组
        Map<Integer, List<WorkOrderEntity>> deviceIdWorkOrdersMap = allWorkOrders.stream()
                .filter(e -> e.getStateChangeTime() != null)
                .collect(Collectors.groupingBy(WorkOrderEntity::getDeviceId));
        // 找到分一组状态最新改变的
        Map<Integer, WorkOrderEntity> deviceIdWorkOrderMap = deviceIdWorkOrdersMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                // 这里一定至少有一条
                entry -> entry.getValue().stream().max(Comparator.comparing(WorkOrderEntity::getStateChangeTime)).get()
        ));
        Date recordDate = dictService.getRecordDate(new Date());

        // 设备当天OEE
        Map<Integer, MetricsDeviceOeeEntity> deviceIdOeeMap = metricsDeviceOeeService.lambdaQuery()
                .eq(MetricsDeviceOeeEntity::getRecordDate, recordDate)
                .in(MetricsDeviceOeeEntity::getDeviceId, deviceIds)
                .list().stream().collect(Collectors.toMap(MetricsDeviceOeeEntity::getDeviceId, v -> v, (oldValue, newValue) -> oldValue));
        // 设备告警信息, 只查需要展示的字段
        Map<Integer, List<AlarmEntity>> deviceAlarmsMap = alarmService.lambdaQuery()
                .select(AlarmEntity::getDeviceId, AlarmEntity::getAlarmLevel, AlarmEntity::getAlarmLevelName, AlarmEntity::getAlarmDes, AlarmEntity::getAlarmTime)
                .in(AlarmEntity::getDeviceId, deviceIds)
                .list().stream().collect(Collectors.groupingBy(AlarmEntity::getDeviceId));

        // 工单相关
        Collection<WorkOrderEntity> workOrders = deviceIdWorkOrderMap.values();
        List<String> workOrderNumbers = workOrders.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
        Map<String, MetricsWorkOrderDailyEntity> workOrderDailyMap;
        Map<String, List<RecordWorkOrderUnqualifiedEntity>> workOrderUnqualifiedRecordsMap;
        Map<String, MaterialEntity> materialCodeNameMap;
        // 产能
        List<WorkOrderEntity> workOrderList = new ArrayList<>(workOrders);
        Map<String, CapacityVO> capacityMap = capacityService.getWorkOrderListCapacity(workOrderList);
        if(!CollectionUtils.isEmpty(workOrderNumbers)) {
            // 工单今日产出
            workOrderDailyMap = metricsWorkOrderDailyService.lambdaQuery()
                    .in(MetricsWorkOrderDailyEntity::getWorkOrderNumber, workOrderNumbers)
                    .eq(MetricsWorkOrderDailyEntity::getRecordDate, recordDate)
                    .list().stream().collect(Collectors.toMap(MetricsWorkOrderDailyEntity::getWorkOrderNumber, v -> v, (oldValue, newValue) -> oldValue));
            // 工单不良记录
            workOrderUnqualifiedRecordsMap = recordWorkOrderUnqualifiedService.lambdaQuery()
                    .in(RecordWorkOrderUnqualifiedEntity::getWorkOrderNumber, workOrderNumbers)
                    .eq(RecordWorkOrderUnqualifiedEntity::getRecordDate, recordDate)
                    .list()
                    .stream().collect(Collectors.groupingBy(RecordWorkOrderUnqualifiedEntity::getWorkOrderNumber));

            // 物料名称
            Set<String> materialCodeSet = workOrders.stream().map(WorkOrderEntity::getMaterialCode).collect(Collectors.toSet());
            materialCodeNameMap = materialService.lambdaQuery()
                    .in(MaterialEntity::getCode, materialCodeSet)
                    .list()
                    .stream().collect(Collectors.toMap(MaterialEntity::getCode, v->v));
        }else {
            workOrderDailyMap = Maps.newHashMap();
            workOrderUnqualifiedRecordsMap = Maps.newHashMap();
            materialCodeNameMap = Maps.newHashMap();
        }

        // 分页构造
        Page<WorkOrderDeviceVO> page = new Page<>(devicePage.getCurrent(), devicePage.getSize(), devicePage.getTotal());
        List<WorkOrderDeviceVO> pageRecords = devices.stream().map(device -> {
            Integer deviceId = device.getDeviceId();
            // 设备相关的
            // oee
            MetricsDeviceOeeEntity deviceOee = deviceIdOeeMap.getOrDefault(deviceId, new MetricsDeviceOeeEntity());
            String stateName;
            if (new Integer(0).equals(device.getState())) {
                stateName = "停机";
            } else if (new Integer(1).equals(device.getState())) {
                stateName = "运行中";
            } else if (new Integer(2).equals(device.getState())) {
                stateName = "待机";
            } else {
                stateName = "故障";
            }
            WorkOrderDeviceVO.DeviceOeeVO deviceOeeVO = WorkOrderDeviceVO.DeviceOeeVO.builder()
                    .deviceCode(device.getDeviceCode())
                    .deviceName(device.getDeviceName())
                    .state(device.getState())
                    .stateName(stateName)
                    .modelImg(device.getModelImg())
                    .oee(deviceOee.getOee())
                    .performance(deviceOee.getPerformance())
                    .timeEfficiency(deviceOee.getTimeEfficiency())
                    .yield(deviceOee.getYield())
                    .build();
            // 告警
            List<AlarmEntity> alarms = deviceAlarmsMap.get(deviceId);
            // 最终结果
            WorkOrderDeviceVO r = WorkOrderDeviceVO.builder()
                    .deviceId(deviceId)
                    .deviceCode(device.getDeviceCode())
                    .deviceOeeVO(deviceOeeVO)
                    .alarmInfoVO(getAlarmInfoVO(alarms))
                    .build();
            // 工单相关的
            WorkOrderEntity workOrder = deviceIdWorkOrderMap.get(deviceId);
            if (workOrder != null) {
                String workOrderNumber = workOrder.getWorkOrderNumber();
                Double finishCount = workOrder.getFinishCount(), unqualified = workOrder.getUnqualified();
                // 今日统计
                MetricsWorkOrderDailyEntity workOrderDaily = workOrderDailyMap.getOrDefault(workOrderNumber, new MetricsWorkOrderDailyEntity());
                // 不良记录
                List<RecordWorkOrderUnqualifiedEntity> unqualifiedRecords = workOrderUnqualifiedRecordsMap.getOrDefault(workOrderNumber, new ArrayList<>());
                Map<Integer, List<RecordWorkOrderUnqualifiedEntity>> defectIdMap = unqualifiedRecords.stream().collect(Collectors.groupingBy(RecordWorkOrderUnqualifiedEntity::getDefectId));
                List<WorkOrderDeviceVO.WorkOrderDefectQuantityVO> defectRecords = new ArrayList<>();
                for (Map.Entry<Integer, List<RecordWorkOrderUnqualifiedEntity>> entry : defectIdMap.entrySet()) {
                    defectRecords.add(WorkOrderDeviceVO.WorkOrderDefectQuantityVO.builder()
                            .defectId(entry.getKey())
                            .defectName(entry.getValue().get(0).getAbnormalName())
                            .defectQuantity(entry.getValue().size())
                            .build());
                }
                // 赋值
                r.setWorkOrderNumber(workOrderNumber);
                r.setWorkOrderName(workOrder.getWorkOrderName());
                r.setMaterialCode(workOrder.getMaterialCode());
                r.setMaterialFields(materialCodeNameMap.get(workOrder.getMaterialCode()));
                r.setPlanQuantity(workOrder.getPlanQuantity());
                r.setFinishCount(finishCount);
                r.setUnqualified(unqualified);
                r.setTodayFinishCount(workOrderDaily.getProduceQuantity());
                r.setDefectRecords(defectRecords);
                r.setFinishRate(NullableDouble.of(finishCount).div(workOrder.getPlanQuantity()).scale(4).cal(1));
                r.setUnqualifiedRate(NullableDouble.of(unqualified)
                        .div(
                        NullableDouble.of(finishCount).cal(0) + NullableDouble.of(unqualified).cal(0)
                        ).scale(4).cal(0)
                );
                CapacityVO capacityVO = capacityMap.get(workOrderNumber);
                if (capacityVO != null) {
                    r.setCapacity(capacityVO.getCapacity());
                }
            }
            return r;
        }).collect(Collectors.toList());
        page.setRecords(pageRecords);
        return page;
    }

    /**
     * 封装告警信息, 只展示级别最高的
     */
    private WorkOrderDeviceVO.AlarmInfoVO getAlarmInfoVO(List<AlarmEntity> alarmRecords) {
        if (CollectionUtils.isEmpty(alarmRecords)) {
            return null;
        }
        // 告警只展示级别最高的
        WorkOrderDeviceVO.AlarmInfoVO alarmInfoVO;

        Map<String, List<AlarmEntity>> levelAlarmsMap = alarmRecords.stream()
                .collect(Collectors.groupingBy(AlarmEntity::getAlarmLevel));
        int maxLevel = levelAlarmsMap.keySet().stream().map(TargetAlarmLevelEnum::getLevelByCode).filter(Objects::nonNull)
                .mapToInt(value -> value)
                .max().getAsInt();
        List<AlarmEntity> alarms = levelAlarmsMap.get(TargetAlarmLevelEnum.getCodeByLevel(maxLevel));

        List<WorkOrderDeviceVO.AlarmInfoRecordVO> alarmInfoRecords = alarms.stream()
                .map(res -> WorkOrderDeviceVO.AlarmInfoRecordVO.builder()
                        .alarmDesc(res.getAlarmDes())
                        .alarmTime(res.getAlarmTime())
                        .build())
                .collect(Collectors.toList());
        alarmInfoVO = WorkOrderDeviceVO.AlarmInfoVO.builder()
                .alarmLevel(alarms.get(0).getAlarmLevel())
                .alarmLevelName(alarms.get(0).getAlarmLevelName())
                .alarmCount(alarms.size())
                .alarmRecords(alarmInfoRecords)
                .build();
        return alarmInfoVO;
    }

    @Override
    public Page<WorkOrderProductionPlanVO.WorkOrderInfoVO> workOrderProductionPlan(WorkOrderScreenSelectDTO selectDTO) {
        List<Integer> selectLineIds = null;
        if (StringUtils.isNotBlank(selectDTO.getLineIds())) {
            selectLineIds = Arrays.stream(selectDTO.getLineIds().split(Constants.SEP)).map(Integer::valueOf).collect(Collectors.toList());
        }
        WorkOrderOpenSelectExtendDTO dto = new WorkOrderOpenSelectExtendDTO();
        dto.setIsShowSimpleInfo(true);
        dto.setStates(selectDTO.getStates());
        dto.setLineId(selectDTO.getLineIds());
        dto.setCurrent(selectDTO.getCurrent());
        dto.setSize(selectDTO.getSize());
        Page<WorkOrderEntity> pageData = workOrderService.getWorkOrderPageByOpenApi(dto);
        /*Page<WorkOrderEntity> pageData = workOrderService.lambdaQuery()
                .in(!CollectionUtils.isEmpty(selectLineIds), WorkOrderEntity::getLineId, selectLineIds)
                .in(StringUtils.isNotBlank(selectDTO.getStates()), WorkOrderEntity::getState, StringUtils.isNotBlank(selectDTO.getStates()) ? Arrays.stream(selectDTO.getStates().split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList()) : null)
                .orderByDesc(WorkOrderEntity::getCreateDate)
                .orderByDesc(WorkOrderEntity::getWorkOrderId)
                .page(new Page<>(selectDTO.getCurrent(), selectDTO.getSize()));*/
        List<WorkOrderEntity> workOrders = pageData.getRecords();
        if (CollectionUtils.isEmpty(workOrders)) {
            return new Page<>();
        }
        //yyyy-MM-dd
        Date dateTime = DateUtil.formatToDate(new Date(), DateUtil.DATE_FORMAT);
        // 不传查全部
        List<Integer> lineIds = productionLineService.lambdaQuery()
                .select(ProductionLineEntity::getProductionLineId)
                .in(!CollectionUtils.isEmpty(selectLineIds), ProductionLineEntity::getProductionLineId, selectLineIds)
                .list().stream().map(ProductionLineEntity::getProductionLineId).collect(Collectors.toList());
        List<MetricsLineDailyEntity> metricsLineDailyRecords = metricsLineDailyService.lambdaQuery()
                .eq(MetricsLineDailyEntity::getRecordDate, dateTime)
                .in(!CollectionUtils.isEmpty(lineIds), MetricsLineDailyEntity::getLineId, lineIds)
                .list();
        // 物料名称
        Set<String> materialCodeSet = workOrders.stream().map(WorkOrderEntity::getMaterialCode).collect(Collectors.toSet());
        Map<String, String> materialCodeNameMap = materialService.lambdaQuery()
                .in(MaterialEntity::getCode, materialCodeSet)
                .list()
                .stream().collect(Collectors.toMap(MaterialEntity::getCode, MaterialEntity::getName));

        List<WorkOrderProductionPlanVO.WorkOrderInfoVO> workOrderInfos = new ArrayList<>();
        for (WorkOrderEntity workOrder : workOrders) {
            WorkOrderProductionPlanVO.WorkOrderInfoVO build = WorkOrderProductionPlanVO.WorkOrderInfoVO.builder()
                    .lineId(workOrder.getLineId())
                    .lineCode(workOrder.getLineCode())
                    .lineName(workOrder.getLineName())
                    .workOrderId(workOrder.getWorkOrderId())
                    .workOrderNumber(workOrder.getWorkOrderNumber())
                    .workOrderName(workOrder.getWorkOrderName())
                    .state(workOrder.getState())
                    .stateName(WorkOrderStateEnum.getNameByCode(workOrder.getState()))
                    .startDate(workOrder.getStartDate())
                    .endDate(workOrder.getEndDate())
                    .actualStartDate(workOrder.getActualStartDate())
                    .actualEndDate(workOrder.getActualEndDate())
                    .passRate(MathUtil.divideDouble(workOrder.getFinishCount(), MathUtil.add(workOrder.getFinishCount(), workOrder.getUnqualified()), 4))
                    .finishRate(MathUtil.divideDouble(workOrder.getFinishCount(), workOrder.getPlanQuantity(), 4))
                    .materialCode(workOrder.getMaterialCode())
                    .materialName(materialCodeNameMap.get(workOrder.getMaterialCode()))
                    .planQuantity(workOrder.getPlanQuantity())
                    .unqualified(workOrder.getUnqualified())
                    .finishCount(workOrder.getFinishCount())
                    .build();
            workOrderInfos.add(build);
        }

        double needOrderQuantity = 0, planOrderQuantity = 0, actualOrderQuantity = 0, finishedOrderQuantity = 0;
        for (MetricsLineDailyEntity metricsLineDailyRecord : metricsLineDailyRecords) {
            needOrderQuantity = MathUtil.add(needOrderQuantity, Objects.isNull(metricsLineDailyRecord.getNeedOrderQuantity()) ? 0 : metricsLineDailyRecord.getNeedOrderQuantity());
            planOrderQuantity = MathUtil.add(planOrderQuantity, Objects.isNull(metricsLineDailyRecord.getPlanOrderQuantity()) ? 0 : metricsLineDailyRecord.getPlanOrderQuantity());
            actualOrderQuantity = MathUtil.add(actualOrderQuantity, Objects.isNull(metricsLineDailyRecord.getActualOrderQuantity()) ? 0 : metricsLineDailyRecord.getActualOrderQuantity());
            finishedOrderQuantity = MathUtil.add(finishedOrderQuantity, Objects.isNull(metricsLineDailyRecord.getFinishedOrderQuantity()) ? 0 : metricsLineDailyRecord.getFinishedOrderQuantity());
        }
        WorkOrderProductionPlanVO.LineProductionQuantityVO lineQuantityVO = WorkOrderProductionPlanVO.LineProductionQuantityVO.builder()
                .needOrderQuantity(needOrderQuantity)
                .planOrderQuantity(planOrderQuantity)
                .actualOrderQuantity(actualOrderQuantity)
                .finishedOrderQuantity(finishedOrderQuantity)
                .build();
        MyPage<WorkOrderProductionPlanVO.WorkOrderInfoVO> myPage = new MyPage<>(pageData.getCurrent(), pageData.getSize());
        myPage.setRecords(workOrderInfos).setTotal(pageData.getTotal());
        myPage.setDto(lineQuantityVO);
        return myPage;
    }

    @Override
    public List<LineProductionVO> lineProduction(LineProductionSelectDTO selectDTO) {
        // yyyy-MM-dd
        Date stateTime, endTime = DateUtil.formatToDate(new Date(), DateUtil.DATETIME_FORMAT_ZERO);
        if (TimeRangeEnum.WEEK.getCode().equals(selectDTO.getTimeRange())) {
            // 7天
            stateTime = DateUtil.addDay(endTime, -6);
        } else if (TimeRangeEnum.MONTH.getCode().equals(selectDTO.getTimeRange())) {
            // 30天
            stateTime = DateUtil.addDay(endTime, -29);
        } else {
            log.error("时间段不符合, {}", selectDTO.getTimeRange());
            throw new ResponseException("时间段不符合");
        }
        List<Integer> selectLineIds = null;
        if (StringUtils.isNotBlank(selectDTO.getLineIds())) {
            selectLineIds = Arrays.stream(selectDTO.getLineIds().split(Constants.SEP)).map(Integer::valueOf).collect(Collectors.toList());
        }
        // 不传查全部
        List<Integer> lineIds = productionLineService.lambdaQuery()
                .select(ProductionLineEntity::getProductionLineId)
                .in(!CollectionUtils.isEmpty(selectLineIds), ProductionLineEntity::getProductionLineId, selectLineIds)
                .list().stream().map(ProductionLineEntity::getProductionLineId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(lineIds)) {
            return new ArrayList<>();
        }
        Map<Date, List<MetricsLineDailyEntity>> dateMetricsLineDailyRecordsMap = metricsLineDailyService.lambdaQuery()
                .in(MetricsLineDailyEntity::getLineId, lineIds)
                .between(MetricsLineDailyEntity::getRecordDate, stateTime, endTime)
                .list().stream().collect(Collectors.groupingBy(MetricsLineDailyEntity::getRecordDate));

        List<LineProductionVO> records = new ArrayList<>();
        for (Date tempDate = stateTime; tempDate.compareTo(endTime) <= 0; tempDate = DateUtil.addDay(tempDate, 1)) {
            double produceQuantity = 0;
            List<MetricsLineDailyEntity> metricsLineDailyEntities = dateMetricsLineDailyRecordsMap.getOrDefault(tempDate, new ArrayList<>());
            for (MetricsLineDailyEntity lineDaily : metricsLineDailyEntities) {
                produceQuantity = MathUtil.add(produceQuantity, lineDaily.getProduceQuantity());
            }
            records.add(LineProductionVO.builder()
                    .recordDate(tempDate)
                    .produceQuantity(produceQuantity)
                    .build());
        }
        return records;
    }

    @Override
    public List<UnqualifiedVO> lineUnqualified(LineUnqualifiedSelectDTO selectDTO) {
        // yyyy-MM-dd
        Date stateTime, endTime = DateUtil.formatToDate(new Date(), DateUtil.DATETIME_FORMAT_ZERO);
        if (TimeRangeEnum.WEEK.getCode().equals(selectDTO.getTimeRange())) {
            // 7天
            stateTime = DateUtil.addDay(endTime, -6);
        } else if (TimeRangeEnum.MONTH.getCode().equals(selectDTO.getTimeRange())) {
            // 30天
            stateTime = DateUtil.addDay(endTime, -29);
        } else {
            log.error("时间段不符合, {}", selectDTO.getTimeRange());
            throw new ResponseException("时间段不符合");
        }
        List<Integer> selectLineIds = null;
        if (StringUtils.isNotBlank(selectDTO.getLineIds())) {
            selectLineIds = Arrays.stream(selectDTO.getLineIds().split(Constants.SEP)).map(Integer::valueOf).collect(Collectors.toList());
        }
        // 不传查全部
        List<Integer> lineIds = productionLineService.lambdaQuery()
                .select(ProductionLineEntity::getProductionLineId)
                .in(!CollectionUtils.isEmpty(selectLineIds), ProductionLineEntity::getProductionLineId, selectLineIds)
                .list().stream().map(ProductionLineEntity::getProductionLineId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(lineIds)) {
            return new ArrayList<>();
        }
        // 产线每日不良数
        List<MetricsQualityLineMaterialDefectDailyEntity> defectDailyList = metricsQualityLineMaterialDefectDailyService.lambdaQuery()
                .in(MetricsQualityLineMaterialDefectDailyEntity::getLineId, lineIds)
                .in(StringUtils.isNotBlank(selectDTO.getDefectTypeCodes()), MetricsQualityLineMaterialDefectDailyEntity::getDefectTypeCode, StringUtils.isNotBlank(selectDTO.getDefectTypeCodes()) ? Arrays.stream(selectDTO.getDefectTypeCodes().split(Constants.SEP)).collect(Collectors.toList()) : null)
                .between(MetricsQualityLineMaterialDefectDailyEntity::getRecordDate, stateTime, endTime)
                .isNotNull(MetricsQualityLineMaterialDefectDailyEntity::getDefectName)
                .list();
        Map<String, List<MetricsQualityLineMaterialDefectDailyEntity>> defectNameListMap = defectDailyList.stream().collect(Collectors.groupingBy(MetricsQualityLineMaterialDefectDailyEntity::getDefectName));

        int totalCount = 0;
        List<UnqualifiedVO> vos = new ArrayList<>();
        for (Map.Entry<String, List<MetricsQualityLineMaterialDefectDailyEntity>> entry : defectNameListMap.entrySet()) {
            double unqualifiedQuantity = entry.getValue().stream().mapToDouble(MetricsQualityLineMaterialDefectDailyEntity::getUnqualifiedQuantity).sum();
            totalCount += unqualifiedQuantity;
            vos.add(UnqualifiedVO.builder().unqualifiedName(entry.getKey()).num((long) unqualifiedQuantity).build());
        }
        //排序
        vos.sort(Comparator.comparing(UnqualifiedVO::getNum).reversed());
        int currentTotalCount = 0;
        // 比率 (当前维修项目+排在当前维修项目之前的不良数之和)/本月所有不良产品的次数
        for (UnqualifiedVO o : vos) {
            currentTotalCount += o.getNum();
            Double rate = MathUtil.divideDouble(currentTotalCount, totalCount, 4, RoundingMode.HALF_UP);
            o.setRate(rate);
        }
        return vos;
    }

    @Override
    public List<JSONObject> maintainCount(MaintainCountSelectDTO selectDTO) {
        // 最近7天
        Date endDate = DateUtil.formatToDate(new Date(), DateUtil.DATETIME_FORMAT_ZERO);
        Date startDate = DateUtil.addDay(endDate, -6);
        // 维修记录
        List<MaintainRecordEntity> allMaintainRecords = listMaintainRecord(selectDTO, startDate, DateUtil.getEndTimeOfCurrentDay(endDate));
        // 每天的维修记录
        Map<String, List<MaintainRecordEntity>> dateRecordsMap = allMaintainRecords.stream().collect(Collectors.groupingBy(record -> DateUtil.format(record.getCreateTime(), DateUtil.DATE_FORMAT)));
        List<JSONObject> resList = new ArrayList<>();
        Date tempDate = startDate;
        while (tempDate.compareTo(endDate) <= 0) {
            String recordDate = DateUtil.format(tempDate, DateUtil.DATE_FORMAT);
            List<MaintainRecordEntity> maintainRecords = dateRecordsMap.getOrDefault(recordDate, new ArrayList<>());
            // 维修总数
            double maintainRecordQuantity = maintainRecords.stream().map(MaintainRecordEntity::getBarCode).distinct().count();

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("recordDate", recordDate);
            jsonObject.put("count", maintainRecordQuantity);
            resList.add(jsonObject);
            tempDate = DateUtil.addDay(tempDate, 1);
        }
        return resList;
    }

    @Override
    public List<JSONObject> maintainQualifiedCount(MaintainCountSelectDTO selectDTO) {
        // 最近7天
        Date endDate = DateUtil.formatToDate(new Date(), DateUtil.DATETIME_FORMAT_ZERO);
        Date startDate = DateUtil.addDay(endDate, -6);
        // 维修记录
        List<MaintainRecordEntity> allMaintainRecords = listMaintainRecord(selectDTO, startDate, DateUtil.getEndTimeOfCurrentDay(endDate));
        allMaintainRecords = allMaintainRecords.stream().filter(res -> !MaintainTypeEnum.SCRAP.getCode().equals(res.getMaintainResultType())).collect(Collectors.toList());
        // 每天的维修记录
        Map<String, List<MaintainRecordEntity>> dateRecordsMap = allMaintainRecords.stream().collect(Collectors.groupingBy(record -> DateUtil.format(record.getCreateTime(), DateUtil.DATE_FORMAT)));
        List<JSONObject> resList = new ArrayList<>();
        Date tempDate = startDate;
        while (tempDate.compareTo(endDate) <= 0) {
            String recordDate = DateUtil.format(tempDate, DateUtil.DATE_FORMAT);
            List<MaintainRecordEntity> maintainRecords = dateRecordsMap.getOrDefault(recordDate, new ArrayList<>());
            // 维修总数
            double maintainRecordQuantity = maintainRecords.stream().map(MaintainRecordEntity::getBarCode).distinct().count();

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("recordDate", recordDate);
            jsonObject.put("count", maintainRecordQuantity);
            resList.add(jsonObject);
            tempDate = DateUtil.addDay(tempDate, 1);
        }
        return resList;
    }

    @Override
    public List<JSONObject> maintainScrapCount(MaintainCountSelectDTO selectDTO) {
        // 最近7天
        Date endDate = DateUtil.formatToDate(new Date(), DateUtil.DATETIME_FORMAT_ZERO);
        Date startDate = DateUtil.addDay(endDate, -6);
        // 维修记录
        List<MaintainRecordEntity> allMaintainRecords = listMaintainRecord(selectDTO, startDate, DateUtil.getEndTimeOfCurrentDay(endDate));
        allMaintainRecords = allMaintainRecords.stream().filter(res -> MaintainTypeEnum.SCRAP.getCode().equals(res.getMaintainResultType())).collect(Collectors.toList());
        // 每天的维修记录
        Map<String, List<MaintainRecordEntity>> dateRecordsMap = allMaintainRecords.stream().collect(Collectors.groupingBy(record -> DateUtil.format(record.getCreateTime(), DateUtil.DATE_FORMAT)));
        List<JSONObject> resList = new ArrayList<>();
        Date tempDate = startDate;
        while (tempDate.compareTo(endDate) <= 0) {
            String recordDate = DateUtil.format(tempDate, DateUtil.DATE_FORMAT);
            List<MaintainRecordEntity> maintainRecords = dateRecordsMap.getOrDefault(recordDate, new ArrayList<>());
            // 维修总数
            double maintainRecordQuantity = maintainRecords.stream().map(MaintainRecordEntity::getBarCode).distinct().count();

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("recordDate", recordDate);
            jsonObject.put("count", maintainRecordQuantity);
            resList.add(jsonObject);
            tempDate = DateUtil.addDay(tempDate, 1);
        }
        return resList;
    }

    /**
     * 指定时间段段内的维修记录
     */
    private List<MaintainRecordEntity> listMaintainRecord(MaintainCountSelectDTO selectDTO, Date startDate, Date endDate) {
        // 维修记录
        List<Integer> facIdList = StringUtils.isNotBlank(selectDTO.getFids()) ? Arrays.stream(selectDTO.getFids().split(Constants.SEP)).map(Integer::valueOf).collect(Collectors.toList()) : null;
        if (StringUtils.isNotBlank(selectDTO.getLineIds())) {
            List<Integer> facIds = facilitiesService.lambdaQuery()
                    .in(FacilitiesEntity::getProductionLineId, Arrays.stream(selectDTO.getLineIds().split(Constants.SEP)).map(Integer::valueOf).collect(Collectors.toList()))
                    .list().stream().map(FacilitiesEntity::getFid).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(facIdList)) {
                // 取交集
                facIdList.retainAll(facIds);
            } else {
                facIdList = facIds;
            }
            if (CollectionUtils.isEmpty(facIdList)) {
                new ArrayList<>();
            }
        }
        return maintainRecordService.lambdaQuery()
                .in(!CollectionUtils.isEmpty(facIdList), MaintainRecordEntity::getFid, facIdList)
                .in(StringUtils.isNotBlank(selectDTO.getTeamIds()), MaintainRecordEntity::getTeamId, StringUtils.isNotBlank(selectDTO.getTeamIds()) ? Arrays.stream(selectDTO.getTeamIds().split(Constants.SEP)).map(Integer::valueOf).collect(Collectors.toList()) : null)
                .in(StringUtils.isNotBlank(selectDTO.getMaintainTypes()), MaintainRecordEntity::getMaintainType, StringUtils.isNotBlank(selectDTO.getMaintainTypes()) ? selectDTO.getMaintainTypes().split(Constants.SEP) : null)
                .between(MaintainRecordEntity::getCreateTime, startDate, endDate)
                .list();
    }


    @Override
    public MaterialDefectSummaryVO unqualifiedSummary(UnqualifiedSummaryDTO dto) {
        Date recordDate = dictService.getRecordDate(new Date());
        List<MetricsLineMaterialDefectDailyEntity> allRecords = metricsLineMaterialDefectDailyService.lambdaQuery()
                .eq(MetricsLineMaterialDefectDailyEntity::getRecordDate, recordDate)
                .in(!CollectionUtils.isEmpty(dto.getLineIds()), MetricsLineMaterialDefectDailyEntity::getLineId, dto.getLineIds())
                .isNotNull(MetricsLineMaterialDefectDailyEntity::getDefectId)
                .list();
        // 按照物料分组
        Map<String, List<MetricsLineMaterialDefectDailyEntity>> groupByMaterial = allRecords.stream()
                .collect(Collectors.groupingBy(MetricsLineMaterialDefectDailyEntity::getMaterialName));
        List<TopItemVO> items = groupByMaterial.values().stream().map(records -> {
            MetricsLineMaterialDefectDailyEntity record = records.get(0);
            double sum = records.stream().mapToDouble(MetricsLineMaterialDefectDailyEntity::getUnqualifiedRecordItemQuantity).sum();
            return TopItemVO.builder()
                    .code(record.getMaterialCode())
                    .name(record.getMaterialName())
                    .count(sum)
                    .build();
        }).collect(Collectors.toList());

        // 各个物料，按照不良项分组
        List<MaterialDefectSummaryItemVO> materialTopN = groupByMaterial.entrySet().stream().map(entry -> {
            String materialName = entry.getKey();
            List<MetricsLineMaterialDefectDailyEntity> records = entry.getValue();
            Map<String, List<MetricsLineMaterialDefectDailyEntity>> groupByDefect = records.stream().collect(Collectors.groupingBy(MetricsLineMaterialDefectDailyEntity::getDefectName));
            // 套娃
            List<TopItemVO> defectItems = groupByDefect.values().stream().map(rs -> {
                MetricsLineMaterialDefectDailyEntity r = rs.get(0);
                double sum = rs.stream().mapToDouble(MetricsLineMaterialDefectDailyEntity::getUnqualifiedRecordItemQuantity).sum();
                return TopItemVO.builder()
                        .code(r.getDefectId())
                        .name(r.getDefectName())
                        .count(sum)
                        .build();
            }).collect(Collectors.toList());
            double totalCount = defectItems.stream().mapToDouble(TopItemVO::getCount).sum();
            return MaterialDefectSummaryItemVO.builder()
                    .materialName(materialName)
                    .topN(TopItemVO.getTopN(defectItems, 5))
                    .totalCount(totalCount)
                    .build();
        }).sorted(Comparator.comparing(MaterialDefectSummaryItemVO::getTotalCount).reversed()).collect(Collectors.toList());

        return MaterialDefectSummaryVO.builder()
                .topN(TopItemVO.getTopN(items, 5))
                .materialTopN(materialTopN)
                .build();
    }

    @Override
    public List<LineDirectAccessHourlyVO> lineDirectAccessHourly(UnqualifiedSummaryDTO dto) {
        List<WorkOrderEntity> workOrders = workOrderService.lambdaQuery()
                .in(!CollectionUtils.isEmpty(dto.getLineIds()), WorkOrderEntity::getLineId, dto.getLineIds())
                // 必须为产线的
                .isNotNull(WorkOrderEntity::getLineId)
                .list();
        if (CollectionUtils.isEmpty(workOrders)) {
            return Collections.emptyList();
        }
        // 工单
        List<String> workOrderNumbers = workOrders.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
        // 工单号-产线id 的Map
        Map<String, Integer> workOrderLineMap = workOrders.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, WorkOrderEntity::getLineId));
        // 产线名称
        List<ProductionLineEntity> lines = productionLineService.listByIds(workOrderLineMap.values());
        Map<Integer, String> lineIdNameMap = lines.stream().collect(Collectors.toMap(ProductionLineEntity::getProductionLineId, ProductionLineEntity::getName));
        // 时间
        Date now = new Date();
        Date startTime = dictService.getDayOutputBeginTime(now);
        Date endTime = DateUtil.addDate(startTime, 1);
        List<MetricsWorkOrderHourlyEntity> list = metricsWorkOrderHourlyService.lambdaQuery()
                .in(MetricsWorkOrderHourlyEntity::getWorkOrderNumber, workOrderNumbers)
                .ge(MetricsWorkOrderHourlyEntity::getRecordTime, startTime)
                .lt(MetricsWorkOrderHourlyEntity::getRecordTime, endTime)
                .list();
        // 按小时数分组
        Map<Date, List<MetricsWorkOrderHourlyEntity>> hourlyGroup = list.stream().collect(Collectors.groupingBy(MetricsWorkOrderHourlyEntity::getRecordTime));
        return hourlyGroup.entrySet().stream().map(hourEntry -> {
            // 按照产线分组
            Map<Integer, List<MetricsWorkOrderHourlyEntity>> lineGroup = hourEntry.getValue().stream().collect(Collectors.groupingBy(e -> workOrderLineMap.get(e.getWorkOrderNumber())));
            List<LineDirectAccessHourlyItemVO> lineItems = lineGroup.entrySet().stream().map(lineEntry -> {
                Integer lineId = lineEntry.getKey();
                // 直通数
                double directAccessQuantity = lineEntry.getValue().stream().mapToDouble(MetricsWorkOrderHourlyEntity::getDirectAccessQuantity).filter(Objects::nonNull).sum();
                // 不良
                double unqualifiedQuantity = lineEntry.getValue().stream().mapToDouble(MetricsWorkOrderHourlyEntity::getUnqualifiedQuantity).filter(Objects::nonNull).sum();
                // 产出
                double produceQuantity = lineEntry.getValue().stream().mapToDouble(MetricsWorkOrderHourlyEntity::getProduceQuantity).filter(Objects::nonNull).sum();
                // 直通率: 直通数 / （产出数+不良数）*100%
                return LineDirectAccessHourlyItemVO.builder()
                        .lineId(lineId)
                        .lineName(lineIdNameMap.get(lineId))
                        .unqualifiedQuantity(unqualifiedQuantity)
                        .produceQuantity(produceQuantity)
                        .directAccessQuantity(directAccessQuantity)
                        .directAccessRate(NullableDouble.of(directAccessQuantity).div(produceQuantity + unqualifiedQuantity).cal())
                        .build();
            }).collect(Collectors.toList());

            return LineDirectAccessHourlyVO.builder()
                    .recordDate(hourEntry.getKey())
                    .lineItems(lineItems)
                    .build();
        }).sorted(Comparator.comparing(LineDirectAccessHourlyVO::getRecordDate)).collect(Collectors.toList());


    }
}


