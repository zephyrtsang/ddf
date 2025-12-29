package com.yelink.dfs.service.impl.target.metrics.method.device;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.device.DevicesStateEnum;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.constant.target.TargetConst;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.entity.capacity.CapacityEntity;
import com.yelink.dfs.entity.capacity.dto.CapacityGetDTO;
import com.yelink.dfs.entity.capacity.dto.ProductionResourceDTO;
import com.yelink.dfs.entity.capacity.vo.CapacityVO;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.AreaEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.model.WorkCenterDeviceEntity;
import com.yelink.dfs.entity.order.RecordDeviceDayCountEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitDayCountEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitInputRecordEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitRelationEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderPlanEntity;
import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsDeviceOeeEntity;
import com.yelink.dfs.entity.target.metrics.MetricsDeviceStateDailyEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceDayUnionEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceRunEntity;
import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfs.mapper.device.DeviceMapper;
import com.yelink.dfs.mapper.target.record.RecordDeviceDayUnionMapper;
import com.yelink.dfs.service.alarm.AlarmService;
import com.yelink.dfs.service.capacity.CapacityService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.TargetThresholdCommonService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.AreaService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.model.WorkCenterDeviceService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.order.OrderExecuteSeqService;
import com.yelink.dfs.service.order.RecordDeviceDayCountService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitDayCountService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitInputRecordService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfs.service.order.WorkOrderPlanService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.CraftService;
import com.yelink.dfs.service.product.ProcedureDeviceTypeService;
import com.yelink.dfs.service.target.DeviceAutoOeeService;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfs.service.target.TargetAlarmService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfs.service.target.metrics.MetricsDeviceOeeService;
import com.yelink.dfs.service.target.metrics.MetricsDeviceStateDailyService;
import com.yelink.dfs.service.target.record.RecordDeviceRunService;
import com.yelink.dfs.service.target.record.ReportLineService;
import com.yelink.dfs.service.work.calendar.WorkCalendarService;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.MathUtil;
import com.yelink.dfscommon.utils.NullableDouble;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author yangyang
 * @Date 2022/2/23 11:30
 */
@Slf4j
@Service(MethodConst.DEVICE_AUTO_OEE)
public class DeviceAutoOeeServiceImpl implements MethodService, DeviceAutoOeeService {
    @Resource
    private DeviceMapper deviceMapper;
    @Resource
    private WorkCalendarService workCalendarService;
    @Resource
    private TargetModelService targetModelService;
    @Resource
    private DictService dictService;
    @Resource
    private RecordDeviceRunService recordDeviceRunService;
    @Resource
    private RedisTemplate redisTemplate;
    @Resource
    private MetricsDeviceStateDailyService metricsDeviceStateDailyService;
    @Resource
    private ProductionLineService productionLineService;
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private OrderExecuteSeqService orderExecuteSeqService;
    @Resource
    private CraftService craftService;
    @Resource
    private ProcedureDeviceTypeService procedureDeviceTypeService;
    @Resource
    private CapacityService capacityService;
    @Resource
    private RecordDeviceDayUnionMapper recordDeviceDayUnionMapper;
    @Resource
    private MetricsDeviceOeeService metricsDeviceOeeService;
    @Resource
    private RecordDeviceDayCountService recordDeviceDayCountService;
    @Resource
    private TargetThresholdCommonService targetThresholdCommonService;
    @Resource
    private TargetAlarmService targetAlarmService;
    @Resource
    private WorkOrderBasicUnitRelationService workOrderBasicUnitRelationService;
    @Resource
    private WorkOrderBasicUnitDayCountService workOrderBasicUnitDayCountService;
    @Resource
    private WorkOrderPlanService workOrderPlanService;
    @Resource
    private WorkOrderBasicUnitInputRecordService workOrderBasicUnitInputRecordService;
    @Resource
    private AlarmService alarmService;
    @Resource
    private ModelService modelService;
    @Resource
    private FacilitiesService facilitiesService;
    @Resource
    private WorkCenterService workCenterService;
    @Resource
    private GridService gridService;
    @Resource
    private ReportLineService reportLineService;
    @Resource
    private AreaService areaService;
    @Resource
    private WorkCenterDeviceService workCenterDeviceService;

