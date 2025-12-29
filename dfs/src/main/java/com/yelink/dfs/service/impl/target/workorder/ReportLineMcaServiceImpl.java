package com.yelink.dfs.service.impl.target.workorder;

import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.ReportType;
import com.yelink.dfs.constant.model.FacilitiesCountTypeEnum;
import com.yelink.dfs.constant.reportline.ReportLineTypeEnum;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitRelationEntity;
import com.yelink.dfs.entity.order.WorkOrderDeviceRelevanceEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderProcedureRelationEntity;
import com.yelink.dfs.entity.order.dto.McaProcessDataDTO;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfs.entity.target.record.ReportLineProcedureEntity;
import com.yelink.dfs.open.v1.aksk.ams.ExtProductOrderInterface;
import com.yelink.dfs.service.capacity.CapacityService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.RedisCallBackService;
import com.yelink.dfs.service.common.config.BusinessConfigValueService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.impl.target.line.LineBeatImpl;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.order.OrderExecuteSeqService;
import com.yelink.dfs.service.order.RecordDeviceDayCountService;
import com.yelink.dfs.service.order.RecordWorkOrderDayCountService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitCountService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfs.service.order.WorkOrderDeviceRelevanceService;
import com.yelink.dfs.service.order.WorkOrderProcedureRelationService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.sensor.MemoryCalApplyService;
import com.yelink.dfs.service.target.record.RecordLineInputOutputOrderService;
import com.yelink.dfs.service.target.record.ReportCountService;
import com.yelink.dfs.service.target.record.ReportDayCountService;
import com.yelink.dfs.service.target.record.ReportLineProcedureService;
import com.yelink.dfs.service.target.record.ReportLineService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ams.AmsEventTypeEnum;
import com.yelink.dfscommon.constant.dfs.config.ConfigConstant;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.dto.ams.open.order.ProductOrderSelectOpenDTO;
import com.yelink.dfscommon.entity.ams.ProductOrderEntity;
import com.yelink.dfscommon.entity.dfs.FacCalEuiEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.JacksonUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static java.util.stream.Collectors.toList;

/**
 * 工单产量处理
 *
 * @author zengzhengfu
 * @Date 2021-03-03 15:47
 */
@Slf4j
@Service(Constant.REPORT_LINE + Constant.MCA_SERVICE)
public class ReportLineMcaServiceImpl implements MemoryCalApplyService {
    @Resource
    protected ReportCountService reportCountService;
    @Resource
    protected ReportLineService reportLineService;
    @Resource
    protected DictService dictService;
    @Resource
    protected FacilitiesService facilitiesService;
    @Resource
    protected WorkOrderService workOrderService;
    @Resource
    protected RedissonClient redissonClient;
    @Resource
    protected WorkPropertise workPropertise;
    //    @Resource
//    protected AssignmentInterface assignmentInterface;
    @Resource
    protected RecordWorkOrderDayCountService recordWorkOrderDayCountService;
    @Resource
    protected RecordLineInputOutputOrderService recordLineInputOutputOrderService;
    @Resource
    protected ReportDayCountService reportDayCountService;
    @Resource
    protected RedisTemplate redisTemplate;
    @Resource
    protected WorkCenterService workCenterService;
    @Resource
    protected RecordDeviceDayCountService recordDeviceDayCountService;
    @Resource
    protected RedisCallBackService redisCallBackService;
    @Resource
    private OrderExecuteSeqService orderExecuteSeqService;
    @Resource
    protected CapacityService capacityService;
    @Resource
    protected WorkOrderProcedureRelationService workOrderProcedureRelationService;
    @Resource
    protected CraftProcedureService craftProcedureService;
    @Resource
    protected ModelService modelService;
    @Resource
    protected ReportLineProcedureService reportLineProcedureService;
    @Resource
    protected WorkOrderBasicUnitCountService workOrderBasicUnitCountService;
    @Resource
    protected WorkOrderBasicUnitRelationService workOrderBasicUnitRelationService;
    @Resource
    protected WorkOrderDeviceRelevanceService workOrderDeviceRelevanceService;
    @Resource
    protected DeviceService deviceService;
    @Resource
    protected MessagePushToKafkaService messagePushToKafkaService;
    @Resource
    protected ExtProductOrderInterface extProductOrderInterface;
    @Resource
    protected LineBeatImpl lineBeatImpl;
    @Resource
    protected BusinessConfigValueService businessConfigValueService;

