package com.yelink.dfs.service.impl.common;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.product.MaterialStateEnum;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.entity.attendance.AttendanceEntity;
import com.yelink.dfs.entity.barcode.BarCodeEntity;
import com.yelink.dfs.entity.code.CodeReportEntity;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.entity.common.DeleteRecordEntity;
import com.yelink.dfs.entity.common.DeleteReturnException;
import com.yelink.dfs.entity.common.DeleteSelectDto;
import com.yelink.dfs.entity.common.OrderChangeLogEntity;
import com.yelink.dfs.entity.defect.DefectRecordEntity;
import com.yelink.dfs.entity.device.DeviceCalendarEntity;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.event.EventRecordEntity;
import com.yelink.dfs.entity.feed.FeedRecordEntity;
import com.yelink.dfs.entity.furnace.FurnaceEntity;
import com.yelink.dfs.entity.furnace.RefiningFurnaceRecordEntity;
import com.yelink.dfs.entity.iot.WorkOrderBarcodeEntity;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.management.PackageRecordEntity;
import com.yelink.dfs.entity.manufacture.FacUserReportEntity;
import com.yelink.dfs.entity.manufacture.FacWorkOrderEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.order.FacInputRecordEntity;
import com.yelink.dfs.entity.order.InputRecordEntity;
import com.yelink.dfs.entity.order.OrderExecuteSeqEntity;
import com.yelink.dfs.entity.order.OrderWorkOrderEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderCountEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderDayCountEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderLineDayCountEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderMaterialPlanEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.StaffPieceWorkTimeEntity;
import com.yelink.dfs.entity.order.TakeOutApplicationEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitInputRecordEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitRelationEntity;
import com.yelink.dfs.entity.order.WorkOrderDeviceRelevanceEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderFileEntity;
import com.yelink.dfs.entity.order.WorkOrderFlowEntity;
import com.yelink.dfs.entity.order.WorkOrderInputEntity;
import com.yelink.dfs.entity.order.WorkOrderLineRelevanceEntity;
import com.yelink.dfs.entity.order.WorkOrderMaterialCheckMaterialEntity;
import com.yelink.dfs.entity.order.WorkOrderPlanEntity;
import com.yelink.dfs.entity.order.WorkOrderProcedureRelationEntity;
import com.yelink.dfs.entity.order.WorkOrderProductLineRelationEntity;
import com.yelink.dfs.entity.order.WorkOrderTeamEntity;
import com.yelink.dfs.entity.order.WorkOrderTeamRelevanceEntity;
import com.yelink.dfs.entity.order.tmp.TmpMaterialReadinessInspectionEntity;
import com.yelink.dfs.entity.pack.PackageBoxEntity;
import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.ProcedureEntity;
import com.yelink.dfs.entity.product.dto.MaterialEntitySelectDTO;
import com.yelink.dfs.entity.quality.QualityEntity;
import com.yelink.dfs.entity.shift.ShiftCountEntity;
import com.yelink.dfs.entity.target.metrics.MetricsValuationCalEntity;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderDailyEntity;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderEntity;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderHourlyEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceDayRunEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceDayUnionEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceOrderUnionEntity;
import com.yelink.dfs.entity.target.record.RecordLineInputOutputOrderEntity;
import com.yelink.dfs.entity.target.record.RecordLineInputOutputOrderHourEntity;
import com.yelink.dfs.entity.target.record.RecordManualCollectionEntity;
import com.yelink.dfs.entity.target.record.RecordWorkOrderProgressEntity;
import com.yelink.dfs.entity.target.record.RecordWorkOrderStateEntity;
import com.yelink.dfs.entity.target.record.ReportCountEntity;
import com.yelink.dfs.entity.target.record.ReportDayCountEntity;
import com.yelink.dfs.entity.target.record.ReportDeviceOrderFinishEntity;
import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfs.entity.task.TaskLogEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.common.DeleteRecordMapper;
import com.yelink.dfs.mapper.order.WorkOrderProductLineRelationMapper;
import com.yelink.dfs.open.v1.aksk.ams.ExtProductOrderInterface;
import com.yelink.dfs.open.v1.aksk.ams.ExtSaleOrderInterface;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.alarm.AlarmService;
import com.yelink.dfs.service.attendance.AttendanceService;
import com.yelink.dfs.service.barcode.BarCodeService;
import com.yelink.dfs.service.code.CodeReportService;
import com.yelink.dfs.service.code.ProductFlowCodeRecordService;
import com.yelink.dfs.service.code.ProductFlowCodeService;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.common.DeleteRecordService;
import com.yelink.dfs.service.common.OrderChangeLogService;
import com.yelink.dfs.service.common.config.OrderPushDownRecordService;
import com.yelink.dfs.service.defect.DefectRecordService;
import com.yelink.dfs.service.device.DeviceCalendarService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.event.EventRecordService;
import com.yelink.dfs.service.feed.FeedRecordService;
import com.yelink.dfs.service.furnace.FurnaceService;
import com.yelink.dfs.service.furnace.RefiningFurnaceRecordService;
import com.yelink.dfs.service.iot.WorkOrderBarcodeService;
import com.yelink.dfs.service.maintain.MaintainRecordService;
import com.yelink.dfs.service.management.PackageRecordService;
import com.yelink.dfs.service.manufacture.FacUserReportService;
import com.yelink.dfs.service.manufacture.FacWorkOrderService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.order.FacInputRecordService;
import com.yelink.dfs.service.order.InputRecordService;
import com.yelink.dfs.service.order.OrderExecuteSeqService;
import com.yelink.dfs.service.order.OrderWorkOrderService;
import com.yelink.dfs.service.order.RecordWorkOrderCountService;
import com.yelink.dfs.service.order.RecordWorkOrderDayCountService;
import com.yelink.dfs.service.order.RecordWorkOrderLineDayCountService;
import com.yelink.dfs.service.order.RecordWorkOrderMaterialPlanService;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfs.service.order.StaffPieceWorkTimeService;
import com.yelink.dfs.service.order.TakeOutApplicationService;
import com.yelink.dfs.service.order.TmpMaterialReadinessInspectionService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitInputRecordService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfs.service.order.WorkOrderDeviceRelevanceService;
import com.yelink.dfs.service.order.WorkOrderFileService;
import com.yelink.dfs.service.order.WorkOrderFlowService;
import com.yelink.dfs.service.order.WorkOrderInputService;
import com.yelink.dfs.service.order.WorkOrderLineRelevanceService;
import com.yelink.dfs.service.order.WorkOrderMaterialCheckMaterialService;
import com.yelink.dfs.service.order.WorkOrderMaterialListMaterialService;
import com.yelink.dfs.service.order.WorkOrderMaterialListService;
import com.yelink.dfs.service.order.WorkOrderPlanService;
import com.yelink.dfs.service.order.WorkOrderProcedureRelationService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.order.WorkOrderTeamRelevanceService;
import com.yelink.dfs.service.order.WorkOrderTeamService;
import com.yelink.dfs.service.pack.PackageBoxService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.product.CraftService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.product.ProcedureService;
import com.yelink.dfs.service.quality.QualityService;
import com.yelink.dfs.service.shift.ShiftCountService;
import com.yelink.dfs.service.target.metrics.MetricsValuationCalService;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrderDailyService;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrderHourlyService;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrderService;
import com.yelink.dfs.service.target.record.RecordDeviceDayRunService;
import com.yelink.dfs.service.target.record.RecordDeviceDayUnionService;
import com.yelink.dfs.service.target.record.RecordDeviceOrderUnionService;
import com.yelink.dfs.service.target.record.RecordLineInputOutputOrderHourService;
import com.yelink.dfs.service.target.record.RecordLineInputOutputOrderService;
import com.yelink.dfs.service.target.record.RecordManualCollectionService;
import com.yelink.dfs.service.target.record.RecordWorkOrderProgressService;
import com.yelink.dfs.service.target.record.RecordWorkOrderStateService;
import com.yelink.dfs.service.target.record.ReportCountService;
import com.yelink.dfs.service.target.record.ReportDayCountService;
import com.yelink.dfs.service.target.record.ReportDeviceOrderFinishService;
import com.yelink.dfs.service.target.record.ReportLineService;
import com.yelink.dfs.service.task.TaskLogService;
import com.yelink.dfs.service.task.TaskService;
import com.yelink.dfs.service.task.TaskUserConfigService;
import com.yelink.dfs.service.user.SysTeamService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.OrderNumTypeEnum;
import com.yelink.dfscommon.constant.RedisKeyPrefix;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.ModuleEnum;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.dto.dfs.DeleteRecordDetailDto;
import com.yelink.dfscommon.entity.ams.ProductOrderEntity;
import com.yelink.dfscommon.entity.ams.SaleOrderEntity;
import com.yelink.dfscommon.entity.dfs.OrderPushDownRecordEntity;
import com.yelink.dfscommon.entity.dfs.SysTeamEntity;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import com.yelink.dfscommon.entity.dfs.WorkOrderMaterialListEntity;
import com.yelink.dfscommon.entity.dfs.WorkOrderMaterialListMaterialEntity;
import com.yelink.dfs.entity.task.TaskEntity;
import com.yelink.dfs.entity.task.TaskUserConfigEntity;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.MathUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-05-22 11:46
 */