    @Async
    @Override
    public void deal(TargetModelEntity targetModel) {
        log.debug("deviceAutoOee开始");
        //拿到对应模块下的所有设备
        QueryWrapper<DeviceEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(DeviceEntity::getModelId, targetModel.getModelId());
        List<DeviceEntity> list = deviceMapper.selectList(queryWrapper);
        Date now = new Date();
        for (DeviceEntity entity : list) {
            try {
                dealOee(targetModel, entity, now);
            } catch (Exception e) {
                log.error("", e);
            }
        }
    }

    /**
     * 将设备记录数据插入oee表
     *
     * @param deviceEntity
     */
    @Override
    public void dealOee(DeviceEntity deviceEntity, Date now) {
        dealOee(null, deviceEntity, now);
    }

    /**
     * 将设备记录数据插入oee表
     *
     * @param deviceEntity
     */
    @Override
    public void dealOee(TargetModelEntity targetModelEntity, DeviceEntity deviceEntity, Date now) {
        Date recordDate = dictService.getRecordDate(now);
        Date outputBeginTime = dictService.getDayOutputBeginTime(now);
        Date endTime = DateUtil.addDate(outputBeginTime, 1);
        //1.查询负荷时间
        Double workDurationUpToNowTime = workCalendarService.getWorkDurationUpToNow(deviceEntity.getDeviceId(), ModelEnum.DEVICE.getType(), now);
        //2.查询开动时间，需要判断设备是否配置了自动指标和手动指标，若都没有配置，开动时间=负荷时间
        Double running = getRunningByModelId(deviceEntity.getModelId(), workDurationUpToNowTime, recordDate, deviceEntity.getDeviceId(), outputBeginTime, now);

        //查询是否由工单计算产量,默认按工单产量计算
        TargetModelEntity targetModel = targetModelService.lambdaQuery().eq(TargetModelEntity::getTargetName, TargetConst.DEVICE_DAY_COUNT)
                .eq(TargetModelEntity::getModelId, deviceEntity.getModelId()).one();
        boolean countByOrder = targetModel == null || targetModel.getMethodName().equals(MethodConst.DAY_COUNT_CAL_BY_WORK_ORDER);

        //总产量=产线报工+不合格
        double finishCount;
        double qualified;

        //查询今日有产量的工单作为条件，减少设备工单的查询范围，避免查出历史数据
        List<String> todayWorkOrderNumbers = workOrderBasicUnitDayCountService.lambdaQuery()
                .select(WorkOrderBasicUnitDayCountEntity::getWorkOrderNumber)
                .eq(WorkOrderBasicUnitDayCountEntity::getRecordDate, recordDate)
                .eq(WorkOrderBasicUnitDayCountEntity::getIsMain, true)
                .list().stream()
                .map(WorkOrderBasicUnitDayCountEntity::getWorkOrderNumber)
                .collect(Collectors.toList());

        // 查设备作为主生产资源的所有工单
        List<WorkOrderBasicUnitRelationEntity> deviceRelations =
                CollectionUtils.isEmpty(todayWorkOrderNumbers) ? new ArrayList<>() : workOrderBasicUnitRelationService.lambdaQuery()
                        .eq(WorkOrderBasicUnitRelationEntity::getProductionBasicUnitId, deviceEntity.getDeviceId())
                        .eq(WorkOrderBasicUnitRelationEntity::getWorkCenterType, WorkCenterTypeEnum.DEVICE.getCode())
                        .in(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber, todayWorkOrderNumbers).list();

        //查询设备关联的产线工单
        List<WorkOrderBasicUnitRelationEntity> deviceRelationsByLine = new ArrayList<>();
        if (!CollectionUtils.isEmpty(todayWorkOrderNumbers) && deviceEntity.getProductionLineId() != null) {
            deviceRelationsByLine = workOrderBasicUnitRelationService.lambdaQuery()
                    .eq(WorkOrderBasicUnitRelationEntity::getProductionBasicUnitId, deviceEntity.getProductionLineId())
                    .eq(WorkOrderBasicUnitRelationEntity::getWorkCenterType, WorkCenterTypeEnum.LINE.getCode())
                    .in(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber, todayWorkOrderNumbers).list();
        }

        //查询设备作为关联资源,需要找报工记录
        List<ReportLineEntity> reportLineEntities = reportLineService.lambdaQuery()
                .eq(ReportLineEntity::getResourceDeviceId, deviceEntity.getDeviceId())
                .eq(ReportLineEntity::getReportDate, recordDate).list();

        deviceRelations.addAll(deviceRelationsByLine);
        List<String> workOrderNumbers = deviceRelations.stream().map(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber).distinct().collect(Collectors.toList());
        // 今日统计
        List<String> uniCodes = deviceRelations.stream().map(e ->
                e.getWorkOrderNumber()
                        + Constant.UNDERLINE + e.getWorkCenterType()
                        + Constant.UNDERLINE + e.getProductionBasicUnitId()
                        + Constant.UNDERLINE + DateUtil.dateStr(recordDate)
        ).distinct().collect(Collectors.toList());
        List<WorkOrderBasicUnitDayCountEntity> dayCounts = CollUtil.isEmpty(uniCodes) ? Collections.emptyList() :
                workOrderBasicUnitDayCountService.lambdaQuery().in(WorkOrderBasicUnitDayCountEntity::getUniCode, uniCodes).list();
        // 今日计划
        List<WorkOrderPlanEntity> plan = CollUtil.isEmpty(uniCodes) ? Collections.emptyList() :
                workOrderPlanService.lambdaQuery().in(WorkOrderPlanEntity::getWorkOrderNumber, workOrderNumbers)
                        .eq(WorkOrderPlanEntity::getTime, recordDate).list();
        // 统计的范围跟计划的范围不一定相等。这里需要用uniCode将统计的整合到计划中，供计划完成率使用
        Map<String, WorkOrderBasicUnitDayCountEntity> uniCodeDayCountMap = dayCounts.stream().collect(Collectors.toMap(WorkOrderBasicUnitDayCountEntity::getUniCode, Function.identity()));
        Map<String, List<WorkOrderPlanEntity>> workOrderPlanGroup = plan.stream().peek(e -> {
            WorkOrderBasicUnitDayCountEntity dayCount = uniCodeDayCountMap.get(e.buildUniCode());
            if (dayCount != null) {
                e.setFinishCount(dayCount.getCount());
            }
        }).collect(Collectors.groupingBy(WorkOrderPlanEntity::getWorkOrderNumber));
        // 工单
        List<WorkOrderEntity> workOrders = workOrderService.simpleList(workOrderNumbers);
        // 工单产能
        Map<String, CapacityVO> workOrderCapacityMap = capacityService.getWorkOrderListCapacity(workOrders);

        //不合格数 -> 从工单上报获取
        double unqualified = dayCounts.stream().mapToDouble(WorkOrderBasicUnitDayCountEntity::getUnqualified).filter(Objects::nonNull).sum();
        double reportUnqualifiedCount = reportLineEntities.stream().mapToDouble(ReportLineEntity::getUnqualified).filter(Objects::nonNull).sum();
        unqualified = unqualified + reportUnqualifiedCount;
        if (countByOrder) {
            //良品=产线报工
            qualified = dayCounts.stream().mapToDouble(WorkOrderBasicUnitDayCountEntity::getCount).filter(Objects::nonNull).sum();
            double reportCount = reportLineEntities.stream().mapToDouble(ReportLineEntity::getFinishCount).filter(Objects::nonNull).sum();
            qualified = qualified + reportCount;
            finishCount = MathUtil.add(qualified, unqualified);
        } else {
            //由设备上报计算oee
            RecordDeviceDayCountEntity one = recordDeviceDayCountService.lambdaQuery()
                    .eq(RecordDeviceDayCountEntity::getDeviceId, deviceEntity.getDeviceId())
                    .eq(RecordDeviceDayCountEntity::getTime, recordDate).one();
            finishCount = one == null ? 0.0 : one.getDayCount();
            unqualified = one == null ? 0.0 : one.getUnqualified();
            qualified = finishCount > unqualified ? (finishCount - unqualified) : 0;
        }

        double theoreticalSpeed = getTheoreticalSpeed(deviceEntity, countByOrder);

        //8.良品率(质量=良品数/总产量)
        //良品率
        double yield;
        if (finishCount == 0) {
            yield = 0;
        } else {
            yield = MathUtil.divideDouble(qualified, finishCount, 4);
        }
        //9.性能开动率 = 总产量/（理论生产速度*开动时间)
        double performanceEfficiency = running == 0 ? 0 : MathUtil.divideDouble(finishCount, MathUtil.mulToKeepTwoDecimalPlaces(theoreticalSpeed, running), 4);

        //7.可用性(时间开动率)=开动时间/负荷时间，如果没配日历，时间开动率默认为1
        double timeEfficiency = workDurationUpToNowTime == 0 ? 1 : MathUtil.divideDouble(running, workDurationUpToNowTime, 4);
        //10.OEE=可用性*性能开动率*良率
        double oee = MathUtil.mulDouble(timeEfficiency, performanceEfficiency, yield);
        // 计划数
        double workOrderPlanQuantity = workOrderPlanGroup.values().stream().flatMap(Collection::stream).map(WorkOrderPlanEntity::getPlanQuantity).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
        double workOrderFinishQuantity = workOrderPlanGroup.values().stream().flatMap(Collection::stream).map(WorkOrderPlanEntity::getFinishCount).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
        // 理论产出工时 = SUM[所有关联的工单](工单产出数 / 标准产能 * 理论生产人数)
        Map<String, List<WorkOrderBasicUnitDayCountEntity>> workOrderNumberDayCountGroup = dayCounts.stream().collect(Collectors.groupingBy(WorkOrderBasicUnitDayCountEntity::getWorkOrderNumber));
        double theoryWorkingHour = workOrderNumbers.stream().mapToDouble(workOrderNumber -> {
            List<WorkOrderBasicUnitDayCountEntity> workOrderDayCounts = workOrderNumberDayCountGroup.getOrDefault(workOrderNumber, Collections.emptyList());
            double orderFinishQuantity = workOrderDayCounts.stream().mapToDouble(WorkOrderBasicUnitDayCountEntity::getCount).filter(Objects::nonNull).sum();
            if (orderFinishQuantity == 0) {
                log.debug("[设备oee]工单完成数=0. 设备名称：{}, 工单号：{}", deviceEntity.getDeviceName(), workOrderNumber);
                return 0d;
            }
            CapacityVO capacityVO = workOrderCapacityMap.get(workOrderNumber);
            if (capacityVO == null) {
                log.debug("[设备oee]工单未找到产能. 设备名称：{}, 工单号：{}", deviceEntity.getDeviceName(), workOrderNumber);
                return 0d;
            } else {
                // 理论产出工时 = 工单产出数 / 标准产能
                return NullableDouble.of(orderFinishQuantity).div(capacityVO.getCapacity()).cal(0);
            }
        }).sum();

        // v3.22 额定工时
        Double ratedWorkHour = workCalendarService.traceWorkDuration(deviceEntity.getDeviceId(), ModelEnum.DEVICE.getType(), now);
        // 资源投入记录
        List<WorkOrderBasicUnitInputRecordEntity> basicUnitInputRecords = CollectionUtils.isEmpty(workOrderNumbers) ? Collections.emptyList() :
                workOrderBasicUnitInputRecordService.lambdaQuery()
                        .eq(WorkOrderBasicUnitInputRecordEntity::getWorkCenterType, WorkCenterTypeEnum.DEVICE.getCode())
                        .eq(WorkOrderBasicUnitInputRecordEntity::getProductionBasicUnitId, deviceEntity.getDeviceId())
                        .in(WorkOrderBasicUnitInputRecordEntity::getWorkOrderNumber, workOrderNumbers)
                        // 投产开始时间 < 今天最晚时刻
                        .lt(WorkOrderBasicUnitInputRecordEntity::getStartTime, endTime)
                        .and(o -> o
                                // 投产结束时间 > 今天最早时刻 || 投产结束时间为空
                                .gt(WorkOrderBasicUnitInputRecordEntity::getEndTime, outputBeginTime)
                                .or()
                                .isNull(WorkOrderBasicUnitInputRecordEntity::getEndTime)
                        )
                        .list();
        int inputWorkOrderCount = (int) basicUnitInputRecords.stream().map(WorkOrderBasicUnitInputRecordEntity::getWorkOrderNumber).distinct().count();
        // 资源投入工时
        double resourceWorkingHour = basicUnitInputRecords.stream().mapToDouble(e -> e.getDurationH(outputBeginTime, endTime)).sum();
        // 告警次数
        int alarmCount = alarmService.lambdaQuery()
                .between(AlarmEntity::getAlarmTime, outputBeginTime, endTime)
                .and(w -> w.in(!CollectionUtils.isEmpty(workOrderNumbers), AlarmEntity::getWorkOrderNumber, workOrderNumbers)
                        .or().eq(AlarmEntity::getDeviceId, deviceEntity.getDeviceId())
                ).count().intValue();
        // 其他附属信息（产品要求冗余，其实没啥用, 还浪费资源）
        // 模型
        ModelEntity model = modelService.getById(deviceEntity.getModelId());
        // 关联产线
        ProductionLineEntity line = productionLineService.getById(deviceEntity.getProductionLineId());
        // 工位
        FacilitiesEntity fac = facilitiesService.getById(deviceEntity.getFid());
        // 工作中心
        WorkCenterDeviceEntity workCenterDevice = workCenterDeviceService.lambdaQuery().eq(WorkCenterDeviceEntity::getDeviceId, deviceEntity.getDeviceId()).last("limit 1").one();
        WorkCenterEntity workCenters = workCenterDevice == null ? null : workCenterService.getById(workCenterDevice.getWorkCenterId());
        // 车间
        GridEntity grid = gridService.getById(deviceEntity.getGid());


        //插入到RecordDeviceOeeEntity表中
        MetricsDeviceOeeEntity build = MetricsDeviceOeeEntity.builder()
                .deviceId(deviceEntity.getDeviceId())
                .deviceName(deviceEntity.getDeviceName())
                .deviceCode(deviceEntity.getDeviceCode())
                .deviceModelType(Optional.ofNullable(model).map(ModelEntity::getName).orElse(null))
                .state(deviceEntity.getState())
                .stateName(DevicesStateEnum.getNameByCode(deviceEntity.getState()))
                .relateLineName(Optional.ofNullable(line).map(ProductionLineEntity::getName).orElse(null))
                .relateFacName(Optional.ofNullable(fac).map(FacilitiesEntity::getFname).orElse(null))
                .workCenterId(Optional.ofNullable(workCenters).map(WorkCenterEntity::getId).orElse(null))
                .workCenterName(Optional.ofNullable(workCenters).map(WorkCenterEntity::getName).orElse(null))
                .gid(Optional.ofNullable(grid).map(GridEntity::getGid).orElse(null))
                .gname(Optional.ofNullable(grid).map(GridEntity::getGname).orElse(null))
                .theoreticalSpeed(theoreticalSpeed)
                .amount(qualified)
                .unqualified(unqualified)
                .runTime(running)
                .loadTime(workDurationUpToNowTime)
                .yield(yield)
                .performance(performanceEfficiency)
                .timeEfficiency(timeEfficiency)
                .oee(oee > 1 ? 1 : oee)
                .recordDate(recordDate)
                .planQuantity(workOrderPlanQuantity)
                .planAchievementRate(NullableDouble.of(workOrderFinishQuantity).div(workOrderPlanQuantity).cal())
                .theoryWorkingHour(theoryWorkingHour)
                // v3.22
                .ratedWorkHour(ratedWorkHour)
                .inputWorkOrderCount(inputWorkOrderCount)
                .resourceWorkingHour(resourceWorkingHour)
                .alarmCount(alarmCount)
                .build();
        MetricsDeviceOeeEntity old = metricsDeviceOeeService.lambdaQuery()
                .eq(MetricsDeviceOeeEntity::getDeviceId, deviceEntity.getDeviceId())
                .eq(MetricsDeviceOeeEntity::getRecordDate, recordDate)
                .last("limit 1")
                .one();
        if (old == null) {
            build.setCreateTime(now);
        } else {
            build.setId(old.getId());
            build.setUpdateTime(now);
        }
        metricsDeviceOeeService.saveOrUpdate(build);

        // 阈值判断
        if (targetModelEntity != null) {
            targetThresholdCommonService.judgeThreshold(targetModelEntity, build.getOee(), deviceEntity.getDeviceId(), deviceEntity.getDeviceCode());
        }
        targetAlarmService.triggerAlarmInner(targetModel, Collections.singletonList(build));
    }