    @Override
    public void deal(String eui, Integer currentCountId, double count, FacCalEuiEntity entity) {
        Date now = new Date();
        Date recordDate = dictService.getRecordDate(now);
        if (entity.getLineId() != null) {
            lineBeatImpl.saveBeat(eui, count);
        }
        //插入设备每日产量表
        if (entity.getDeviceId() != null) {
            recordDeviceDayCountService.updateDeviceDayCountBySensor(eui, entity.getDeviceId(), count, null, recordDate);
        }

        //作业工单模式
        /*if (entity.getLineId() != null && workCenterService.isOperationByLineId(entity.getLineId())) {
            assignmentInterface.reportLineMemoryCal(eui, currentCountId, count, entity);
            return;
        }
        if (entity.getDeviceId() != null && workCenterService.isOperationByDeviceId(entity.getDeviceId())) {
            assignmentInterface.reportLineMemoryCal(eui, currentCountId, count, entity);
            return;
        }*/

        boolean isCalSingle = !facilitiesService.getIsCalConcurrently(entity.getFid());

        List<String> orderExecuteSeqEntities = orderExecuteSeqService.getCalOrder(entity.getDeviceId(), entity.getLineId(), isCalSingle);

        //处理多个工单
        for (String getOrderNumber : orderExecuteSeqEntities) {
            dealMultiWorkOrder(getOrderNumber, count, now, recordDate, entity);
        }
    }