@Slf4j
@Service
@AllArgsConstructor
public class DeleteRecordServiceImpl extends ServiceImpl<DeleteRecordMapper, DeleteRecordEntity> implements DeleteRecordService {

    private SysUserService userService;
    private MessagePushToKafkaService messagePushToKafkaService;
    private ExtProductOrderInterface extProductOrderInterface;
    private ExtSaleOrderInterface extSaleOrderInterface;
    private RedisTemplate<String, Object> redisTemplate;
    private JdbcTemplate jdbcTemplate;

    /**
     * 用于回退的map
     */
    private Map<String, Function<DeleteRecordEntity, Void>> returnMap;

    @Override
    public Page<DeleteRecordEntity> getList(DeleteSelectDto selectDto) {
        int current = Objects.isNull(selectDto.getCurrent()) ? 1 : selectDto.getCurrent();
        int size = Objects.isNull(selectDto.getSize()) ? Integer.MAX_VALUE : selectDto.getSize();
        MaterialEntitySelectDTO materialFields = selectDto.getMaterialFields();
        LambdaQueryWrapper<DeleteRecordEntity> wrapper = new LambdaQueryWrapper<>();

        // 由于物料会被删除, 查物料的方式只能用最基本的方式
        if(materialFields != null) {
            wrapper.like(StringUtils.isNotBlank(materialFields.getCode()), DeleteRecordEntity::getMaterialCode, materialFields.getCode());
            wrapper.like(StringUtils.isNotBlank(materialFields.getName()), DeleteRecordEntity::getMaterialName, materialFields.getName());
        }

//        //使用物料条件查询
//        MaterialSkuEntitySelectDTO skuSelectDTO = MaterialSkuEntitySelectDTO.builder().materialFields(selectDto.getMaterialFields())
//                .materialSkus(selectDto.getMaterialSkus()).build();
//        MaterialSkuDTO skuDTO = materialService.codesAndSkuIdsByMaterialFields(skuSelectDTO);
//        if (skuDTO.getUseConditions()) {
//            List<String> materialCodes = skuDTO.getMaterialCodes();
//            List<Integer> skuIds = skuDTO.getSkuIds();
//            if (CollectionUtils.isEmpty(materialCodes) && CollectionUtils.isEmpty(skuIds)) {
//                wrapper.isNull(DeleteRecordEntity::getOrderNumber);
//            } else {
//                wrapper.in(!CollectionUtils.isEmpty(materialCodes), DeleteRecordEntity::getMaterialCode, materialCodes);
//            }
//        }
        // 根据单号，创建时间分组展示
        wrapper.like(StringUtils.isNotBlank(selectDto.getOrderNumber()), DeleteRecordEntity::getOrderNumber, selectDto.getOrderNumber())
                .eq(StringUtils.isNotBlank(selectDto.getOrderType()), DeleteRecordEntity::getOrderType, selectDto.getOrderType())
                .in(CollUtil.isNotEmpty(selectDto.getOrderTypes()), DeleteRecordEntity::getOrderType, selectDto.getOrderTypes())
                .groupBy(new ArrayList<SFunction<DeleteRecordEntity, ?>>() {{
                    add(DeleteRecordEntity::getOrderNumber);
                    add(DeleteRecordEntity::getOrderType);
                    add(DeleteRecordEntity::getCreateTime);
                }})
                .orderByDesc(DeleteRecordEntity::getCreateTime)
                .orderByDesc(DeleteRecordEntity::getId);
        Page<DeleteRecordEntity> page = this.page(new Page<>(current, size), wrapper);
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return new Page<>();
        }
        showName(page.getRecords());
        return page;
    }

    /**
     * 展示名称
     */
    private void showName(List<DeleteRecordEntity> recordEntities) {
        List<SysUserEntity> sysUserEntities = userService.selectList();
        Map<String, String> nickNames = sysUserEntities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getNickname));
        for (DeleteRecordEntity record : recordEntities) {
            // 展示名称
            record.setCreateByNickName(nickNames.get(record.getCreateBy()));
            record.setOrderTypeName(ModuleEnum.getNameByCode(record.getOrderType()));
            record.setMaterialFields(MaterialEntity.builder().name(record.getMaterialName()).code(record.getMaterialCode()).build());
        }
    }

    @Override
    public List<DeleteRecordEntity> getDetail(DeleteRecordDetailDto detailDto) {
        List<DeleteRecordEntity> recordEntities = this.lambdaQuery().eq(DeleteRecordEntity::getOrderNumber, detailDto.getOrderNumber())
                .eq(DeleteRecordEntity::getOrderType, detailDto.getOrderType())
                .list();
        showName(recordEntities);
        return recordEntities;
    }


    @PostConstruct
    public void returnMap() {
        returnMap.put("dfs_order_change_log", this::returnOrderChangeLog);
        returnMap.put("dfs_bar_code", this::returnBarCode);
        returnMap.put("dfs_device_calendar", this::returnDeviceCalendar);
        returnMap.put("dfs_order_execute_seq", this::returnOrderExecuteSeq);
        returnMap.put("dfs_product_flow_code", this::returnProductFlowCode);
        returnMap.put("dfs_product_flow_code_record", this::returnProductFlowCodeRecord);
        returnMap.put("dfs_code_report", this::returnCodeReport);
        returnMap.put("dfs_record_device_day_union", this::returnRecordDeviceDayUnion);
        returnMap.put("dfs_record_device_order_union", this::returnRecordDeviceOrderUnion);
        returnMap.put("dfs_record_device_day_run", this::returnRecordDeviceDayRun);
        returnMap.put("dfs_report_device_order_finish", this::returnReportDeviceOrderFinish);
        returnMap.put("dfs_record_manual_collection", this::returnRecordManualCollection);
        returnMap.put("dfs_alarm", this::returnAlarm);
        returnMap.put("dfs_attendance", this::returnAttendance);
        returnMap.put("dfs_defect_record", this::returnDefectRecord);
        returnMap.put("dfs_event_record", this::returnEventRecord);
        returnMap.put("dfs_fac_input_record", this::returnFacInputRecord);
        returnMap.put("dfs_fac_user_report", this::returnFacUserReport);
        returnMap.put("dfs_fac_work_order", this::returnFacWorkOrder);
        returnMap.put("dfs_feed_record", this::returnFeedRecord);
        returnMap.put("dfs_furnace", this::returnFurnace);
        returnMap.put("dfs_input_record", this::returnInputRecord);
        returnMap.put("dfs_maintain_record", this::returnMaintainRecord);
        returnMap.put("dfs_order_work_order_relation", this::returnOrderWorkOrder);
        returnMap.put("dfs_package_box", this::returnPackageBox);
        returnMap.put("dfs_package_record", this::returnPackageRecord);
        returnMap.put("dfs_quality", this::returnQuality);
        returnMap.put("dfs_record_line_input_output_order", this::returnRecordLineInputOutputOrder);
        returnMap.put("dfs_record_line_input_output_order_hour", this::returnRecordLineInputOutputOrderHour);
        returnMap.put("dfs_record_work_order_count", this::returnRecordWorkOrderCount);
        returnMap.put("dfs_record_work_order_day_count", this::returnRecordWorkOrderDayCount);
        returnMap.put("dfs_record_work_order_line_day_count", this::returnRecordWorkOrderLineDayCount);
        returnMap.put("dfs_record_work_order_material_plan", this::returnRecordWorkOrderMaterialPlan);
        returnMap.put("dfs_record_work_order_progress", this::returnRecordWorkOrderProgress);
        returnMap.put("dfs_record_work_order_state", this::returnRecordWorkOrderState);
        returnMap.put("dfs_metrics_work_order", this::returnMetricsWorkOrder);
        returnMap.put("dfs_metrics_work_order_daily", this::returnMetricsWorkOrderDaily);
        returnMap.put("dfs_metrics_work_order_hourly", this::returnMetricsWorkOrderHourly);
        returnMap.put("dfs_metrics_valuation_cal", this::returnMetricsValuationCal);
        returnMap.put("dfs_record_work_order_unqualified", this::returnRecordWorkOrderUnqualified);
        returnMap.put("dfs_refining_furnace_record", this::returnRefiningFurnaceRecord);
        returnMap.put("dfs_report_count", this::returnReportCount);
        returnMap.put("dfs_report_day_count", this::returnReportDayCount);
        returnMap.put("dfs_report_line", this::returnReportLine);
        returnMap.put("dfs_shift_count", this::returnShiftCount);
        returnMap.put("dfs_staff_piece_work_time", this::returnStaffPieceWorkTime);
        returnMap.put("dfs_take_out_application", this::returnTakeOutApplication);
        returnMap.put("dfs_tmp_material_readiness_inspection", this::returnTmpMaterialReadinessInspection);
        returnMap.put("dfs_work_order", this::returnWorkOrder);
        returnMap.put("dfs_work_order_barcode", this::returnWorkOrderBarcode);
        returnMap.put("dfs_work_order_device_relevance", this::returnWorkOrderDeviceRelevance);
        returnMap.put("dfs_work_order_file", this::returnWorkOrderFile);
        returnMap.put("dfs_work_order_flow", this::returnWorkOrderFlow);
        returnMap.put("dfs_work_order_input", this::returnWorkOrderInput);
        returnMap.put("dfs_work_order_line_relevance", this::returnWorkOrderLineRelevance);
        returnMap.put("dfs_work_order_plan", this::returnWorkOrderPlan);
        returnMap.put("dfs_work_order_procedure_relation", this::returnWorkOrderProcedureRelation);
        returnMap.put("dfs_work_order_product_line_relation", this::returnWorkOrderProductLineRelation);
        returnMap.put("dfs_work_order_team", this::returnWorkOrderTeam);
        returnMap.put("dfs_work_order_team_relevance", this::returnWorkOrderTeamRelevance);
        returnMap.put("dfs_work_order_material_check_material", this::returnWorkOrderMaterialCheckMaterial);
        returnMap.put("dfs_order_push_down_record", this::returnWorkOrderPushDownRecord);
        returnMap.put("dfs_work_order_material_list", this::returnWorkOrderMaterialList);
        returnMap.put("dfs_work_order_material_list_material", this::returnWorkOrderMaterialListMaterial);
        returnMap.put("dfs_task", this::returnWorkOrderTask);
        returnMap.put("dfs_task_log", this::returnWorkOrderTaskLog);
        returnMap.put("dfs_task_user_config", this::returnWorkOrderTaskUserConfig);
        returnMap.put("dfs_work_order_basic_unit_relation", this::returnWorkOrderBasicUnitRelation);
        returnMap.put("dfs_work_order_basic_unit_input_record", this::returnWorkOrderBasicUnitInputRecord);
    }

    private Void returnWorkOrderTaskLog(DeleteRecordEntity deleteRecordEntity) {
        TaskLogService pushDownRecordService = SpringUtil.getBean(TaskLogService.class);
        List<TaskLogEntity> recordEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), TaskLogEntity.class);
        pushDownRecordService.saveBatch(recordEntities);
        return null;
    }

    private Void returnWorkOrderBasicUnitInputRecord(DeleteRecordEntity deleteRecordEntity) {
        WorkOrderBasicUnitInputRecordService pushDownRecordService = SpringUtil.getBean(WorkOrderBasicUnitInputRecordService.class);
        List<WorkOrderBasicUnitInputRecordEntity> recordEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), WorkOrderBasicUnitInputRecordEntity.class);
        pushDownRecordService.saveBatch(recordEntities);
        return null;
    }

    private Void returnWorkOrderBasicUnitRelation(DeleteRecordEntity deleteRecordEntity) {
        WorkOrderBasicUnitRelationService pushDownRecordService = SpringUtil.getBean(WorkOrderBasicUnitRelationService.class);
        List<WorkOrderBasicUnitRelationEntity> recordEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), WorkOrderBasicUnitRelationEntity.class);
        pushDownRecordService.saveBatch(recordEntities);
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @Async
    public void returnOrder(DeleteRecordDetailDto detailDto) {
        String lockKey = RedisKeyPrefix.RETURN_ORDER_LOCK_KEY + detailDto.getOrderType() + detailDto.getOrderNumber() + detailDto.getCreateTime();
        //加锁
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(lockKey, new Date(), 1, TimeUnit.HOURS);
        if (lockStatus == null || !lockStatus) {
            throw new ResponseException(RespCodeEnum.ORDER_IS_RETURNING);
        }
        String redisKey = RedisKeyPrefix.RETURN_ORDER_KEY + detailDto.getOrderType() + detailDto.getOrderNumber() + detailDto.getCreateTime();
        // 重置进度
        redisTemplate.opsForValue().set(redisKey, Constant.ZERO_VALUE);
        //初始化进度
        ImportProgressDTO build = ImportProgressDTO.builder()
                .progress(Double.valueOf(Constant.ZERO_VALUE))
                .executionDescription("正在处理中，请耐心等候...")
                .executionStatus(false)
                .code(Result.SUCCESS_CODE)
                .build();
        //重置进度
        redisTemplate.opsForValue().set(redisKey, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);
        String curTableName = null;
        try {
            // 回退单据
            List<DeleteRecordEntity> deleteRecordEntities = this.lambdaQuery().eq(DeleteRecordEntity::getOrderNumber, detailDto.getOrderNumber())
                    .eq(DeleteRecordEntity::getOrderType, detailDto.getOrderType())
                    .eq(DeleteRecordEntity::getCreateTime, detailDto.getCreateTime())
                    .eq(DeleteRecordEntity::getTableSource, "dfs")
                    .list();
            for (int i = 0; i < deleteRecordEntities.size(); i++) {
                DeleteRecordEntity deleteRecordEntity = deleteRecordEntities.get(i);
                curTableName = deleteRecordEntity.getTableName();
                // 功能：数据回退
                // 1、单据号是否被占用  2、关联的其他数据是否被占用  3、绑定的上游数据是否还存在
                // 如果三者其中一个不满足，整个回退流程都不允许回退
                // tips: 具体需要删除后回退的单据，需在其对应的回退方法中发送kafka回退消息，通知第三方回退
                if(ModuleEnum.WORK_ORDER.getCode().equals(deleteRecordEntity.getOrderType())) {
                    returnMap.get(deleteRecordEntity.getTableName()).apply(deleteRecordEntity);
                }else {
                    // 如果不是工单，这里其实存的是sql
                    String sql = deleteRecordEntity.getJsonData();
                    jdbcTemplate.execute(sql);
                }
                Double process = MathUtil.divideDouble(i + 1, deleteRecordEntities.size(), 2);
                build = ImportProgressDTO.builder().progress(process).executionDescription(process.compareTo(1.0) == 0 ? "回退完成" : "正在处理中").executionStatus(process.compareTo(1.0) == 0).code(Result.SUCCESS_CODE).build();
                redisTemplate.opsForValue().set(redisKey, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);
            }
            // 将记录删除
            this.lambdaUpdate().eq(DeleteRecordEntity::getOrderNumber, detailDto.getOrderNumber())
                    .eq(DeleteRecordEntity::getOrderType, detailDto.getOrderType())
                    .eq(DeleteRecordEntity::getCreateTime, detailDto.getCreateTime()).remove();
        } catch (Exception e) {
            log.error("单据回退错误", e);
            Exception myE = e;
            if(e instanceof DuplicateKeyException) {
                myE = new DeleteReturnException("无法回退, 存在重复数据.", "表[" + curTableName + "]" + e.getCause().getMessage());
            }else if (e instanceof BadSqlGrammarException) {
                myE = new DeleteReturnException("无法回退, 表结构变更或异常.", "表[" + curTableName + "]" +e.getCause().getMessage());
            }
            CommonService commonService = SpringUtil.getBean(CommonService.class);
            build = commonService.getImportProgressDTO(redisKey, myE);
            redisTemplate.opsForValue().set(redisKey, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);
            // 手动触发事务回滚
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        } finally {
            // 释放锁
            redisTemplate.delete(lockKey);
        }
    }

    private Void returnOrderChangeLog(DeleteRecordEntity deleteRecordEntity) {
        OrderChangeLogService orderChangeLogService = SpringUtil.getBean(OrderChangeLogService.class);
        // 回退数据
        List<OrderChangeLogEntity> orderChangeLogEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), OrderChangeLogEntity.class);
        orderChangeLogService.saveBatch(orderChangeLogEntities);
        return null;
    }

    private Void returnWorkOrderTeamRelevance(DeleteRecordEntity deleteRecordEntity) {
        WorkOrderTeamRelevanceService workOrderTeamRelevanceService = SpringUtil.getBean(WorkOrderTeamRelevanceService.class);
        SysTeamService teamService = SpringUtil.getBean(SysTeamService.class);
        List<WorkOrderTeamRelevanceEntity> workOrderTeamRelevanceEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), WorkOrderTeamRelevanceEntity.class);
        for (WorkOrderTeamRelevanceEntity relevanceEntity : workOrderTeamRelevanceEntities) {
            Long teamCount = teamService.lambdaQuery().eq(SysTeamEntity::getId, relevanceEntity.getTeamId()).count();
            if (teamCount == 0) {
                throw new ResponseException(RespCodeEnum.RELATED_TEAM_IS_NOT_EXIST);
            }
        }
        workOrderTeamRelevanceService.saveBatch(workOrderTeamRelevanceEntities);
        return null;
    }

    private Void returnWorkOrderMaterialCheckMaterial(DeleteRecordEntity deleteRecordEntity) {
        WorkOrderMaterialCheckMaterialService materialCheckMaterialService = SpringUtil.getBean(WorkOrderMaterialCheckMaterialService.class);
        List<WorkOrderMaterialCheckMaterialEntity> workOrderTeamRelevanceEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), WorkOrderMaterialCheckMaterialEntity.class);
        materialCheckMaterialService.saveBatch(workOrderTeamRelevanceEntities);
        return null;
    }

    private Void returnWorkOrderPushDownRecord(DeleteRecordEntity deleteRecordEntity) {
        OrderPushDownRecordService pushDownRecordService = SpringUtil.getBean(OrderPushDownRecordService.class);
        List<OrderPushDownRecordEntity> recordEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), OrderPushDownRecordEntity.class);
        pushDownRecordService.saveBatch(recordEntities);
        return null;
    }

    private Void returnWorkOrderMaterialList(DeleteRecordEntity deleteRecordEntity) {
        WorkOrderMaterialListService materialCheckMaterialService = SpringUtil.getBean(WorkOrderMaterialListService.class);
        List<WorkOrderMaterialListEntity> workOrderMaterialListEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), WorkOrderMaterialListEntity.class);
        materialCheckMaterialService.saveBatch(workOrderMaterialListEntities);
        return null;
    }

    private Void returnWorkOrderMaterialListMaterial(DeleteRecordEntity deleteRecordEntity) {
        WorkOrderMaterialListMaterialService materialCheckMaterialService = SpringUtil.getBean(WorkOrderMaterialListMaterialService.class);
        List<WorkOrderMaterialListMaterialEntity> materialListMaterialEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), WorkOrderMaterialListMaterialEntity.class);
        materialCheckMaterialService.saveBatch(materialListMaterialEntities);
        return null;
    }

    private Void returnWorkOrderTask(DeleteRecordEntity deleteRecordEntity) {
        TaskService taskService = SpringUtil.getBean(TaskService.class);
        List<TaskEntity> taskEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), TaskEntity.class);
        taskService.saveBatch(taskEntities);
        return null;
    }

    private Void returnWorkOrderTaskUserConfig(DeleteRecordEntity deleteRecordEntity) {
        TaskUserConfigService taskUserConfigService = SpringUtil.getBean(TaskUserConfigService.class);
        List<TaskUserConfigEntity> userConfigEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), TaskUserConfigEntity.class);
        taskUserConfigService.saveBatch(userConfigEntities);
        return null;
    }

    private Void returnWorkOrderTeam(DeleteRecordEntity deleteRecordEntity) {
        List<WorkOrderTeamEntity> workOrderTeamEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), WorkOrderTeamEntity.class);
        WorkOrderTeamService workOrderTeamService = SpringUtil.getBean(WorkOrderTeamService.class);
        workOrderTeamService.saveBatch(workOrderTeamEntities);
        return null;
    }

    private Void returnWorkOrderProductLineRelation(DeleteRecordEntity deleteRecordEntity) {
        List<WorkOrderProductLineRelationEntity> workOrderProductLineRelationEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), WorkOrderProductLineRelationEntity.class);
        WorkOrderProductLineRelationMapper workOrderProductLineRelationMapper = SpringUtil.getBean(WorkOrderProductLineRelationMapper.class);
        for (WorkOrderProductLineRelationEntity workOrderProductLineRelationEntity : workOrderProductLineRelationEntities) {
            workOrderProductLineRelationMapper.insert(workOrderProductLineRelationEntity);
        }
        return null;
    }

    private Void returnWorkOrderProcedureRelation(DeleteRecordEntity deleteRecordEntity) {
        List<WorkOrderProcedureRelationEntity> procedureRelationEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), WorkOrderProcedureRelationEntity.class);
        // 判断工艺、工序、工艺工序是否存在
        WorkOrderProcedureRelationEntity workOrderProcedureRelationEntity = procedureRelationEntities.get(0);
        CraftService craftService = SpringUtil.getBean(CraftService.class);
        Long craftCount = craftService.lambdaQuery().eq(CraftEntity::getCraftId, workOrderProcedureRelationEntity.getCraftId()).count();
        if (craftCount == 0) {
            throw new ResponseException(RespCodeEnum.RELATED_CRAFT_IS_NOT_EXIST);
        }
        for (WorkOrderProcedureRelationEntity procedureRelationEntity : procedureRelationEntities) {
            ProcedureService procedureService = SpringUtil.getBean(ProcedureService.class);
            Long procedureCount = procedureService.lambdaQuery().eq(ProcedureEntity::getProcedureId, procedureRelationEntity.getProcedureId()).count();
            if (procedureCount == 0) {
                throw new ResponseException(RespCodeEnum.RELATED_PROCEDURE_IS_NOT_EXIST);
            }
            CraftProcedureService craftProcedureService = SpringUtil.getBean(CraftProcedureService.class);
            Long craftProcedureCount = craftProcedureService.lambdaQuery().eq(CraftProcedureEntity::getId, procedureRelationEntity.getCraftProcedureId()).count();
            if (craftProcedureCount == 0) {
                throw new ResponseException(RespCodeEnum.RELATED_CRAFT_PROCEDURE_IS_NOT_EXIST);
            }
        }
        WorkOrderProcedureRelationService workOrderProcedureRelationService = SpringUtil.getBean(WorkOrderProcedureRelationService.class);
        workOrderProcedureRelationService.saveBatch(procedureRelationEntities);
        return null;
    }

    private Void returnWorkOrderPlan(DeleteRecordEntity deleteRecordEntity) {
        List<WorkOrderPlanEntity> workOrderPlanEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), WorkOrderPlanEntity.class);
        WorkOrderPlanService workOrderPlanService = SpringUtil.getBean(WorkOrderPlanService.class);
        workOrderPlanService.saveBatch(workOrderPlanEntities);
        return null;
    }

    private Void returnWorkOrderLineRelevance(DeleteRecordEntity deleteRecordEntity) {
        List<WorkOrderLineRelevanceEntity> workOrderLineRelevanceEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), WorkOrderLineRelevanceEntity.class);
        ProductionLineService lineService = SpringUtil.getBean(ProductionLineService.class);
        for (WorkOrderLineRelevanceEntity workOrderLineRelevanceEntity : workOrderLineRelevanceEntities) {
            Long lineCount = lineService.lambdaQuery().eq(ProductionLineEntity::getProductionLineId, workOrderLineRelevanceEntity.getLineId()).count();
            if (lineCount == 0) {
                throw new ResponseException(RespCodeEnum.RELATED_LINE_IS_NOT_EXIST);
            }
        }
        WorkOrderLineRelevanceService workOrderLineRelevanceService = SpringUtil.getBean(WorkOrderLineRelevanceService.class);
        workOrderLineRelevanceService.saveBatch(workOrderLineRelevanceEntities);
        return null;
    }

    private Void returnWorkOrderInput(DeleteRecordEntity deleteRecordEntity) {
        List<WorkOrderInputEntity> workOrderInputEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), WorkOrderInputEntity.class);
        WorkOrderInputService workOrderInputService = SpringUtil.getBean(WorkOrderInputService.class);
        workOrderInputService.saveBatch(workOrderInputEntities);
        return null;
    }

    private Void returnWorkOrderFlow(DeleteRecordEntity deleteRecordEntity) {
        List<WorkOrderFlowEntity> workOrderFlowEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), WorkOrderFlowEntity.class);
        WorkOrderFlowService workOrderFlowService = SpringUtil.getBean(WorkOrderFlowService.class);
        workOrderFlowService.saveBatch(workOrderFlowEntities);
        return null;
    }

    private Void returnWorkOrderFile(DeleteRecordEntity deleteRecordEntity) {
        List<WorkOrderFileEntity> workOrderFileEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), WorkOrderFileEntity.class);
        WorkOrderFileService workOrderFileService = SpringUtil.getBean(WorkOrderFileService.class);
        workOrderFileService.saveBatch(workOrderFileEntities);
        return null;
    }

    private Void returnWorkOrderDeviceRelevance(DeleteRecordEntity deleteRecordEntity) {
        List<WorkOrderDeviceRelevanceEntity> workOrderDeviceRelevanceEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), WorkOrderDeviceRelevanceEntity.class);
        DeviceService deviceService = SpringUtil.getBean(DeviceService.class);
        for (WorkOrderDeviceRelevanceEntity workOrderDeviceRelevanceEntity : workOrderDeviceRelevanceEntities) {
            Long deviceCount = deviceService.lambdaQuery().eq(DeviceEntity::getDeviceId, workOrderDeviceRelevanceEntity.getDeviceId()).count();
            if (deviceCount == 0) {
                throw new ResponseException(RespCodeEnum.RELATED_DEVICE_IS_NOT_EXIST);
            }
        }
        WorkOrderDeviceRelevanceService workOrderDeviceRelevanceService = SpringUtil.getBean(WorkOrderDeviceRelevanceService.class);
        workOrderDeviceRelevanceService.saveBatch(workOrderDeviceRelevanceEntities);
        return null;
    }

    private Void returnWorkOrderBarcode(DeleteRecordEntity deleteRecordEntity) {
        List<WorkOrderBarcodeEntity> workOrderBarcodeEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), WorkOrderBarcodeEntity.class);
        WorkOrderBarcodeService workOrderBarcodeService = SpringUtil.getBean(WorkOrderBarcodeService.class);
        workOrderBarcodeService.saveBatch(workOrderBarcodeEntities);
        return null;
    }

    private Void returnWorkOrder(DeleteRecordEntity deleteRecordEntity) {
        WorkOrderService workOrderService = SpringUtil.getBean(WorkOrderService.class);
        Long workOrderCount = workOrderService.lambdaQuery().eq(WorkOrderEntity::getWorkOrderNumber, deleteRecordEntity.getOrderNumber()).count();
        if (workOrderCount > 0) {
            throw new ResponseException(RespCodeEnum.RETURN_ORDER_IS_OCCUPIED);
        }
        List<WorkOrderEntity> workOrderEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), WorkOrderEntity.class);
        WorkOrderEntity workOrderEntity = workOrderEntities.get(0);
        // 判断关联的上游数据是否被删除（如物料，工作中心，生产基本单元、生产订单、销售订单等等。。。）
        MaterialService materialService = SpringUtil.getBean(MaterialService.class);
        MaterialEntity materialEntity = materialService.lambdaQuery().eq(MaterialEntity::getCode, workOrderEntity.getMaterialCode()).one();
        if (Objects.isNull(materialEntity)) {
            throw new ResponseException(RespCodeEnum.RELATED_MATERIAL_IS_NOT_EXIST);
        }
        if (!materialEntity.getState().equals(MaterialStateEnum.RELEASE.getCode())) {
            throw new ResponseException(RespCodeEnum.RELATED_MATERIAL_IS_NOT_RELEASE);
        }
        WorkCenterService workCenterService = SpringUtil.getBean(WorkCenterService.class);
        WorkCenterEntity workCenterEntity = workCenterService.getById(workOrderEntity.getWorkCenterId());
        if (Objects.isNull(workCenterEntity)) {
            throw new ResponseException(RespCodeEnum.RELATED_WORK_ORDER_CENTER_IS_NOT_EXIST);
        }
        // 查询基本生产单元是否存在
        Integer productionBasicUnitId = workOrderEntity.getProductionBasicUnitId();
        if (Objects.nonNull(productionBasicUnitId)) {
            String type = workCenterEntity.getType();
            if (WorkCenterTypeEnum.LINE.getCode().equals(type)) {
                productionBasicUnitId = workOrderEntity.getLineId();
                ProductionLineService lineService = SpringUtil.getBean(ProductionLineService.class);
                Long lineCount = lineService.lambdaQuery().eq(ProductionLineEntity::getProductionLineId, productionBasicUnitId).count();
                if (lineCount == 0) {
                    throw new ResponseException(RespCodeEnum.RELATED_LINE_IS_NOT_EXIST);
                }
            } else if (WorkCenterTypeEnum.TEAM.getCode().equals(type)) {
                SysTeamService teamService = SpringUtil.getBean(SysTeamService.class);
                Long teamCount = teamService.lambdaQuery().eq(SysTeamEntity::getId, productionBasicUnitId).count();
                if (teamCount == 0) {
                    throw new ResponseException(RespCodeEnum.RELATED_TEAM_IS_NOT_EXIST);
                }
            } else if (WorkCenterTypeEnum.DEVICE.getCode().equals(type)) {
                DeviceService deviceService = SpringUtil.getBean(DeviceService.class);
                Long deviceCount = deviceService.lambdaQuery().eq(DeviceEntity::getDeviceId, productionBasicUnitId).count();
                if (deviceCount == 0) {
                    throw new ResponseException(RespCodeEnum.RELATED_DEVICE_IS_NOT_EXIST);
                }
            }
        }
        // 回退工单
        workOrderService.saveBatch(workOrderEntities);
        // 发送回退消息，通知第三方微服务进行数据回退
        DeleteRecordDetailDto detailDto = DeleteRecordDetailDto.builder()
                .orderNumber(deleteRecordEntity.getOrderNumber())
                .orderType(deleteRecordEntity.getOrderType())
                .createTime(deleteRecordEntity.getCreateTime())
                .build();
        messagePushToKafkaService.pushNewMessage(detailDto, Constants.KAFKA_VALUE_CHAIN_TOPIC, KafkaMessageTypeEnum.WORK_ORDER_RETURN_MESSAGE);
        return null;
    }

    private Void returnTmpMaterialReadinessInspection(DeleteRecordEntity deleteRecordEntity) {
        List<TmpMaterialReadinessInspectionEntity> tmpMaterialReadinessInspectionEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), TmpMaterialReadinessInspectionEntity.class);
        TmpMaterialReadinessInspectionService tmpMaterialReadinessInspectionService = SpringUtil.getBean(TmpMaterialReadinessInspectionService.class);
        tmpMaterialReadinessInspectionService.saveBatch(tmpMaterialReadinessInspectionEntities);
        return null;
    }

    private Void returnTakeOutApplication(DeleteRecordEntity deleteRecordEntity) {
        TakeOutApplicationService takeOutApplicationService = SpringUtil.getBean(TakeOutApplicationService.class);
        List<TakeOutApplicationEntity> takeOutApplicationEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), TakeOutApplicationEntity.class);
        List<String> applicationNums = takeOutApplicationEntities.stream().map(TakeOutApplicationEntity::getApplicationNum).collect(Collectors.toList());
        Long takeOutCount = takeOutApplicationService.lambdaQuery().in(TakeOutApplicationEntity::getApplicationNum, applicationNums).count();
        if (takeOutCount > 0) {
            throw new ResponseException(RespCodeEnum.RELATED_TAKE_OUT_APPLICATION_IS_OCCUPIED);
        }
        takeOutApplicationService.saveBatch(takeOutApplicationEntities);
        return null;
    }

    private Void returnStaffPieceWorkTime(DeleteRecordEntity deleteRecordEntity) {
        List<StaffPieceWorkTimeEntity> staffPieceWorkTimeEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), StaffPieceWorkTimeEntity.class);
        StaffPieceWorkTimeService staffPieceWorkTimeService = SpringUtil.getBean(StaffPieceWorkTimeService.class);
        staffPieceWorkTimeService.saveBatch(staffPieceWorkTimeEntities);
        return null;
    }

    private Void returnShiftCount(DeleteRecordEntity deleteRecordEntity) {
        List<ShiftCountEntity> shiftCountEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), ShiftCountEntity.class);
        ShiftCountService shiftCountService = SpringUtil.getBean(ShiftCountService.class);
        shiftCountService.saveBatch(shiftCountEntities);
        return null;
    }

    private Void returnReportLine(DeleteRecordEntity deleteRecordEntity) {
        List<ReportLineEntity> reportLineEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), ReportLineEntity.class);
        ReportLineService reportLineService = SpringUtil.getBean(ReportLineService.class);
        reportLineService.saveBatch(reportLineEntities);
        return null;
    }

    private Void returnReportDayCount(DeleteRecordEntity deleteRecordEntity) {
        List<ReportDayCountEntity> reportDayCountEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), ReportDayCountEntity.class);
        ReportDayCountService reportDayCountService = SpringUtil.getBean(ReportDayCountService.class);
        reportDayCountService.saveBatch(reportDayCountEntities);
        return null;
    }

    private Void returnReportCount(DeleteRecordEntity deleteRecordEntity) {
        List<ReportCountEntity> reportCountEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), ReportCountEntity.class);
        ReportCountService reportCountService = SpringUtil.getBean(ReportCountService.class);
        reportCountService.saveBatch(reportCountEntities);
        return null;
    }

    private Void returnRefiningFurnaceRecord(DeleteRecordEntity deleteRecordEntity) {
        RefiningFurnaceRecordService refiningFurnaceRecordService = SpringUtil.getBean(RefiningFurnaceRecordService.class);
        List<RefiningFurnaceRecordEntity> refiningFurnaceRecordEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), RefiningFurnaceRecordEntity.class);
        List<String> furnaceCodes = refiningFurnaceRecordEntities.stream().map(RefiningFurnaceRecordEntity::getFurnaceCode).collect(Collectors.toList());
        Long furnaceCodeCount = refiningFurnaceRecordService.lambdaQuery().in(RefiningFurnaceRecordEntity::getFurnaceCode, furnaceCodes).count();
        if (furnaceCodeCount > 0) {
            throw new ResponseException(RespCodeEnum.RELATED_FURNACE_CODE_IS_OCCUPIED);
        }
        refiningFurnaceRecordService.saveBatch(refiningFurnaceRecordEntities);
        return null;
    }

    private Void returnRecordWorkOrderUnqualified(DeleteRecordEntity deleteRecordEntity) {
        RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService = SpringUtil.getBean(RecordWorkOrderUnqualifiedService.class);
        FacilitiesService facilitiesService = SpringUtil.getBean(FacilitiesService.class);
        List<RecordWorkOrderUnqualifiedEntity> orderUnqualifiedEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), RecordWorkOrderUnqualifiedEntity.class);
        // 判断工位是否存在
        for (RecordWorkOrderUnqualifiedEntity orderUnqualifiedEntity : orderUnqualifiedEntities) {
            Long facCount = facilitiesService.lambdaQuery().eq(FacilitiesEntity::getFid, orderUnqualifiedEntity.getFid()).count();
            if (facCount == 0) {
                throw new ResponseException(RespCodeEnum.RELATED_FAC_IS_NOT_EXIST);
            }
        }
        recordWorkOrderUnqualifiedService.saveBatch(orderUnqualifiedEntities);
        return null;
    }

    private Void returnMetricsWorkOrder(DeleteRecordEntity deleteRecordEntity) {
        List<MetricsWorkOrderEntity> metricsWorkOrderEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), MetricsWorkOrderEntity.class);
        MetricsWorkOrderService metricsWorkOrderService = SpringUtil.getBean(MetricsWorkOrderService.class);
        metricsWorkOrderService.batchSaveTransactional(metricsWorkOrderEntities);
        return null;
    }

    private Void returnMetricsValuationCal(DeleteRecordEntity deleteRecordEntity) {
        List<MetricsValuationCalEntity> metricsValuationCalEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), MetricsValuationCalEntity.class);
        MetricsValuationCalService metricsValuationCalService = SpringUtil.getBean(MetricsValuationCalService.class);
        metricsValuationCalService.batchSaveTransactional(metricsValuationCalEntities);
        return null;
    }

    private Void returnMetricsWorkOrderHourly(DeleteRecordEntity deleteRecordEntity) {
        List<MetricsWorkOrderHourlyEntity> metricsWorkOrderHourlyEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), MetricsWorkOrderHourlyEntity.class);
        MetricsWorkOrderHourlyService metricsWorkOrderHourlyService = SpringUtil.getBean(MetricsWorkOrderHourlyService.class);
        metricsWorkOrderHourlyService.batchSaveTransactional(metricsWorkOrderHourlyEntities);
        return null;
    }

    private Void returnMetricsWorkOrderDaily(DeleteRecordEntity deleteRecordEntity) {
        List<MetricsWorkOrderDailyEntity> metricsWorkOrderDailyEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), MetricsWorkOrderDailyEntity.class);
        MetricsWorkOrderDailyService metricsWorkOrderDailyService = SpringUtil.getBean(MetricsWorkOrderDailyService.class);
        metricsWorkOrderDailyService.batchSaveTransactional(metricsWorkOrderDailyEntities);
        return null;
    }

    private Void returnRecordWorkOrderState(DeleteRecordEntity deleteRecordEntity) {
        List<RecordWorkOrderStateEntity> recordWorkOrderStateEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), RecordWorkOrderStateEntity.class);
        RecordWorkOrderStateService recordWorkOrderStateService = SpringUtil.getBean(RecordWorkOrderStateService.class);
        recordWorkOrderStateService.saveBatch(recordWorkOrderStateEntities);
        return null;
    }

    private Void returnRecordWorkOrderProgress(DeleteRecordEntity deleteRecordEntity) {
        List<RecordWorkOrderProgressEntity> recordWorkOrderProgressEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), RecordWorkOrderProgressEntity.class);
        RecordWorkOrderProgressService recordWorkOrderProgressService = SpringUtil.getBean(RecordWorkOrderProgressService.class);
        recordWorkOrderProgressService.saveBatch(recordWorkOrderProgressEntities);
        return null;
    }

    private Void returnRecordWorkOrderMaterialPlan(DeleteRecordEntity deleteRecordEntity) {
        List<RecordWorkOrderMaterialPlanEntity> recordWorkOrderMaterialPlanEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), RecordWorkOrderMaterialPlanEntity.class);
        RecordWorkOrderMaterialPlanService recordWorkOrderMaterialPlanService = SpringUtil.getBean(RecordWorkOrderMaterialPlanService.class);
        recordWorkOrderMaterialPlanService.saveBatch(recordWorkOrderMaterialPlanEntities);
        return null;
    }

    private Void returnRecordWorkOrderLineDayCount(DeleteRecordEntity deleteRecordEntity) {
        List<RecordWorkOrderLineDayCountEntity> recordWorkOrderLineDayCountEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), RecordWorkOrderLineDayCountEntity.class);
        RecordWorkOrderLineDayCountService recordWorkOrderLineDayCountService = SpringUtil.getBean(RecordWorkOrderLineDayCountService.class);
        recordWorkOrderLineDayCountService.saveBatch(recordWorkOrderLineDayCountEntities);
        return null;
    }

    private Void returnRecordWorkOrderDayCount(DeleteRecordEntity deleteRecordEntity) {
        List<RecordWorkOrderDayCountEntity> recordWorkOrderDayCountEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), RecordWorkOrderDayCountEntity.class);
        RecordWorkOrderDayCountService recordWorkOrderDayCountService = SpringUtil.getBean(RecordWorkOrderDayCountService.class);
        recordWorkOrderDayCountService.saveBatch(recordWorkOrderDayCountEntities);
        // 发送事件