    private double getTheoreticalSpeed(DeviceEntity deviceEntity, boolean countByOrder) {
        Integer lineId = deviceEntity.getProductionLineId();
        Double theoreticalSpeed = null;
        //通过工单计数，通过工单查询理论生产速度
        if (countByOrder) {
            String workOrderNumber = orderExecuteSeqService.getCalOrderByDeviceId(deviceEntity.getDeviceId());
            if (StringUtils.isBlank(workOrderNumber) && lineId != null) {
                //根据产线id查询产线、工位数量报工表中最新的一条工单的产线报工记录
                workOrderNumber = orderExecuteSeqService.getCalOrderByLineId(lineId);
            }
            if (StringUtils.isNotBlank(workOrderNumber)) {
                WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
                //3-1.查询理论生产速度---工序下的
                theoreticalSpeed = getYieldByCraft(deviceEntity, workOrderEntity);
                ProductionLineEntity lineEntity = productionLineService.getById(lineId);
                if (theoreticalSpeed == null && lineEntity != null) {
                    //3-2.查询理论生产速度---产线下的产能(根据产线id和产线下对应的工单的物料编码得到)
                    CapacityEntity capacity = capacityService.getCapacity(CapacityGetDTO.builder()
                            .materialCode(workOrderEntity.getMaterialCode())
                            .mainResourceDTOS(Collections.singletonList(ProductionResourceDTO.builder()
                                    .workCenterType(WorkCenterTypeEnum.LINE.getCode())
                                    .productionBasicUnitId(lineEntity.getProductionLineId())
                                    .build()))
                            .relatedResourceDTOS(Collections.singletonList(ProductionResourceDTO.builder()
                                    .workCenterType(WorkCenterTypeEnum.LINE.getCode())
                                    .productionBasicUnitId(lineEntity.getProductionLineId())
                                    .build()))
                            .build()
                    );

                    theoreticalSpeed = Objects.isNull(capacity) ? null : capacity.getCapacity();
                }
            }
        }
        // 默认产能
        if (theoreticalSpeed == null) {
            String areaCode = null;
            if (deviceEntity.getAid() != null) {
                AreaEntity area = areaService.getById(deviceEntity.getAid());
                areaCode = area.getAcode();
            }
            WorkCenterDeviceEntity workCenterDeviceEntity = workCenterDeviceService.lambdaQuery().eq(WorkCenterDeviceEntity::getDeviceId, deviceEntity.getDeviceId()).one();
            Integer workCenterId = null;
            if (workCenterDeviceEntity != null) {
                workCenterId = workCenterDeviceEntity.getWorkCenterId();
            }
            CapacityEntity capacity = capacityService.getCapacity(CapacityGetDTO.builder()
                    .workCenterId(workCenterId)
                    .mainResourceDTOS(Collections.singletonList(ProductionResourceDTO.builder()
                            .workCenterType(WorkCenterTypeEnum.DEVICE.getCode())
                            .productionBasicUnitId(deviceEntity.getDeviceId())
                            .build()))
                    .relatedResourceDTOS(Collections.singletonList(ProductionResourceDTO.builder()
                            .workCenterType(WorkCenterTypeEnum.DEVICE.getCode())
                            .productionBasicUnitId(deviceEntity.getDeviceId())
                            .build()))
                    .areaCode(areaCode)
                    .build()
            );
            if (capacity != null) {
                theoreticalSpeed = capacity.getCapacity();
            }
        }
        if (theoreticalSpeed == null) {
            log.info("[设备oee]未找到产能产能. 设备名称：{}", deviceEntity.getDeviceName());
        }
        return NullableDouble.of(theoreticalSpeed).cal(0);
    }