    private void dealMultiWorkOrder(String workOrderNumber, double count, Date now, Date recordDate, FacCalEuiEntity entity) {
        RLock lock = redissonClient.getLock(RedisKeyPrefix.MEMORY_CAL_REPORT_WORK_ORDER + workOrderNumber);
        try {
            int waitTime = 30;
            int leaseTime = 30;
            if (lock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS)) {
                //只有一个线程能该操作该工单（绑定多个计数器的情况）
                ReportLineMcaServiceImpl reportLineMcaService = SpringUtil.getBean(ReportLineMcaServiceImpl.class);
                reportLineMcaService.dealWorkOrder(count, workOrderNumber, now, recordDate, entity);
                //解锁
                if (lock.isHeldByCurrentThread()) {
                    lock.unlock();
                }
            }
        } catch (Exception e) {
            //解锁
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
            log.error("", e);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void dealWorkOrder(double count, String workOrderNumber, Date now, Date recordDate, FacCalEuiEntity entity) {
        WorkOrderEntity workOrder = getSimpleWorkOrderByNumber(workOrderNumber);
        if (workOrder == null) {
            return;
        }
        FacilitiesEntity fac = facilitiesService.getFacilitiesByCache(entity.getFid());
        //工序报工
        reportProcedure(entity.getDeviceId(), fac, workOrder, now, count);

        //不是计数工位则return
        if (fac != null && !FacilitiesCountTypeEnum.reportCode.contains(fac.getIsCheck())) {
            return;
        }

        count = getCountOfDiffScenarios(count, workOrder);
        List<ReportLineEntity> reportLineList = reportLineService.getByWorkOrder(workOrderNumber, null);
        List<ReportLineEntity> autoList = reportLineList.stream()
                .filter(o -> o.getType().equals(ReportType.AUTO.getType()))
                .collect(toList());

        McaProcessDataDTO relevanceMcaDTO = this.getMcaProcessDataDTO(workOrderNumber, entity, workOrder, autoList);

        List<ReportLineEntity> autoCollect = relevanceMcaDTO.getAutoCollect();
        List<ReportLineEntity> autoNotMatch = CollectionUtils.isEmpty(relevanceMcaDTO.getAutoNotMatch()) ? new ArrayList<>() : relevanceMcaDTO.getAutoNotMatch();
        String relevanceDeviceCode = relevanceMcaDTO.getRelevanceDeviceCode();
        Integer relevanceDeviceId = relevanceMcaDTO.getRelevanceDeviceId();
        Integer basicUnitId = relevanceMcaDTO.getBasicUnitId();

        ReportLineEntity autoRecord = null;
        if (!CollectionUtils.isEmpty(autoCollect)) {
            autoRecord = autoCollect.get(0);
        }

        //手动报工
        List<ReportLineEntity> reportRecords = reportLineList.stream()
                .filter(o -> o.getType().equals(ReportType.REPORT.getType()) && o.getFinishCount() != null)
                .collect(toList());
        //其余的报工记录=手动报工+除当前设备的报工记录
        reportRecords.addAll(autoNotMatch);

        double sum = reportRecords.stream().filter(o -> o.getFinishCount() != null)
                .mapToDouble(ReportLineEntity::getFinishCount).sum();

        boolean success;
        double totalAutoCount;
        if (autoRecord != null) {
            //更新自动报工
            autoRecord.setReportDate(recordDate);
            autoRecord.setReportTime(now);
            totalAutoCount = autoRecord.getFinishCount() + count;
            success = reportLineService.updateReportLineByProgress(autoRecord, totalAutoCount, now) > 0;
        } else {
            totalAutoCount = count;
            //工作中心是设备的自动报工记录，按工单+设备维度
            reportLineService.addAutoReportLine(workOrder, count, null, now, entity.getDeviceId(), relevanceDeviceId, relevanceDeviceCode);
            success = true;
        }
        if (!success) {
            return;
        }

        //读取配置，如果自动报工不计入工单完成量，则返回
        if (businessConfigValueService.getValueByRedis(ConfigConstant.AUTO_REPORT_COUNT_FINISH).equals(Constant.FALSES)) {
            //设置计数器累计参考值(累计报工数)
            WorkOrderEntity build = WorkOrderEntity.builder().workOrderId(workOrder.getWorkOrderId())
                    .autoCount(workOrder.getAutoCount() + count).build();
            workOrderService.updateById(build);
            return;
        }

        //更新自动报工记录成功，更新工单
        WorkOrderEntity build = WorkOrderEntity.builder().workOrderId(workOrder.getWorkOrderId())
                .finishCount(totalAutoCount + sum).build();
        Double quantity = getQuantity(workOrder);
        if (quantity != null && quantity != 0) {
            build.setProgress(build.getFinishCount() / quantity);
        }
//        workOrderService.updateById(build);

        //查询标准产能
        Double capacity = capacityService.getYieldByCapacity(workOrder.getLineCode(), workOrder.getMaterialCode());
        build.setEffectiveWorkingHour(capacity == null ? null : build.getFinishCount() / capacity);
        //设置计数器累计参考值(累计报工数)
        build.setAutoCount(workOrder.getAutoCount() + count);
        workOrderService.updateById(build);
//        workOrderService.updateByIdWithAlarm(build);

        workOrder.setFinishCount(build.getFinishCount());
        //使用redis回调更新工单每日完成量
        String callBackKey = RedisKeyPrefix.UPDATE_WORK_ORDER_DAY_COUNT_BY_COUNTER + workOrder.getWorkOrderNumber() + Constant.SPECIAL_SEP + basicUnitId + Constant.SPECIAL_SEP + relevanceDeviceId;
        boolean setIfAbsent = redisTemplate.opsForValue().setIfAbsent(callBackKey, 1, 30, TimeUnit.SECONDS);
        if (setIfAbsent) {
            redisCallBackService.saveOrUpdateByKey(callBackKey, String.valueOf(1), 30, TimeUnit.SECONDS);
        }

        //使用redis回调更新订单进度
        String productOrderCallBackKey = RedisKeyPrefix.UPDATE_PRODUCT_ORDER_BY_COUNTER + workOrder.getWorkOrderNumber();
        boolean ifAbsent = redisTemplate.opsForValue().setIfAbsent(productOrderCallBackKey, 1, 5, TimeUnit.MINUTES);
        if (ifAbsent) {
            redisCallBackService.saveOrUpdateByKey(productOrderCallBackKey, String.valueOf(1), 5, TimeUnit.MINUTES);
        }

        //更新每日报工表
        //reportDayCountService.addCount(workOrder, count, recordDate);
        WorkOrderEntity workOrderEntity = this.getSimpleWorkOrderByNumber(workOrderNumber);

        //事务回调方法，事务成功提交之后执行
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
                @Override
                public void afterCommit() {
                    //发送websocket消息
                    workOrderService.sendWebSocket(workOrderEntity);
                    //更新工单生产基本单元产量表
                    workOrderService.sendWebSocket(workOrderEntity);
                    if (basicUnitId != null) {
                        workOrderBasicUnitCountService.addRecord(workOrder, basicUnitId, true);
                    }
                    if (relevanceDeviceId != null) {
                        workOrderBasicUnitCountService.addRecord(workOrder, relevanceDeviceId, false);
                    }
                }
            });
        }
    }

    public void updateProductProgressCallBack(String workOrderNumber) {
        WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
        if (StringUtils.isBlank(workOrder.getProductOrderNumber())) {
            return;
        }
        PageResult<ProductOrderEntity> pageResult = extProductOrderInterface.getPage(
                ProductOrderSelectOpenDTO.builder()
                        .isShowSimpleInfo(true)
                        .productOrderNumbers(Collections.singletonList(workOrder.getProductOrderNumber())).build()
        );

        if (CollectionUtils.isEmpty(pageResult.getRecords())) {
            return;
        }

        messagePushToKafkaService.pushNewMessage(pageResult.getRecords().get(0), Constants.KAFKA_VALUE_CHAIN_TOPIC, AmsEventTypeEnum.PRODUCT_ORDER_PROCESS_CAL);
    }

    /**
     * 工序报工
     *
     * @param deviceId
     * @param workOrder
     * @param now
     * @param count
     */
    private void reportProcedure(Integer deviceId, FacilitiesEntity fac, WorkOrderEntity workOrder, Date now, double count) {
        if (fac == null) {
            return;
        }
        String workOrderNumber = workOrder.getWorkOrderNumber();
        String key = RedisKeyPrefix.getWorkOrderProcedureByFid(workOrderNumber, fac.getFid());
        CraftProcedureEntity craftProcedure;
        String craftProcedureJson = (String) redisTemplate.opsForValue().get(key);

        if (StringUtils.isNotBlank(craftProcedureJson)) {
            if (Constant.NULL.equals(craftProcedureJson)) {
                return;
            }
            craftProcedure = JacksonUtil.parseObject(craftProcedureJson, CraftProcedureEntity.class);
        } else {
            //查询工单工序关联关系
            List<WorkOrderProcedureRelationEntity> list = workOrderProcedureRelationService.lambdaQuery()
                    .select(WorkOrderProcedureRelationEntity::getCraftProcedureId)
                    .eq(WorkOrderProcedureRelationEntity::getWorkOrderNumber, workOrderNumber).list();
            if (CollectionUtils.isEmpty(list)) {
                redisTemplate.opsForValue().set(key, Constant.NULL);
                return;
            }
            //工位类型 -> 工艺工序
            ModelEntity model = modelService.getById(fac.getModelId());

            List<Integer> craftProcedureIds = list.stream().map(WorkOrderProcedureRelationEntity::getCraftProcedureId).collect(toList());
            List<CraftProcedureEntity> matchCraftProcedure = craftProcedureService.lambdaQuery()
                    .in(CraftProcedureEntity::getId, craftProcedureIds)
                    .eq(CraftProcedureEntity::getFacType, model.getName())
                    .list();
            if (CollectionUtils.isEmpty(matchCraftProcedure)) {
                redisTemplate.opsForValue().set(key, Constant.NULL);
                return;
            }
            craftProcedure = matchCraftProcedure.get(0);
            redisTemplate.opsForValue().set(key, JacksonUtil.toJSONString(craftProcedure));
        }

        //查询自动报工记录
        ReportLineProcedureEntity one = reportLineProcedureService.lambdaQuery()
                .select(ReportLineProcedureEntity::getId, ReportLineProcedureEntity::getFinishCount)
                .eq(ReportLineProcedureEntity::getType, ReportLineTypeEnum.AUTO.getCode())
                .eq(ReportLineProcedureEntity::getWorkOrderNumber, workOrderNumber)
                .eq(deviceId != null, ReportLineProcedureEntity::getDeviceId, deviceId)
                .eq(ReportLineProcedureEntity::getCraftProcedureId, craftProcedure.getId())
                .one();
        if (one == null) {
            boolean lastProcedure = Constant.YES.equals(craftProcedure.getIsLastProcedure());
            ReportLineProcedureEntity reportLineProcedure = ReportLineProcedureEntity.builder()
                    .type(ReportLineTypeEnum.AUTO.getCode())
                    .workOrderNumber(workOrderNumber)
                    .craftProcedureId(craftProcedure.getId())
                    .lastProcedure(lastProcedure)
                    .lineId(workOrder.getLineId())
                    .teamId(workOrder.getTeamId())
                    .deviceId(deviceId)
                    .startTime(now)
                    .recordDate(dictService.getRecordDate(now))
                    .finishCount(count)
                    .createTime(now)
                    .build();
            reportLineProcedureService.save(reportLineProcedure);
        } else {
            ReportLineProcedureEntity reportLineProcedure = ReportLineProcedureEntity.builder()
                    .id(one.getId())
                    .finishCount(count + one.getFinishCount())
                    .endTime(now)
                    .build();
            reportLineProcedureService.updateById(reportLineProcedure);
        }
    }


    public WorkOrderEntity getSimpleWorkOrderByNumber(String workOrderNumber) {

        return workOrderService.lambdaQuery()
                .select(WorkOrderEntity::getWorkOrderId,
                        WorkOrderEntity::getWorkOrderNumber,
                        WorkOrderEntity::getLineId,
                        WorkOrderEntity::getLineName,
                        WorkOrderEntity::getDeviceId,
                        WorkOrderEntity::getCoefficient,
                        WorkOrderEntity::getPackageQuantity,
                        WorkOrderEntity::getPlanQuantity,
                        WorkOrderEntity::getAutoCount,
                        WorkOrderEntity::getMaterialCode,
                        WorkOrderEntity::getWorkCenterType,
                        WorkOrderEntity::getWorkCenterId,
                        WorkOrderEntity::getWorkCenterName
                )
                .eq(WorkOrderEntity::getWorkOrderNumber, workOrderNumber).one();
    }

    /**
     * 不同场景的报工计算
     */
    protected Double getCountOfDiffScenarios(Double increaseCount, WorkOrderEntity workOrder) {
        // 报工系数
        double coefficient = workOrder.getCoefficient() == null ? 1 : workOrder.getCoefficient();
        increaseCount = coefficient * increaseCount;
        return increaseCount;
    }

    private Double getQuantity(WorkOrderEntity workOrderEntity) {
        Double packageQuantity = workOrderEntity.getPackageQuantity();
        Double planQuantity = workOrderEntity.getPlanQuantity();
        return packageQuantity != null ? packageQuantity : planQuantity;
    }

    public McaProcessDataDTO getMcaProcessDataDTO(String workOrderNumber, FacCalEuiEntity entity, WorkOrderEntity workOrder, List<ReportLineEntity> autoList) {
        McaProcessDataDTO mcaProcessDataDTO;
        String workCenterType = workOrder.getWorkCenterType();
        if (WorkCenterTypeEnum.DEVICE.getCode().equals(workCenterType)) {
            mcaProcessDataDTO = McaProcessDataDTO.builder()
                    .autoCollect(autoList.stream().filter(o -> o.getDeviceId() != null && o.getDeviceId().equals(entity.getDeviceId())).collect(toList()))
                    .autoNotMatch(autoList.stream().filter(o -> o.getDeviceId() != null && !o.getDeviceId().equals(entity.getDeviceId())).collect(toList()))
                    .basicUnitId(entity.getDeviceId())
                    .build();
        } else {
            //关联资源是设备,按关联资源分开
            //设置autoCollect、autoNotMatch
            mcaProcessDataDTO = this.dealIfRelevanceIsDevice(workOrder.getWorkOrderId(), entity.getDeviceId(), autoList);
        }

        if (mcaProcessDataDTO == null) {
            //生产基本单元为产线、班组的自动报工记录
            mcaProcessDataDTO = McaProcessDataDTO.builder().autoCollect(autoList).build();
        }

        if (WorkCenterTypeEnum.LINE.getCode().equals(workCenterType)) {
            mcaProcessDataDTO.setBasicUnitId(workOrder.getLineId());
        } else {
            //查询投产班组
            List<WorkOrderBasicUnitRelationEntity> list = workOrderBasicUnitRelationService.lambdaQuery()
                    .select(WorkOrderBasicUnitRelationEntity::getProductionBasicUnitId)
                    .eq(WorkOrderBasicUnitRelationEntity::getIsProducing, true)
                    .eq(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber, workOrderNumber).list();
            if (CollectionUtils.isEmpty(list)) {
                return null;
            }
            mcaProcessDataDTO.setBasicUnitId(list.get(0).getProductionBasicUnitId());
        }
        return mcaProcessDataDTO;
    }

    private McaProcessDataDTO dealIfRelevanceIsDevice(Integer workOrderId, Integer relevanceDeviceId, List<ReportLineEntity> autoList) {
        if (relevanceDeviceId == null) {
            return null;
        }
        //获取工单的关联资源
        List<WorkOrderDeviceRelevanceEntity> list = workOrderDeviceRelevanceService.getByWorkOrderIdFromRedis(workOrderId);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }

        List<Integer> deviceIds = list.stream().map(WorkOrderDeviceRelevanceEntity::getDeviceId).collect(toList());
        if (!deviceIds.contains(relevanceDeviceId)) {
            return null;
        }
        DeviceEntity deviceByRedis = deviceService.getDeviceByRedis(relevanceDeviceId);
        //如果设备是关联资源则需要按设备区生产自动报工记录
        List<ReportLineEntity> autoCollect = autoList.stream().filter(o -> o.getResourceDeviceCode() != null && o.getResourceDeviceCode().equals(deviceByRedis.getDeviceCode())).collect(toList());
        List<ReportLineEntity> autoNotMatch = autoList.stream().filter(o -> o.getResourceDeviceCode() != null && !o.getResourceDeviceCode().equals(deviceByRedis.getDeviceCode())).collect(toList());
        return McaProcessDataDTO.builder()
                .autoCollect(autoCollect)
                .autoNotMatch(autoNotMatch)
                .relevanceDeviceCode(deviceByRedis.getDeviceCode())
                .relevanceDeviceId(deviceByRedis.getDeviceId())
                .build();
    }

}