//        applicationContext.publishEvent(new WorkOrderDayCountRelateUpdateEvent(
//                this,
//                BeanUtil.copyToList(recordWorkOrderDayCountEntities, RecordWorkOrderDayCountEntity.class)
//        ));
        return null;
    }

    private Void returnRecordWorkOrderCount(DeleteRecordEntity deleteRecordEntity) {
        RecordWorkOrderCountService recordWorkOrderCountService = SpringUtil.getBean(RecordWorkOrderCountService.class);
        FacilitiesService facilitiesService = SpringUtil.getBean(FacilitiesService.class);
        List<RecordWorkOrderCountEntity> recordWorkOrderCountEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), RecordWorkOrderCountEntity.class);
        // 判断工位是否存在
        for (RecordWorkOrderCountEntity workOrderCountEntity : recordWorkOrderCountEntities) {
            Long facCount = facilitiesService.lambdaQuery().eq(FacilitiesEntity::getFid, workOrderCountEntity.getFid()).count();
            if (facCount == 0) {
                throw new ResponseException(RespCodeEnum.RELATED_FAC_IS_NOT_EXIST);
            }
        }
        recordWorkOrderCountService.saveBatch(recordWorkOrderCountEntities);
        return null;
    }

    private Void returnRecordLineInputOutputOrderHour(DeleteRecordEntity deleteRecordEntity) {
        List<RecordLineInputOutputOrderHourEntity> recordLineInputOutputOrderHourEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), RecordLineInputOutputOrderHourEntity.class);
        RecordLineInputOutputOrderHourService recordLineInputOutputOrderHourService = SpringUtil.getBean(RecordLineInputOutputOrderHourService.class);
        recordLineInputOutputOrderHourService.saveBatch(recordLineInputOutputOrderHourEntities);
        return null;
    }

    private Void returnRecordLineInputOutputOrder(DeleteRecordEntity deleteRecordEntity) {
        List<RecordLineInputOutputOrderEntity> recordLineInputOutputOrderEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), RecordLineInputOutputOrderEntity.class);
        RecordLineInputOutputOrderService recordLineInputOutputOrderService = SpringUtil.getBean(RecordLineInputOutputOrderService.class);
        recordLineInputOutputOrderService.saveBatch(recordLineInputOutputOrderEntities);
        return null;
    }

    private Void returnQuality(DeleteRecordEntity deleteRecordEntity) {
        QualityService qualityService = SpringUtil.getBean(QualityService.class);
        FacilitiesService facilitiesService = SpringUtil.getBean(FacilitiesService.class);
        List<QualityEntity> qualityEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), QualityEntity.class);
        // 判断工位是否存在
        for (QualityEntity qualityEntity : qualityEntities) {
            Long facCount = facilitiesService.lambdaQuery().eq(FacilitiesEntity::getFid, qualityEntity.getFid()).count();
            if (facCount == 0) {
                throw new ResponseException(RespCodeEnum.RELATED_FAC_IS_NOT_EXIST);
            }
        }
        qualityService.saveBatch(qualityEntities);
        return null;
    }

    private Void returnPackageRecord(DeleteRecordEntity deleteRecordEntity) {
        List<PackageRecordEntity> packageRecordEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), PackageRecordEntity.class);
        PackageRecordService packageRecordService = SpringUtil.getBean(PackageRecordService.class);
        packageRecordService.saveBatch(packageRecordEntities);
        return null;
    }

    private Void returnPackageBox(DeleteRecordEntity deleteRecordEntity) {
        PackageBoxService packageBoxService = SpringUtil.getBean(PackageBoxService.class);
        List<PackageBoxEntity> packageBoxEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), PackageBoxEntity.class);
        List<String> boxNumbers = packageBoxEntities.stream().map(PackageBoxEntity::getBoxNumber).collect(Collectors.toList());
        Long boxNumberCount = packageBoxService.lambdaQuery().in(PackageBoxEntity::getBoxNumber, boxNumbers).count();
        if (boxNumberCount > 0) {
            throw new ResponseException(RespCodeEnum.RELATED_BOX_NUMBER_IS_OCCUPIED);
        }
        packageBoxService.saveBatch(packageBoxEntities);
        return null;
    }

    private Void returnOrderWorkOrder(DeleteRecordEntity deleteRecordEntity) {
        OrderWorkOrderService orderWorkOrderService = SpringUtil.getBean(OrderWorkOrderService.class);
        List<OrderWorkOrderEntity> orderWorkOrderEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), OrderWorkOrderEntity.class);
        for (OrderWorkOrderEntity orderWorkOrderEntity : orderWorkOrderEntities) {
            // 生产订单
            if (orderWorkOrderEntity.getOrderType().equals(OrderNumTypeEnum.PRODUCT_ORDER.getTypeCode())) {
                ProductOrderEntity productOrderEntity = extProductOrderInterface.selectProductOrderById(orderWorkOrderEntity.getOrderId());
                if (Objects.isNull(productOrderEntity)) {
                    throw new ResponseException(RespCodeEnum.RELATED_PRODUCT_ORDER_IS_NOT_EXIST);
                }
            }
            // 销售订单
            if (orderWorkOrderEntity.getOrderType().equals(OrderNumTypeEnum.SALE_ORDER.getTypeCode())) {
                SaleOrderEntity saleOrderEntity = extSaleOrderInterface.selectSaleOrderById(orderWorkOrderEntity.getOrderId());
                if (Objects.isNull(saleOrderEntity)) {
                    throw new ResponseException(RespCodeEnum.RELATED_SALE_ORDER_IS_NOT_EXIST);
                }
            }
        }
        orderWorkOrderService.saveBatch(orderWorkOrderEntities);
        return null;
    }

    private Void returnMaintainRecord(DeleteRecordEntity deleteRecordEntity) {
        MaintainRecordService maintainRecordService = SpringUtil.getBean(MaintainRecordService.class);
        List<MaintainRecordEntity> maintainRecordEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), MaintainRecordEntity.class);
        List<String> serialNumbers = maintainRecordEntities.stream().map(MaintainRecordEntity::getSerialNumber).collect(Collectors.toList());
        Long serialCount = maintainRecordService.lambdaQuery().in(MaintainRecordEntity::getSerialNumber, serialNumbers).count();
        if (serialCount > 0) {
            throw new ResponseException(RespCodeEnum.RELATED_SERIAL_NUMBER_IS_OCCUPIED);
        }
        maintainRecordService.saveBatch(maintainRecordEntities);
        return null;
    }

    private Void returnInputRecord(DeleteRecordEntity deleteRecordEntity) {
        List<InputRecordEntity> inputRecordEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), InputRecordEntity.class);
        InputRecordService inputRecordService = SpringUtil.getBean(InputRecordService.class);
        inputRecordService.saveBatch(inputRecordEntities);
        return null;
    }

    private Void returnFurnace(DeleteRecordEntity deleteRecordEntity) {
        FurnaceService furnaceService = SpringUtil.getBean(FurnaceService.class);
        List<FurnaceEntity> furnaceEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), FurnaceEntity.class);
        List<String> furnaceCodes = furnaceEntities.stream().map(FurnaceEntity::getFurnaceCode).collect(Collectors.toList());
        Long furnaceCodeCount = furnaceService.lambdaQuery().in(FurnaceEntity::getFurnaceCode, furnaceCodes).count();
        if (furnaceCodeCount > 0) {
            throw new ResponseException(RespCodeEnum.RELATED_FURNACE_CODE_IS_OCCUPIED);
        }
        furnaceService.saveBatch(furnaceEntities);
        return null;
    }

    private Void returnFeedRecord(DeleteRecordEntity deleteRecordEntity) {
        FeedRecordService feedRecordService = SpringUtil.getBean(FeedRecordService.class);
        FacilitiesService facilitiesService = SpringUtil.getBean(FacilitiesService.class);
        List<FeedRecordEntity> feedRecordEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), FeedRecordEntity.class);
        // 判断工位是否存在
        for (FeedRecordEntity feedRecordEntity : feedRecordEntities) {
            Long facCount = facilitiesService.lambdaQuery().eq(FacilitiesEntity::getFid, feedRecordEntity.getFacId()).count();
            if (facCount == 0) {
                throw new ResponseException(RespCodeEnum.RELATED_FAC_IS_NOT_EXIST);
            }
        }
        feedRecordService.saveBatch(feedRecordEntities);
        return null;
    }

    private Void returnFacWorkOrder(DeleteRecordEntity deleteRecordEntity) {
        FacWorkOrderService facWorkOrderService = SpringUtil.getBean(FacWorkOrderService.class);
        FacilitiesService facilitiesService = SpringUtil.getBean(FacilitiesService.class);
        List<FacWorkOrderEntity> facWorkOrderEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), FacWorkOrderEntity.class);
        // 判断工位是否存在
        for (FacWorkOrderEntity facWorkOrderEntity : facWorkOrderEntities) {
            Long facCount = facilitiesService.lambdaQuery().eq(FacilitiesEntity::getFid, facWorkOrderEntity.getFid()).count();
            if (facCount == 0) {
                throw new ResponseException(RespCodeEnum.RELATED_FAC_IS_NOT_EXIST);
            }
        }
        facWorkOrderService.saveBatch(facWorkOrderEntities);
        return null;
    }

    private Void returnFacUserReport(DeleteRecordEntity deleteRecordEntity) {
        FacUserReportService facUserReportService = SpringUtil.getBean(FacUserReportService.class);
        List<FacUserReportEntity> facUserReportEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), FacUserReportEntity.class);
        FacilitiesService facilitiesService = SpringUtil.getBean(FacilitiesService.class);
        // 判断工位是否存在
        for (FacUserReportEntity facUserReportEntity : facUserReportEntities) {
            Long facCount = facilitiesService.lambdaQuery().eq(FacilitiesEntity::getFid, facUserReportEntity.getFid()).count();
            if (facCount == 0) {
                throw new ResponseException(RespCodeEnum.RELATED_FAC_IS_NOT_EXIST);
            }
        }
        facUserReportService.saveBatch(facUserReportEntities);
        return null;
    }

    private Void returnFacInputRecord(DeleteRecordEntity deleteRecordEntity) {
        FacInputRecordService facInputRecordService = SpringUtil.getBean(FacInputRecordService.class);
        List<FacInputRecordEntity> facInputRecordEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), FacInputRecordEntity.class);
        FacilitiesService facilitiesService = SpringUtil.getBean(FacilitiesService.class);
        // 判断工位是否存在
        for (FacInputRecordEntity facInputRecordEntity : facInputRecordEntities) {
            Long facCount = facilitiesService.lambdaQuery().eq(FacilitiesEntity::getFid, facInputRecordEntity.getFid()).count();
            if (facCount == 0) {
                throw new ResponseException(RespCodeEnum.RELATED_FAC_IS_NOT_EXIST);
            }
        }
        facInputRecordService.saveBatch(facInputRecordEntities);
        return null;
    }

    private Void returnEventRecord(DeleteRecordEntity deleteRecordEntity) {
        List<EventRecordEntity> eventRecordEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), EventRecordEntity.class);
        EventRecordService eventRecordService = SpringUtil.getBean(EventRecordService.class);
        eventRecordService.saveBatch(eventRecordEntities);
        return null;
    }

    private Void returnDefectRecord(DeleteRecordEntity deleteRecordEntity) {
        List<DefectRecordEntity> defectRecordEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), DefectRecordEntity.class);
        DefectRecordService defectRecordService = SpringUtil.getBean(DefectRecordService.class);
        defectRecordService.saveBatch(defectRecordEntities);
        return null;
    }

    private Void returnAttendance(DeleteRecordEntity deleteRecordEntity) {
        List<AttendanceEntity> attendanceEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), AttendanceEntity.class);
        AttendanceService attendanceService = SpringUtil.getBean(AttendanceService.class);
        attendanceService.saveBatch(attendanceEntities);
        return null;
    }

    private Void returnAlarm(DeleteRecordEntity deleteRecordEntity) {
        List<AlarmEntity> alarmEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), AlarmEntity.class);
        AlarmService alarmService = SpringUtil.getBean(AlarmService.class);
        alarmService.saveBatch(alarmEntities);
        return null;
    }

    private Void returnRecordManualCollection(DeleteRecordEntity deleteRecordEntity) {
        List<RecordManualCollectionEntity> recordManualCollectionEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), RecordManualCollectionEntity.class);
        RecordManualCollectionService recordManualCollectionService = SpringUtil.getBean(RecordManualCollectionService.class);
        recordManualCollectionService.saveBatch(recordManualCollectionEntities);
        return null;
    }

    private Void returnReportDeviceOrderFinish(DeleteRecordEntity deleteRecordEntity) {
        List<ReportDeviceOrderFinishEntity> reportDeviceOrderFinishEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), ReportDeviceOrderFinishEntity.class);
        ReportDeviceOrderFinishService reportDeviceOrderFinishService = SpringUtil.getBean(ReportDeviceOrderFinishService.class);
        reportDeviceOrderFinishService.saveBatch(reportDeviceOrderFinishEntities);
        return null;
    }

    private Void returnRecordDeviceDayRun(DeleteRecordEntity deleteRecordEntity) {
        List<RecordDeviceDayRunEntity> recordDeviceDayRunEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), RecordDeviceDayRunEntity.class);
        RecordDeviceDayRunService recordDeviceDayRunService = SpringUtil.getBean(RecordDeviceDayRunService.class);
        recordDeviceDayRunService.saveBatch(recordDeviceDayRunEntities);
        return null;
    }

    private Void returnRecordDeviceOrderUnion(DeleteRecordEntity deleteRecordEntity) {
        List<RecordDeviceOrderUnionEntity> recordDeviceOrderUnionEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), RecordDeviceOrderUnionEntity.class);
        RecordDeviceOrderUnionService recordDeviceOrderUnionService = SpringUtil.getBean(RecordDeviceOrderUnionService.class);
        recordDeviceOrderUnionService.saveBatch(recordDeviceOrderUnionEntities);
        return null;
    }

    private Void returnRecordDeviceDayUnion(DeleteRecordEntity deleteRecordEntity) {
        List<RecordDeviceDayUnionEntity> recordDeviceDayUnionEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), RecordDeviceDayUnionEntity.class);
        RecordDeviceDayUnionService recordDeviceDayUnionService = SpringUtil.getBean(RecordDeviceDayUnionService.class);
        recordDeviceDayUnionService.saveBatch(recordDeviceDayUnionEntities);
        return null;
    }

    private Void returnProductFlowCodeRecord(DeleteRecordEntity deleteRecordEntity) {
        List<ProductFlowCodeRecordEntity> productFlowCodeRecordEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), ProductFlowCodeRecordEntity.class);
        ProductFlowCodeRecordService productFlowCodeRecordService = SpringUtil.getBean(ProductFlowCodeRecordService.class);
        productFlowCodeRecordService.saveBatch(productFlowCodeRecordEntities);
        return null;
    }

    private Void returnProductFlowCode(DeleteRecordEntity deleteRecordEntity) {
        ProductFlowCodeService productFlowCodeService = SpringUtil.getBean(ProductFlowCodeService.class);
        List<ProductFlowCodeEntity> productFlowCodeEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), ProductFlowCodeEntity.class);
        List<String> productFlowCodes = productFlowCodeEntities.stream().map(ProductFlowCodeEntity::getProductFlowCode).collect(Collectors.toList());
        Long count = productFlowCodeService.lambdaQuery().in(ProductFlowCodeEntity::getProductFlowCode, productFlowCodes).count();
        if (count > 0) {
            throw new ResponseException(RespCodeEnum.RELATED_PRODUCT_FLOW_NUMBER_IS_OCCUPIED);
        }
        productFlowCodeService.saveBatch(productFlowCodeEntities);
        return null;
    }

    private Void returnCodeReport(DeleteRecordEntity deleteRecordEntity) {
        List<CodeReportEntity> codeReportEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), CodeReportEntity.class);
        CodeReportService codeReportService = SpringUtil.getBean(CodeReportService.class);
        codeReportService.saveBatch(codeReportEntities);
        return null;
    }

    private Void returnOrderExecuteSeq(DeleteRecordEntity deleteRecordEntity) {
        List<OrderExecuteSeqEntity> orderExecuteSeqEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), OrderExecuteSeqEntity.class);
        OrderExecuteSeqService orderExecuteSeqService = SpringUtil.getBean(OrderExecuteSeqService.class);
        orderExecuteSeqService.saveBatch(orderExecuteSeqEntities);
        return null;
    }

    private Void returnDeviceCalendar(DeleteRecordEntity deleteRecordEntity) {
        List<DeviceCalendarEntity> deviceCalendarEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), DeviceCalendarEntity.class);
        DeviceCalendarService deviceCalendarService = SpringUtil.getBean(DeviceCalendarService.class);
        deviceCalendarService.saveBatch(deviceCalendarEntities);
        return null;
    }

    private Void returnBarCode(DeleteRecordEntity deleteRecordEntity) {
        BarCodeService barCodeService = SpringUtil.getBean(BarCodeService.class);
        List<BarCodeEntity> barCodeEntities = JSON.parseArray(deleteRecordEntity.getJsonData(), BarCodeEntity.class);
        List<String> barCodes = barCodeEntities.stream().map(BarCodeEntity::getBarCode).collect(Collectors.toList());
        Long count = barCodeService.lambdaQuery().in(BarCodeEntity::getBarCode, barCodes).count();
        if (count > 0) {
            throw new ResponseException(RespCodeEnum.RELATED_BAR_CODE_IS_OCCUPIED);
        }
        barCodeService.saveBatch(barCodeEntities);
        return null;
    }
}