    /**
     * 查询开动时间，需要根据模型id判断设备是否配置了自动指标和手动指标，若都没有配置，开动时间=负荷时间
     *
     * @param modelId
     * @param workDurationUpToNowTime
     * @param recordDate
     * @param deviceId
     * @return
     */
    private Double getRunningByModelId(Integer modelId, Double workDurationUpToNowTime, Date recordDate, Integer deviceId, Date outputBeginTime, Date date) {
        Double running = 0.0;
        //根据模型id查询对应的自动指标对象
        List<TargetModelEntity> targetModelEntityList = targetModelService.getRunningTargetByModelId(modelId);
        //根据模型id查询对应的手动指标对象
        List<DictEntity> manualTargetList = dictService.getManualRunningTargetByModelId(modelId);

        //配置了手动指标的情况
        if (!CollectionUtils.isEmpty(manualTargetList)) {
            LambdaQueryWrapper<RecordDeviceDayUnionEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(RecordDeviceDayUnionEntity::getRecordDate, recordDate).eq(RecordDeviceDayUnionEntity::getDeviceId, deviceId)
                    .isNotNull(RecordDeviceDayUnionEntity::getRunTime);
            List<RecordDeviceDayUnionEntity> entities = recordDeviceDayUnionMapper.selectList(wrapper);
            if (!CollectionUtils.isEmpty(entities)) {
                running = entities.stream().mapToDouble(RecordDeviceDayUnionEntity::getRunTime).sum();
            }
        } else if (!CollectionUtils.isEmpty(targetModelEntityList)) {
            running = getRunning(recordDate, deviceId);
        } else {
            //开动时间=负荷时间
            running = workDurationUpToNowTime;
        }

        return running;
    }

    private Double getRunning(Date recordDate, Integer deviceId) {
        Double running = 0.0;
        //缓存中获取
        String deviceRunKey = RedisKeyPrefix.getDeviceRunEntity(deviceId, DateUtil.dateStr(recordDate));
        RecordDeviceRunEntity recordDeviceRunEntity = JSONObject.parseObject((String) redisTemplate.opsForValue().get(deviceRunKey), RecordDeviceRunEntity.class);

        if (recordDeviceRunEntity != null) {
            running = recordDeviceRunEntity.getRunning().doubleValue();
            //分钟转换为小时
            running = MathUtil.divideDouble(running, 60, 2);
            return running;
        }
        recordDeviceRunEntity = recordDeviceRunService.getByDeviceIdAndDate(deviceId, recordDate);

        if (recordDeviceRunEntity != null) {
            running = recordDeviceRunEntity.getRunning().doubleValue();
            //分钟转换为小时
            running = MathUtil.divideDouble(running, 60, 2);
            return running;
        }

        MetricsDeviceStateDailyEntity one = metricsDeviceStateDailyService.lambdaQuery()
                .eq(MetricsDeviceStateDailyEntity::getRecordDate, recordDate)
                .eq(MetricsDeviceStateDailyEntity::getDeviceId, deviceId).one();

        if (one != null) {
            running = one.getRunning().doubleValue();
            //分钟转换为小时
            running = MathUtil.divideDouble(running, 60, 2);
        }
        return running;
    }

    /**
     * 3-1.查询理论生产速度---工序下的
     *
     * @param deviceEntity
     * @param workOrderEntity
     * @return
     */
    private Double getYieldByCraft(DeviceEntity deviceEntity, WorkOrderEntity workOrderEntity) {
        Double yield = null;
        //根据工单物料编码查询对应的工艺
        CraftEntity craftEntity = craftService.getCraftByMaterialCode(workOrderEntity.getMaterialCode());
        //查询工艺所有带设备类型的工序
        Map<Integer, Double> deviceSpeedMap;
        if (craftEntity != null) {
            //根据工艺id查询map<模型id,产能>
            deviceSpeedMap = procedureDeviceTypeService.getAllDeviceSpeedInCraft(craftEntity.getCraftId());
            if (deviceSpeedMap.containsKey(deviceEntity.getModelId())) {
                yield = deviceSpeedMap.get(deviceEntity.getModelId());
            }
        }
        return yield;
    }

}
