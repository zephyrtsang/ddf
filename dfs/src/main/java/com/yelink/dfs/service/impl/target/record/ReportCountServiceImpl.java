package com.yelink.dfs.service.impl.target.record;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.ReportType;
import com.yelink.dfs.constant.defect.WorkOrderUnqualifiedSourceEnum;
import com.yelink.dfs.constant.product.CraftProcedureInspectMethodEnum;
import com.yelink.dfs.constant.product.InspectTriggerConditionEnum;
import com.yelink.dfs.constant.product.MaterialInspectMethodEnum;
import com.yelink.dfs.constant.product.ProcedureSubcontractTypeEnum;
import com.yelink.dfs.constant.reportline.OrderReportTypeEnum;
import com.yelink.dfs.constant.reportline.ReportLineTypeEnum;
import com.yelink.dfs.entity.barcode.BarCodeEntity;
import com.yelink.dfs.entity.common.config.dto.ShowConfigDTO;
import com.yelink.dfs.entity.common.config.dto.VerReportNumConfigDTO;
import com.yelink.dfs.entity.common.config.dto.WorkOrderBatchConfigDTO;
import com.yelink.dfs.entity.common.config.dto.WorkOrderFinishCountIncludeDefectConfDTO;
import com.yelink.dfs.entity.datax.DataxProductOrderEntity;
import com.yelink.dfs.entity.datax.DataxSaleOrderEntity;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.model.WorkCenterDeviceRelevanceEntity;
import com.yelink.dfs.entity.model.WorkCenterLineRelevanceEntity;
import com.yelink.dfs.entity.model.WorkCenterTeamRelevanceEntity;
import com.yelink.dfs.entity.model.dto.AllCountDTO;
import com.yelink.dfs.entity.model.dto.AutoCountDTO;
import com.yelink.dfs.entity.model.dto.GridCountDTO;
import com.yelink.dfs.entity.order.RecordWorkOrderDayCountEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderLineDayCountEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitDayCountEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitRelationEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderInputEntity;
import com.yelink.dfs.entity.order.WorkOrderProcedureRelationEntity;
import com.yelink.dfs.entity.order.dto.WorkOrderSmartUpdateDTO;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.dto.CheckInspectSchemeDTO;
import com.yelink.dfs.entity.shift.ShiftEntity;
import com.yelink.dfs.entity.supplier.SupplierEntity;
import com.yelink.dfs.entity.target.UnqualifiedImgEntity;
import com.yelink.dfs.entity.target.record.ReportCountEntity;
import com.yelink.dfs.entity.target.record.ReportDayCountEntity;
import com.yelink.dfs.entity.target.record.ReportLineAuditLogEntity;
import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfs.entity.target.record.ReportLineProcedureEntity;
import com.yelink.dfs.entity.target.record.ReportLineProcessAssemblyEntity;
import com.yelink.dfs.entity.target.record.dto.CheckReportBackDTO;
import com.yelink.dfs.entity.target.record.dto.LineOccupyDTO;
import com.yelink.dfs.entity.target.record.dto.LineOeeDTO;
import com.yelink.dfs.entity.target.record.dto.ReportLineAuditDTO;
import com.yelink.dfs.entity.task.dto.WorkOrderTaskDTO;
import com.yelink.dfs.entity.user.MyAuthenticationUserDetail;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.event.LimitWorkOrderDayCountDeleteEvent;
import com.yelink.dfs.mapper.shift.ShiftMapper;
import com.yelink.dfs.mapper.target.UnqualifiedImgMapper;
import com.yelink.dfs.mapper.target.record.ReportCountMapper;
import com.yelink.dfs.mapper.target.record.ReportLineMapper;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.pushdown.writeback.WriteBackProductOrder2WorkOrder;
import com.yelink.dfs.service.barcode.BarCodeService;
import com.yelink.dfs.service.code.ProductFlowCodeRecordService;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.UploadService;
import com.yelink.dfs.service.common.config.BusinessConfigService;
import com.yelink.dfs.service.common.config.BusinessConfigValueService;
import com.yelink.dfs.service.common.config.OrderPushDownRecordService;
import com.yelink.dfs.service.datax.DataxProductOrderService;
import com.yelink.dfs.service.datax.DataxSaleOrderService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.model.WorkCenterDeviceRelevanceService;
import com.yelink.dfs.service.model.WorkCenterLineRelevanceService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.model.WorkCenterTeamRelevanceService;
import com.yelink.dfs.service.node.NodeAutoReportService;
import com.yelink.dfs.service.notice.InfoNoticeConfigService;
import com.yelink.dfs.service.order.OrderWorkOrderService;
import com.yelink.dfs.service.order.RecordWorkOrderDayCountService;
import com.yelink.dfs.service.order.RecordWorkOrderLineDayCountService;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfs.service.order.StaffPieceWorkTimeService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitCountService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitDayCountService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfs.service.order.WorkOrderExtendService;
import com.yelink.dfs.service.order.WorkOrderInputService;
import com.yelink.dfs.service.order.WorkOrderProcedureRelationService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.product.MaterialInspectMethodService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.product.SkuService;
import com.yelink.dfs.service.screen.RecordOutputService;
import com.yelink.dfs.service.supplier.SupplierService;
import com.yelink.dfs.service.target.record.ReportCountService;
import com.yelink.dfs.service.target.record.ReportDayCountService;
import com.yelink.dfs.service.target.record.ReportLineAuditLogService;
import com.yelink.dfs.service.target.record.ReportLineProcedureService;
import com.yelink.dfs.service.target.record.ReportLineProcessAssemblyService;
import com.yelink.dfs.service.target.record.ReportLineService;
import com.yelink.dfs.service.user.SysTeamService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.api.ams.SubcontractOrderInterface;
import com.yelink.dfscommon.api.qms.InspectionSheetInterface;
import com.yelink.dfscommon.common.unit.UnitUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.OperationType;
import com.yelink.dfscommon.constant.OrderNumTypeEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.StoreStateEnum;
import com.yelink.dfscommon.constant.ams.AmsEventTypeEnum;
import com.yelink.dfscommon.constant.dfs.TaskRelationTypeEnum;
import com.yelink.dfscommon.constant.dfs.barcode.BarCodeTypeEnum;
import com.yelink.dfscommon.constant.dfs.config.ConfigConstant;
import com.yelink.dfscommon.constant.dfs.config.ConfigValueConstant;
import com.yelink.dfscommon.constant.dfs.notice.NoticeTypeEnum;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.dto.ams.subcontract.SubcontractOrderSelectDTO;
import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import com.yelink.dfscommon.dto.dfs.NoticeConfigBuilder;
import com.yelink.dfscommon.dto.dfs.ReportDTO;
import com.yelink.dfscommon.dto.dfs.WorkOrderProductBasicUnitChangeDTO;
import com.yelink.dfscommon.dto.pushdown.item.PushDownRecordSelectDTO;
import com.yelink.dfscommon.entity.RecordOutputEntity;
import com.yelink.dfscommon.entity.ams.ProductOrderEntity;
import com.yelink.dfscommon.entity.ams.SaleOrderEntity;
import com.yelink.dfscommon.entity.ams.SubcontractOrderEntity;
import com.yelink.dfscommon.entity.dfs.CheckReportDTO;
import com.yelink.dfscommon.entity.dfs.OrderPushDownRecordEntity;
import com.yelink.dfscommon.entity.dfs.SysTeamEntity;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.MathUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import com.yelink.oplog.manual.OpLogManualRecorder;
import com.yelink.oplog.manual.OpLogRecordRequest;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-26 18:33
 */
@Slf4j
@Service
public class ReportCountServiceImpl extends ServiceImpl<ReportCountMapper, ReportCountEntity> implements ReportCountService {
    @Resource
    private ApplicationContext applicationContext;
    @Resource
    @Lazy
    private CommonService commonService;
    @Resource
    private DictService dictService;
    @Resource
    private SysUserService sysUserService;
    @Resource
    private RecordWorkOrderDayCountService recordWorkOrderDayCountService;
    @Resource
    private DeviceService deviceService;
    @Resource
    @Lazy
    private WorkOrderService workOrderService;
    @Resource
    private ShiftMapper shiftMapper;
    @Resource
    private OrderWorkOrderService orderWorkOrderService;
    @Resource
    private GridService gridService;
    @Resource
    @Lazy
    private ReportLineMapper reportLineMapper;
    @Resource
    private InspectionSheetInterface inspectionSheetInterface;
    @Resource
    protected WorkOrderProcedureRelationService workOrderProcedureRelationService;
    @Resource
    private RecordOutputService recordOutputService;
    @Resource
    private UnqualifiedImgMapper unqualifiedImgMapper;
    @Resource
    private UploadService uploadService;
    @Resource
    private NodeAutoReportService nodeAutoReportService;
    @Resource
    private ReportDayCountService reportDayCountService;
    @Resource
    private MessagePushToKafkaService messagePushToKafkaService;
    @Resource
    private StaffPieceWorkTimeService staffPieceWorkTimeService;
    @Resource
    private OpLogManualRecorder opLogManualRecorder;
    @Resource
    private InfoNoticeConfigService infoNoticeConfigService;
    @Resource
    private BusinessConfigService businessConfigService;
    @Resource
    private WorkOrderInputService workOrderInputService;
    @Resource
    private ProductFlowCodeRecordService productFlowCodeRecordService;
    @Resource
    private WorkCenterService workCenterService;
    @Resource
    private SysTeamService teamService;
    @Resource
    private BarCodeService barCodeService;
    @Resource
    private MaterialService materialService;
    @Resource
    private RecordWorkOrderLineDayCountService recordWorkOrderLineDayCountService;
    @Resource
    private UserAuthenService userAuthenService;
    @Resource
    private MaterialInspectMethodService materialInspectMethodService;
    @Resource
    private RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService;
    @Resource
    private ReportLineProcessAssemblyService reportLineProcessAssemblyService;
    @Resource
    private SupplierService supplierService;
    @Resource
    private WriteBackProductOrder2WorkOrder writeBackProductOrder2WorkOrder;
    @Resource
    private BusinessConfigValueService businessConfigValueService;
    @Resource
    private CraftProcedureService craftProcedureService;
    @Resource
    private ReportLineProcedureService reportLineProcedureService;
    @Resource
    private WorkOrderBasicUnitRelationService workOrderBasicUnitRelationService;
    @Resource
    private WorkOrderBasicUnitDayCountService workOrderBasicUnitDayCountService;
    @Resource
    private WorkOrderBasicUnitCountService workOrderBasicUnitCountService;
    @Resource
    private WorkCenterLineRelevanceService workCenterLineRelevanceService;
    @Resource
    private WorkCenterDeviceRelevanceService workCenterDeviceRelevanceService;
    @Resource
    private WorkCenterTeamRelevanceService workCenterTeamRelevanceService;
    @Resource
    private SkuService skuService;
    @Resource
    private ReportLineAuditLogService reportLineAuditLogService;
    @Lazy
    @Resource
    private WorkOrderExtendService workOrderExtendService;
    @Resource
    private DataxProductOrderService dataxProductOrderService;
    @Resource
    private DataxSaleOrderService dataxSaleOrderService;
    @Resource
    private TaskExecutor taskExecutor;
    @Resource
    private OrderPushDownRecordService orderPushDownRecordService;
    @Resource
    private SubcontractOrderInterface subcontractOrderInterface;

    @Override
    public AutoCountDTO getAutoCountAndDate(String workOrderNumber, Integer reportLineId, Integer lineId, Integer deviceId, Integer teamId) {

        WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
        if (workOrder == null) {
            throw new ResponseException(RespCodeEnum.WORK_ORDER_NOT_FOUND);
        }

        Date now = new Date();
        //计算工单的有效工时的参考值
        Double referenceHours = calculateEffectiveWork(workOrder, now);

        //计算报工工单相关数据总数
        List<ReportLineEntity> orderList = getByWorkOrder(workOrderNumber);

        double workOrderEffectiveHours = orderList.stream().filter(reportLineEntity -> reportLineEntity.getEffectiveHours() != null)
                .mapToDouble(ReportLineEntity::getEffectiveHours).sum();
        double workOrderFinishCount = orderList.stream().filter(reportLineEntity -> reportLineEntity.getFinishCount() != null)
                .mapToDouble(ReportLineEntity::getFinishCount).sum();
        double workOrderUnqualified = orderList.stream().filter(reportLineEntity -> reportLineEntity.getUnqualified() != null)
                .mapToDouble(ReportLineEntity::getUnqualified).sum();

        String dateStr = DateUtil.dateStr(new Date());
        //计算报工产线相关数据总数
        LambdaQueryWrapper<RecordWorkOrderLineDayCountEntity> lineQW = new LambdaQueryWrapper<>();
        lineQW.eq(RecordWorkOrderLineDayCountEntity::getLineId, workOrder.getLineId());
        lineQW.like(RecordWorkOrderLineDayCountEntity::getTime, dateStr);
        List<RecordWorkOrderLineDayCountEntity> lineList = recordWorkOrderLineDayCountService.list(lineQW);
        double lineUnqualified = lineList.stream().filter(recordWorkOrderDayCountEntity -> recordWorkOrderDayCountEntity.getUnqualified() != null)
                .mapToDouble(RecordWorkOrderLineDayCountEntity::getUnqualified).sum();
        double lineFinishCount = lineList.stream().filter(recordWorkOrderDayCountEntity -> recordWorkOrderDayCountEntity.getCount() != null)
                .mapToDouble(RecordWorkOrderLineDayCountEntity::getCount).sum();

        //计算今日产线已报有效工时
        LambdaQueryWrapper<ReportLineEntity> orderLineQW = new LambdaQueryWrapper<>();
        orderLineQW.eq(ReportLineEntity::getLineId, workOrder.getLineId());
        orderLineQW.like(ReportLineEntity::getReportDate, dateStr);
        List<ReportLineEntity> list = reportLineMapper.selectList(orderLineQW);
        double lineEffectiveHours = list.stream().filter(o -> o.getEffectiveHours() != null)
                .mapToDouble(ReportLineEntity::getEffectiveHours).sum();

        //报工或者编辑时获取每日报工数量
        List<ReportDayCountEntity> reportDayCountEntities = reportDayCountService.getReportDayCountEntities(workOrder, reportLineId);
//        Double total = reportDayCountEntities.stream().mapToDouble(ReportDayCountEntity::getFinishCount).sum();

        Double[] autoCount = getAutoCountByWorkOrder(workOrderNumber, lineId, deviceId, teamId);

        return AutoCountDTO.builder()
                .workOrderFinishCount(workOrderFinishCount)
                .workOrderUnqualified(workOrderUnqualified)
                .workOrderEffectiveHours(workOrderEffectiveHours)
                .lineFinishCount(lineFinishCount)
                .lineUnqualified(lineUnqualified)
                .lineEffectiveHours(lineEffectiveHours)
                .autoCount(autoCount[0])
                .autoUnqualified(autoCount[1])
                .referenceHours(referenceHours)
                .autoCountRecordTime(now)
                .reportDayCountList(reportDayCountEntities)
                .build();
    }

    /**
     * 更新报工每日完成数
     *
     * @param entities
     * @return
     */
    @Override
    public List<ReportDayCountEntity> updateReportDayCount(List<ReportDayCountEntity> entities) {
        for (ReportDayCountEntity entity : entities) {
            if (entity.getId() == null) {
                reportDayCountService.save(entity);
                continue;
            }
            LambdaUpdateWrapper<ReportDayCountEntity> wrapper = new LambdaUpdateWrapper<>();
            wrapper.set(ReportDayCountEntity::getFinishCount, entity.getFinishCount()).eq(ReportDayCountEntity::getId, entity.getId());
            reportDayCountService.update(wrapper);
        }
        return entities;
    }

    private Double[] getAutoCountByWorkOrder(String workOrderNumber, Integer lineId, Integer deviceId, Integer teamId) {
        LambdaQueryWrapper<ReportLineEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReportLineEntity::getWorkOrder, workOrderNumber)
                .eq(lineId != null, ReportLineEntity::getLineId, lineId)
                .eq(deviceId != null, ReportLineEntity::getDeviceId, deviceId)
                .eq(teamId != null, ReportLineEntity::getTeamId, teamId)
                .eq(ReportLineEntity::getType, ReportType.AUTO.getType());

        List<ReportLineEntity> reportLineEntities = reportLineMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(reportLineEntities)) {
            return new Double[]{0.0, 0.0};
        }
        return new Double[]{reportLineEntities.get(0).getFinishCount(), reportLineEntities.get(0).getUnqualified()};
    }

    private Double calculateEffectiveWork(WorkOrderEntity workOrderEntity, Date now) {
        //查询该工单对应产线最新的一条上报数据
        QueryWrapper<ReportLineEntity> qw = new QueryWrapper<>();
        qw.lambda().eq(ReportLineEntity::getWorkOrder, workOrderEntity.getWorkOrderNumber())
                .orderByDesc(ReportLineEntity::getCreateTime)
                .orderByDesc(ReportLineEntity::getId)
                .last("limit 1");
        ReportLineEntity entity = reportLineMapper.selectOne(qw);
        if (entity == null) {
            //情况1：如果是第一次报工，则取投产的时间到现在的时间（取小时数）。
            return DateUtil.getDifferenceHour(workOrderEntity.getActualStartDate(), now);
        } else {
            //情况2：前次报工到此次点击报工的时间段的时间（取小时数）。
            return DateUtil.getDifferenceHour(entity.getCreateTime(), now);
        }
    }


    /**
     * 报工---输入产线工单产量，输入一条记录一条，每条都有效
     * 工单、产线、日期
     *
     * @param entity
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void countOutput(ReportLineEntity entity) {
        log.info("报工接口：{}", entity);
        UnitUtil.formatObj(entity);
        String workOrderNumber = entity.getWorkOrder();
        WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
        //兼容除产线报工外的小程序及接口调用
        /*if (CollectionUtils.isEmpty(entity.getReportDayCountList())) {
            entity.setReportDayCountList(reportDayCountService.getReportDayCountEntities(workOrder, null));
        }*/
        // 如果为批次管理物料，且生产批次配置为必填，则必填
        workOrderBatchJudge(entity.getBatch(), workOrder.getMaterialCode());
        // 报工时，读取产品检验控制配置，工艺工序的检验方案控制配置（检验对应检验类型的送检单，合格才能通过）
        CheckInspectSchemeDTO schemeDTO = CheckInspectSchemeDTO.builder()
                .workOrderEntity(workOrder)
                .materialInspectMethodCode(MaterialInspectMethodEnum.PRODUCT_ORDER_BY_ONE_OF_WORK_ORDERS_REPORT.getCode())
                .craftProcedureInspectMethodCode(CraftProcedureInspectMethodEnum.WORK_ORDER_REPORT.getCode())
                .inspectTriggerCodes(Arrays.asList(InspectTriggerConditionEnum.CHECK_BY_EVERY_REPORT.getCode(), InspectTriggerConditionEnum.CHECK_BY_FIRST_REPORT.getCode(), InspectTriggerConditionEnum.SHIFT_CHANGE_CHECK_BY_REPORT.getCode(), InspectTriggerConditionEnum.CROSS_NEW_DATE_CHECK_BY_REPORT.getCode()))
                .abnormalBehavior(Constant.WORK_ORDER_REPORT)
                .build();
        materialInspectMethodService.checkInspectSchemeController(schemeDTO);

        if (entity.getOrderReportType() != null) {
            OrderReportTypeEnum orderReportType = OrderReportTypeEnum.getByCode(entity.getOrderReportType());
            if (orderReportType == null) {
                throw new ResponseException("工单上报类型有误");
            }
        } else {
            // 默认普通类型
            entity.setOrderReportType(OrderReportTypeEnum.COMMON.getCode());
        }
        Date now = new Date();
        // 如果没有传reportEndTime, 则默认是now
        Date reportEndTime = entity.getReportEndTime() == null ? now : entity.getReportEndTime();
        // 如果没有传reportTime, 则默认是reportEndTime
        Date reportStartTime = entity.getReportTime() == null ? reportEndTime : entity.getReportTime();
        Date recordDate = dictService.getRecordDate(reportStartTime);

        String reporter = StringUtils.isBlank(entity.getUserName()) ? null : sysUserService.lambdaQuery().eq(SysUserEntity::getUsername, entity.getUserName()).one().getNickname();
        String operatorNames = null;
        if (StringUtils.isNotBlank(entity.getOperator())) {
            List<String> userNames = Arrays.stream(entity.getOperator().split(Constant.SEP)).collect(Collectors.toList());
            Map<String, String> userNameNickMap = sysUserService.getUserNameNickMap(userNames);
            List<String> operatorNameList = new ArrayList<>();
            for (String userName : userNames) {
                operatorNameList.add(userNameNickMap.get(userName));
            }
            operatorNames = String.join(Constant.SEP, operatorNameList);
        }
        setSupplier(entity);
        ShiftEntity shiftEntity = shiftMapper.selectById(entity.getShiftId());
        entity.setUserNickname(reporter);
        entity.setOperatorName(operatorNames);
        entity.setCreateTime(Optional.ofNullable(entity.getCreateTime()).orElse(now));
        entity.setUpdateTime(Optional.ofNullable(entity.getUpdateTime()).orElse(now));
        entity.setReportTime(reportStartTime);
        entity.setReportEndTime(reportEndTime);
        entity.setReportDate(recordDate);
        entity.setShiftType(shiftEntity == null ? null : shiftEntity.getShiftType());
        entity.setType(StringUtils.isBlank(entity.getType()) ? ReportType.REPORT.getType() : entity.getType());
        // 工作中心
        WorkCenterEntity workCenter = workCenterService.getByIdCache(workOrder.getWorkCenterId());
        buildWorkCenterData(entity, workCenter);
        // 生产基本单元
        WorkCenterTypeEnum workCenterType = WorkCenterTypeEnum.getByCode(workCenter.getType());
        WorkOrderBasicUnitRelationEntity relation;
        switch (workCenterType) {
            case LINE:
                List<WorkOrderBasicUnitRelationEntity> lineRelations = workOrderBasicUnitRelationService.getLineRelations(workOrderNumber, null);
                if (CollectionUtils.isEmpty((lineRelations))) {
                    throw new ResponseException(RespCodeEnum.WORK_ORDER_NO_HAS_PRODUCING_BASIC_UNIT);
                }
                // 没有则选第一个
                if (entity.getLineId() == null) {
                    relation = lineRelations.get(0);
                    entity.setLineId(relation.getProductionBasicUnitId());
                } else {
                    Map<Integer, WorkOrderBasicUnitRelationEntity> lineIdMap = lineRelations.stream().collect(Collectors.toMap(WorkOrderBasicUnitRelationEntity::getProductionBasicUnitId, Function.identity()));
                    relation = lineIdMap.get(entity.getLineId());
                    // 有则校验
                    if (relation == null) {
                        throw new ResponseException(RespCodeEnum.WORK_ORDER_NO_MAPPING_PRODUCING_BASIC_UNIT);
                    }
                }
                entity.setLineName(relation.getProductionBasicUnitName());
                break;
            case TEAM:
                List<WorkOrderBasicUnitRelationEntity> teamRelations = workOrderBasicUnitRelationService.getTeamRelations(workOrderNumber, null);
                if (CollectionUtils.isEmpty((teamRelations))) {
                    throw new ResponseException(RespCodeEnum.WORK_ORDER_NO_HAS_PRODUCING_BASIC_UNIT);
                }
                // 没有则选第一个
                if (entity.getTeamId() == null) {
                    relation = teamRelations.get(0);
                    entity.setTeamId(relation.getProductionBasicUnitId());
                } else {
                    Map<Integer, WorkOrderBasicUnitRelationEntity> teamIdMap = teamRelations.stream().collect(Collectors.toMap(WorkOrderBasicUnitRelationEntity::getProductionBasicUnitId, Function.identity()));
                    // 有则校验
                    relation = teamIdMap.get(entity.getTeamId());
                    if (relation == null) {
                        throw new ResponseException(RespCodeEnum.WORK_ORDER_NO_MAPPING_PRODUCING_BASIC_UNIT);
                    }
                }
                entity.setTeamName(relation.getProductionBasicUnitName());
                break;
            case DEVICE:
                List<WorkOrderBasicUnitRelationEntity> deviceRelations = workOrderBasicUnitRelationService.getDeviceRelations(workOrderNumber, null);
                if (CollectionUtils.isEmpty((deviceRelations))) {
                    throw new ResponseException(RespCodeEnum.WORK_ORDER_NO_HAS_PRODUCING_BASIC_UNIT);
                }
                // 没有则选第一个
                if (entity.getDeviceId() == null) {
                    relation = deviceRelations.get(0);
                    entity.setDeviceId(relation.getProductionBasicUnitId());
                } else {
                    Map<Integer, WorkOrderBasicUnitRelationEntity> deviceIdMap = deviceRelations.stream().collect(Collectors.toMap(WorkOrderBasicUnitRelationEntity::getProductionBasicUnitId, Function.identity()));
                    // 有则校验
                    relation = deviceIdMap.get(entity.getDeviceId());
                    if (relation == null) {
                        throw new ResponseException(RespCodeEnum.WORK_ORDER_NO_MAPPING_PRODUCING_BASIC_UNIT);
                    }
                }
                entity.setDeviceName(relation.getProductionBasicUnitName());
                break;
            default:
                throw new ResponseException(RespCodeEnum.WORK_CENTER_IS_NOT_FOUND);
        }
        setRelevanceResource(entity);
        checkSKuAndBarcode(entity, workOrder);
        // 客户名称，优先取工单的客户名称，取不到再取关联的销售订单的客户名称
        if (StringUtils.isNotBlank(workOrder.getCustomerName())) {
            entity.setCustomerName(workOrder.getCustomerName());
        } else {
            if (StringUtils.isNotBlank(workOrder.getSaleOrderNumber())) {
                DataxSaleOrderEntity saleOrder = dataxSaleOrderService.lambdaQuery().eq(DataxSaleOrderEntity::getSaleOrderNumber, workOrder.getSaleOrderNumber()).one();
                if (saleOrder != null) {
                    entity.setCustomerName(saleOrder.getCustomerName());
                }
            }
        }

        // 判断工序
        Integer craftProcedureId = entity.getCraftProcedureId();
        if (craftProcedureId != null) {
            boolean existCraftProcedure = workOrderProcedureRelationService.lambdaQuery()
                    .eq(WorkOrderProcedureRelationEntity::getCraftProcedureId, craftProcedureId)
                    .eq(WorkOrderProcedureRelationEntity::getWorkOrderNumber, workOrderNumber)
                    .exists();
            if (!existCraftProcedure) {
                throw new ResponseException("工序工序id: " + craftProcedureId + ", 不属于工单：" + workOrderNumber);
            }
            CraftProcedureEntity craftProcedure = craftProcedureService.getById(craftProcedureId);
            if (craftProcedure == null) {
                throw new ResponseException("找不到工序工序id: " + craftProcedureId);
            }
            boolean lastProcedure = Constant.YES.equals(craftProcedure.getIsLastProcedure());
            List<String> urls = entity.getPicUrls() != null ? Arrays.asList(entity.getPicUrls()) : Collections.emptyList();
            ReportLineProcedureEntity reportLineProcedure = ReportLineProcedureEntity.builder()
                    .workOrderNumber(workOrder.getWorkOrderNumber())
                    .craftProcedureId(craftProcedureId)
                    .lastProcedure(lastProcedure)
                    .lineId(entity.getLineId())
                    .teamId(entity.getTeamId())
                    .deviceId(entity.getDeviceId())
                    .shiftId(entity.getShiftId())
                    .qualityLevel(entity.getQualityLevel())
                    .startTime(reportStartTime)
                    .endTime(reportEndTime)
                    .recordDate(entity.getReportDate())
                    .finishCount(entity.getFinishCount())
                    .unqualified(entity.getUnqualified())
                    .operator(entity.getOperator())
                    .userName(entity.getUserName())
                    .effectiveHours(entity.getEffectiveHours())
                    .batch(entity.getBatch())
                    .batchRemark(entity.getBatchRemark())
                    .scaleFactor(entity.getScaleFactor())
                    .totalScale(entity.getTotalScale())
                    .defectDesc(entity.getDefectDesc())
                    .picUrls(String.join(Constant.SEP, urls))
                    .createTime(entity.getCreateTime())
                    .resourceDeviceCode(entity.getResourceDeviceCode())
                    .resourceDeviceName(entity.getResourceDeviceName())
                    .resourceLineCode(entity.getResourceLineCode())
                    .resourceLineName(entity.getResourceLineName())
                    .resourceTeamCode(entity.getResourceTeamCode())
                    .resourceTeamName(entity.getResourceTeamName())
                    .workCenterType(entity.getWorkCenterType())
                    .build();
            reportLineProcedureService.save(reportLineProcedure);
            // 最后一道工序才进行工单报工
            if (lastProcedure) {
                entity.setReportLineProcedureId(reportLineProcedure.getId());
                dealCreateReportLine(entity, now, workOrder);
            }
        } else {
            //不上报工序， 走之前的逻辑
            dealCreateReportLine(entity, now, workOrder);
        }
    }

    /**
     * 校验 sku 与批次
     * v3.20.3 报工新增sku
     *
     * @param entity    报工对象
     * @param workOrder 工单
     */
    private void checkSKuAndBarcode(ReportLineEntity entity, WorkOrderEntity workOrder) {
        String batch = entity.getBatch();
        BarCodeEntity barCode = null;
        if (StringUtils.isNotBlank(batch)) {
            barCode = barCodeService.getByBarCode(batch);
            if (barCode == null) {
                throw new ResponseException(RespCodeEnum.SYSTEM_NOT_BAR_CODE);
            }
            // 不知道为啥产线报工会存批次备注，为了保持数据一致性，所以这样做（新增报工前如有+批次，会调用创建批次接口）
            barCode.setRemarks(entity.getBatchRemark());
            barCodeService.updateById(barCode);
        }
        Integer skuId = entity.getSkuId();
        // sku为空时的默认值
        if (skuId == null) {
            if (barCode != null) {
                entity.setSkuId(barCode.getSkuId());
            } else {
                entity.setSkuId(workOrder.getSkuId());
            }
        } else {
            // sku是否存在
            if (!Constants.SKU_ID_DEFAULT_VAL.equals(skuId)) {
                if (skuService.getById(skuId) == null) {
                    throw new ResponseException("sku在该物料下不存在不存在");
                }
            }
            // 输入的sku与批次的sku 要一致
            if (barCode != null) {
                if (!Objects.equals(skuId, barCode.getSkuId())) {
                    throw new ResponseException("输入的sku与批次号的sku不一致");
                }
            }
        }
    }

    private static void buildWorkCenterData(ReportLineEntity entity, WorkCenterEntity workCenterEntity) {
        entity.setResourceTypeName(WorkCenterTypeEnum.getNameByCode(workCenterEntity.getRelevanceType()));
        entity.setWorkCenterId(workCenterEntity.getId());
        entity.setWorkCenterName(workCenterEntity.getName());
        entity.setWorkCenterType(workCenterEntity.getType());
        entity.setWorkCenterTypeName(WorkCenterTypeEnum.getNameByCode(workCenterEntity.getType()));
    }

    private void dealCreateReportLine(ReportLineEntity entity, Date now, WorkOrderEntity workOrder) {
        String workOrderNumber = workOrder.getWorkOrderNumber();
        // 1.11.1 报工数据处理送检单
        dealInspectSheet(entity);

        //是否上报了产量
        boolean updateFinishCount = entity.getFinishCount() != null;
        //是否上报了不合格数
        boolean updateUnqualified = entity.getUnqualified() != null;

        //插入reportCountLine
        ReportLineEntity reportLineEntity = dealReportLineReport(entity, updateFinishCount, updateUnqualified, workOrder.getWorkCenterType(), now);
        //工装
        setProcessAssembly(reportLineEntity.getProcessAssemblyList(), reportLineEntity.getId());
        /*if (updateFinishCount) {
            //插入每日报工表
            reportDayCountService.saveOrUpdateReportDayCount(entity.getReportDayCountList(), now, reportLineEntity.getId(), reportLineEntity.getFinishCount());
        }*/

        //查询该工单所有上报记录(包括自动报工记录)
        List<ReportLineEntity> reports = getByWorkOrder(entity.getWorkOrder());
        //更新工单的有效工时
        updateWorkOrderEffectiveHours(entity.getEffectiveHours(), workOrder, reports);

        // 初始化数据
        double totalFinish = 0.0;
        double totalUnqualified = entity.getUnqualified() != null ? entity.getUnqualified() : 0.0;
        if (CollectionUtils.isNotEmpty(reports)) {
            totalFinish = getFinishCount(reports, workOrder.getCoefficient());
            totalUnqualified = getUnqualified(reports);
        }
        updateWorkOrder(workOrder, updateFinishCount, updateUnqualified, totalFinish, totalUnqualified);
        // 重新获取一下简单的工单数据
        WorkOrderEntity finalWorkOrder = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);

        //工单节点自动上报记录
        nodeAutoReportService.workOrderAutoReport(finalWorkOrder);

        reportLineEntity.setLineCode(workOrder.getLineCode());

        // 消息推送待事务完成后统一发送，避免逻辑先后顺序存在偏差
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
            @Override
            public void afterCommit() {
                taskExecutor.execute(() -> {
                    // 更新订单的进度
                    if (entity.getInner()) {
                        updateOrderProgress(finalWorkOrder);
                    }
                    // 生产订单自动完成消息推送（生效 -> 完成）
                    writeBackProductOrder2WorkOrder.pushProductOrderStateAutoFinishMsg(finalWorkOrder);
                    //工单报工数量刷新
                    workOrderService.sendWebSocket(finalWorkOrder);
                    // 给任务中心推送报工消息
                    WorkOrderTaskDTO taskDTO = WorkOrderTaskDTO.builder()
                            .workOrderNumber(finalWorkOrder.getWorkOrderNumber())
                            .reporter(entity.getUserName())
                            .log(entity.getUserName() + "进行了报工")
                            .relateType(TaskRelationTypeEnum.WORK_ORDER_REPORT.getTypeCode())
                            .relateId(String.valueOf(reportLineEntity.getId()))
                            .build();
                    workOrderExtendService.pushToTask(true, taskDTO);
//                    messagePushToKafkaService.pushNewMessage(taskDTO, Constants.KAFKA_VALUE_CHAIN_TOPIC, KafkaMessageTypeEnum.REPORT_LINE_ADD);
                    //推送消息
                    messagePushToKafkaService.pushNewMessage(reportLineEntity, Constants.KAFKA_RECORD_TOPIC, KafkaMessageTypeEnum.REPORT_LINE_ADD);
                    //更新产量表
                    updateOutPut(entity.getReportDate());
                    //手工上报的情况,会把之前的工单每日完成数删除，根据手工上报的数量重新设置工单每日完成数
                    ReportCountService self = SpringUtil.getBean(ReportCountService.class);
                    self.updateAllWorkOrderDayCount(finalWorkOrder, reports, updateFinishCount, updateUnqualified);

                    // 新增人员计时计件记录
                    staffPieceWorkTimeService.setStaffTimingPiece(reportLineEntity, workOrderNumber, null);
                    //不良消息通知
                    if (reportLineEntity.getUnqualified() != null && reportLineEntity.getUnqualified() != 0) {
                        NoticeConfigBuilder noticeConfigBuilderTwo = NoticeConfigBuilder.builder()
                                .sendUsername(userAuthenService.getUsername())
                                .workOrderNumber(workOrderNumber)
                                .saleOrderNumber(CollectionUtils.isEmpty(finalWorkOrder.getSaleOrderList()) ? null : finalWorkOrder.getSaleOrderList().stream().map(SaleOrderEntity::getSaleOrderNumber).collect(Collectors.joining(Constant.SEP)))
                                .productOrderNumber(CollectionUtils.isEmpty(finalWorkOrder.getProductOrderList()) ? null : finalWorkOrder.getProductOrderList().stream().map(ProductOrderEntity::getProductOrderNumber).collect(Collectors.joining(Constant.SEP)))
                                .materialCode(finalWorkOrder.getMaterialCode())
                                .materialName(finalWorkOrder.getMaterialFields() == null ? null : finalWorkOrder.getMaterialFields().getName())
                                .procedureName(finalWorkOrder.getProcedureName())
                                .noticeType(NoticeTypeEnum.BAD_NEWS_NOTICE.getCode())
                                .lineId(finalWorkOrder.getLineId())
                                .lineName(finalWorkOrder.getLineName())
                                .defectReason(reportLineEntity.getDefectDesc())
                                .defectNum(reportLineEntity.getUnqualified())
                                .redisKey(NoticeTypeEnum.BAD_NEWS_NOTICE.getCode() + "_" + reportLineEntity.getId())
                                .build();
                        infoNoticeConfigService.sendInfoNotice(noticeConfigBuilderTwo);
                    }
                    // 刷新关联批次的生产数量和不良数量
                    dealBarCode(entity.getBatch(), finalWorkOrder, reports);
                    recordWorkOrderUnqualifiedService.defectNotice(finalWorkOrder);
                    // 增加生产基本单元产量记录表
                    workOrderBasicUnitCountService.addRecord(finalWorkOrder, entity.getProductionBasicUnitId(), true);
                    // 关联资源的产量记录表
                    if (entity.getRelevanceUnitId() != null) {
                        workOrderBasicUnitCountService.addRecord(finalWorkOrder, entity.getRelevanceUnitId(), false);
                    }
                });
            }
        });
    }

    private void setSupplier(ReportLineEntity entity) {
        if (StringUtils.isNotBlank(entity.getSupplierCode())) {
            SupplierEntity supplier = supplierService.lambdaQuery().eq(SupplierEntity::getCode, entity.getSupplierCode()).last("limit 1").one();
            if (supplier == null) {
                throw new ResponseException("找不到供应商：" + entity.getSupplierCode());
            }
            entity.setSupplierName(supplier.getName());
        }
    }

    /**
     * 将report_line中同一个batch的数量 ->  汇总至barCode
     */
    private void dealBarCode(String batch, WorkOrderEntity workOrder, List<ReportLineEntity> reports) {
        // 对于barCode, 这个batch是唯一的
        BarCodeEntity barCodeEntity = barCodeService.lambdaQuery().eq(BarCodeEntity::getBarCode, batch).one();
        if (Objects.nonNull(barCodeEntity)) {
            if (BarCodeTypeEnum.PRODUCT_BAR_CODE.getCode().equals(barCodeEntity.getRuleType())) {
                updateProductBarCode(batch, workOrder);
            } else {
                // 相关批次的上报记录
                List<ReportLineEntity> batchReports = reports.stream().filter(e -> Objects.equals(batch, e.getBatch())).collect(Collectors.toList());
                double batchFinishCount = getFinishCount(batchReports, workOrder.getCoefficient());
                double batchUnqualified = getUnqualified(batchReports);
                updateBarCode(batch, batchFinishCount, batchUnqualified);
            }
        }
    }

    /**
     * 订单批次只有最后一道工序会刷新
     * 订单最后工序的工单可能存在多个，需找到订单相关所有最后工序的工单，再找到这些工单对应批batch的上报记录，汇总至barCode
     *
     * @param batch     批次
     * @param workOrder 工单
     */
    private void updateProductBarCode(String batch, WorkOrderEntity workOrder) {
        // 订单批次只有最后一道工序会刷新
        if (CollectionUtils.isNotEmpty(workOrderService.filterLastProcedureWorkOrders(Collections.singletonList(workOrder)))) {
            List<WorkOrderEntity> allWorkOrders = workOrderService.listByProductOrderOrderNumbers(Collections.singletonList(workOrder.getProductOrderNumber()));
            // 找到该订单下所有最后一道工序的工单
            List<WorkOrderEntity> batchWorkOrders = workOrderService.filterLastProcedureWorkOrders(allWorkOrders);
            if (CollectionUtils.isNotEmpty(batchWorkOrders)) {
                List<String> batchWorkOrderNumbers = batchWorkOrders.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
                List<ReportLineEntity> batchReports = reportLineMapper.selectList(
                        Wrappers.lambdaQuery(ReportLineEntity.class)
                                .eq(ReportLineEntity::getBatch, batch)
                                .in(ReportLineEntity::getWorkOrder, batchWorkOrderNumbers)
                );
                if (CollectionUtils.isNotEmpty(batchReports)) {
                    // 按工单分组
                    Map<String, WorkOrderEntity> batchWorkOrderNumberMap = batchWorkOrders.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, Function.identity()));
                    Map<String, List<ReportLineEntity>> workOrderReportsGroup = batchReports.stream().collect(Collectors.groupingBy(ReportLineEntity::getWorkOrder));
                    // 分组求和, 不同工单的报工系数不一样
                    double batchFinishCount = workOrderReportsGroup.entrySet().stream().mapToDouble(entry -> {
                        WorkOrderEntity batchWorkOrder = batchWorkOrderNumberMap.get(entry.getKey());
                        return getFinishCount(entry.getValue(), Optional.ofNullable(batchWorkOrder).map(WorkOrderEntity::getCoefficient).orElse(1d));
                    }).sum();
                    double batchUnqualified = getUnqualified(batchReports);
                    updateBarCode(batch, batchFinishCount, batchUnqualified);
                }
            }
        }
    }

    private void updateBarCode(String batch, double batchFinishCount, double batchUnqualified) {
        barCodeService.lambdaUpdate().eq(BarCodeEntity::getBarCode, batch)
                .set(BarCodeEntity::getFinishCount, batchFinishCount)
                .set(BarCodeEntity::getUnqualified, batchUnqualified)
                .update();
    }

    private WorkOrderFinishCountIncludeDefectConfDTO getWorkOrderFinishCountIncludeDefectConf() {
        FullPathCodeDTO dto = FullPathCodeDTO.builder()
                .fullPathCode(ConfigConstant.FINISH_COUNT_IS_INCLUDE_DEFECT_CONF).build();
        return businessConfigService.getValueDto(dto, WorkOrderFinishCountIncludeDefectConfDTO.class);
    }

    /**
     * 如果为批次管理物料，且生产批次配置为必填，则必填
     */
    private void workOrderBatchJudge(String batch, String materialCode) {
        MaterialEntity materialEntity = materialService.getSimpleMaterialByCode(materialCode);
        FullPathCodeDTO dto = FullPathCodeDTO.builder()
                .fullPathCode(ConfigConstant.WORK_ORDER_BATCH_CONFIG).build();
        WorkOrderBatchConfigDTO config = businessConfigService.getValueDto(dto, WorkOrderBatchConfigDTO.class);
        if (StringUtils.isBlank(batch) && config.getBatchMngMaterialIsRequired()) {
            throw new ResponseException(RespCodeEnum.WORK_ORDER_BATCH_MATERIAL_IS_REQUIRED);
        }
    }

    private void setRelevanceResource(ReportLineEntity entity) {
        WorkCenterTypeEnum resourceTypeEnum = WorkCenterTypeEnum.getByName(entity.getResourceTypeName());
        // 关联资源
        String resourceLineCode = entity.getResourceLineCode();
        String resourceTeamCode = entity.getResourceTeamCode();
        String resourceDeviceCode = entity.getResourceDeviceCode();
        Integer workCenterId = entity.getWorkCenterId();
        String workCenterName = entity.getWorkCenterName();
        if (StringUtils.isNotBlank(resourceLineCode)) {
            if (resourceTypeEnum != WorkCenterTypeEnum.LINE) {
                throw new ResponseException("该工单的关联资源类型不为制造单元");
            }
            ProductionLineEntity line = SpringUtil.getBean(ProductionLineService.class).getEntityByLineCode(resourceLineCode);
            if (line == null) {
                throw new ResponseException(String.format("找不到code=%s的制造单元", resourceLineCode));
            }
            boolean exists = workCenterLineRelevanceService.lambdaQuery()
                    .eq(WorkCenterLineRelevanceEntity::getLineId, line.getProductionLineId())
                    .eq(WorkCenterLineRelevanceEntity::getWorkCenterId, workCenterId)
                    .exists();
            if (!exists) {
                throw new ResponseException(String.format("制造单元[%s]不在工作中心[%s]的关联资源下", resourceLineCode, workCenterName));
            }
            entity.setResourceLineId(line.getProductionLineId());
            entity.setResourceLineName(line.getName());
        }
        if (StringUtils.isNotBlank(resourceTeamCode)) {
            if (resourceTypeEnum != WorkCenterTypeEnum.TEAM) {
                throw new ResponseException("该工单的关联资源类型不为班组");
            }
            SysTeamEntity team = teamService.getTeamByCode(resourceTeamCode);
            if (team == null) {
                throw new ResponseException(String.format("找不到code=%s的班组", resourceTeamCode));
            }
            boolean exists = workCenterTeamRelevanceService.lambdaQuery()
                    .eq(WorkCenterTeamRelevanceEntity::getTeamId, team.getId())
                    .eq(WorkCenterTeamRelevanceEntity::getWorkCenterId, workCenterId)
                    .exists();
            if (!exists) {
                throw new ResponseException(String.format("班组[%s]不在工作中心[%s]的关联资源下", resourceTeamCode, workCenterName));
            }
            entity.setResourceTeamId(team.getId());
            entity.setResourceTeamName(team.getTeamName());
        }
        if (StringUtils.isNotBlank(resourceDeviceCode)) {
            if (resourceTypeEnum != WorkCenterTypeEnum.DEVICE) {
                throw new ResponseException("该工单的关联资源类型不为设备");
            }
            DeviceEntity device = deviceService.getByDeviceCode(resourceDeviceCode);
            if (device == null) {
                throw new ResponseException(String.format("找不到code=%s的设备", resourceDeviceCode));
            }
            boolean exists = workCenterDeviceRelevanceService.lambdaQuery()
                    .eq(WorkCenterDeviceRelevanceEntity::getDeviceId, device.getDeviceId())
                    .eq(WorkCenterDeviceRelevanceEntity::getWorkCenterId, workCenterId)
                    .exists();
            if (!exists) {
                throw new ResponseException(String.format("设备[%s]不在工作中心[%s]的关联资源下", resourceDeviceCode, workCenterName));
            }
            entity.setResourceDeviceId(device.getDeviceId());
            entity.setResourceDeviceName(device.getDeviceName());
        }
    }

    /**
     * 设置关联工装
     *
     * @param processAssemblyList
     * @param reportLineId
     */
    private void setProcessAssembly(List<String> processAssemblyList, Integer reportLineId) {
        if (CollectionUtils.isEmpty(processAssemblyList) || reportLineId == null) {
            return;
        }
        reportLineProcessAssemblyService.lambdaUpdate().eq(ReportLineProcessAssemblyEntity::getReportLineId, reportLineId).remove();
        List<ReportLineProcessAssemblyEntity> list = new ArrayList<>();
        for (String code : processAssemblyList) {
            list.add(ReportLineProcessAssemblyEntity.builder().reportLineId(reportLineId).code(code).build());
        }
        reportLineProcessAssemblyService.saveBatch(list);
    }

    private void updateWorkOrder(WorkOrderEntity workOrder, boolean updateFinishCount, boolean updateUnqualified, double totalFinish, double totalUnqualified) {

        //前端有传产量或者不合格数才更新
        WorkOrderEntity build = WorkOrderEntity.builder().workOrderId(workOrder.getWorkOrderId())
                .finishCount(updateFinishCount ? totalFinish : null)
                .unqualified(updateUnqualified ? totalUnqualified : null)
                .build();
        if (updateFinishCount) {
            Double quantity = workOrder.getPackageQuantity() != null ? workOrder.getPackageQuantity() : workOrder.getPlanQuantity();
            build.setProgress(build.getFinishCount() / (quantity == 0 ? 1 : quantity));
        }
        //变更查找已被使用的批次算是实际完成批次数
        //统计报工记录中批次去重后的条数，有就统计不考虑报工的实际数量DYJ
        List<ReportLineEntity> reportLineEntities = reportLineMapper.selectList(
                new LambdaUpdateWrapper<ReportLineEntity>().eq(ReportLineEntity::getWorkOrder, workOrder.getWorkOrderNumber())
                        .isNotNull(ReportLineEntity::getBatch)
                        .groupBy(ReportLineEntity::getBatch));
        build.setActualBatches((double) reportLineEntities.size());
        //更新工单
        workOrderService.updateByIdAndDefectConfig(build, WorkOrderUnqualifiedSourceEnum.LINE_REPORT);

        FullPathCodeDTO configDto = FullPathCodeDTO.builder()
                .fullPathCode(ConfigConstant.WORK_ORDER_STATE_CONFIG).build();
        Map<String, String> valueMap = businessConfigService.getValueMap(configDto);
        Boolean autoFinished = JSON.parseObject(valueMap.get(ConfigValueConstant.AUTO_FINISHED), Boolean.class);
        if (Boolean.FALSE.equals(autoFinished)) {
            return;
        }
        // 自动完成，开启配置并且计划数等于完成数
        if (workOrder.getPlanQuantity().equals(build.getFinishCount())) {
            ProductionLineService productionLineService = SpringUtil.getBean(ProductionLineService.class);
            productionLineService.reportAction(ReportDTO.builder().workOrder(workOrder.getWorkOrderNumber()).action(Constant.END).build());
        }
    }

    /**
     * 工单报工时将生产数量同步到送检单
     *
     * @param entity
     */
    private void dealInspectSheet(ReportLineEntity entity) {
        if (StringUtils.isNotBlank(entity.getBatch())) {
            QueryWrapper<ReportLineEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().eq(ReportLineEntity::getBatch, entity.getBatch());
            List<ReportLineEntity> listReport = reportLineMapper.selectList(queryWrapper);
            double sum = listReport.stream().mapToDouble(ReportLineEntity::getFinishCount).summaryStatistics().getSum();
            // 处理送检单数据
            inspectionSheetInterface.updateProductQuality(sum, entity.getBatch());
        }
    }

    /**
     * 更新工单的有效工时
     *
     * @param effectiveHours
     * @param workOrderEntity
     */
    private void updateWorkOrderEffectiveHours(Double effectiveHours, WorkOrderEntity workOrderEntity, List<ReportLineEntity> list) {
        //如果没有传报工的有效工时的参数时 则不处理（考虑到非奥维斯的情况）
        if (effectiveHours == null) {
            return;
        }
        //该产线下该工单所有报工录入的有效工时总和(包含档次报工记录的有效工时)
        if (CollectionUtils.isNotEmpty(list)) {
            double oldTotalHours = list.stream().filter(o -> o.getEffectiveHours() != null)
                    .mapToDouble(ReportLineEntity::getEffectiveHours).sum();
            workOrderEntity.setEffectiveHours(oldTotalHours);
            WorkOrderEntity build = WorkOrderEntity.builder().workOrderId(workOrderEntity.getWorkOrderId()).effectiveHours(oldTotalHours).build();
            workOrderService.updateById(build);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAllWorkOrderDayCount(WorkOrderEntity workOrder, List<ReportLineEntity> reportLineEntities, boolean updateFinishCount, boolean updateUnqualified) {
        //两个都不更新
        if (!updateFinishCount && !updateUnqualified) {
            return;
        }

        //按日期分组
        Map<Date, List<ReportLineEntity>> dayCollect = reportLineEntities.stream().collect(Collectors.groupingBy(ReportLineEntity::getReportDate));

        //先查出原有的工单每日产量
        List<RecordWorkOrderDayCountEntity> entityList = recordWorkOrderDayCountService.lambdaQuery()
                .eq(RecordWorkOrderDayCountEntity::getWorkOrderNumber, workOrder.getWorkOrderNumber()).list();
        Set<Date> workOrderDates = entityList.stream().map(RecordWorkOrderDayCountEntity::getTime).collect(Collectors.toSet());
        Map<Date, Double> inputMap = entityList.stream().collect(Collectors.toMap(RecordWorkOrderDayCountEntity::getTime, RecordWorkOrderDayCountEntity::getInput, (key1, key2) -> key2));
        //全部删除
        LambdaQueryWrapper<RecordWorkOrderDayCountEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(RecordWorkOrderDayCountEntity::getWorkOrderNumber, workOrder.getWorkOrderNumber());
        recordWorkOrderDayCountService.remove(qw);
        // lineDayCount也要删除
        recordWorkOrderLineDayCountService.remove(Wrappers.lambdaQuery(RecordWorkOrderLineDayCountEntity.class).eq(RecordWorkOrderLineDayCountEntity::getWorkOrderNumber, workOrder.getWorkOrderNumber()));
        applicationContext.publishEvent(new LimitWorkOrderDayCountDeleteEvent(this, BeanUtil.copyToList(entityList, RecordWorkOrderDayCountEntity.class)));
        /*List<ReportDayCountEntity> list = reportDayCountService.lambdaQuery()
                .eq(ReportDayCountEntity::getWorkOrder, workOrder.getWorkOrderNumber()).list();
        LinkedHashMap<Date, List<ReportDayCountEntity>> collect = list.stream()
                .sorted(Comparator.comparing(ReportDayCountEntity::getReportDate))
                .collect(Collectors.groupingBy(ReportDayCountEntity::getReportDate, LinkedHashMap::new, Collectors.toList()));*/

        //更新每天的workOrderDayCount的合格数
        if (updateFinishCount) {
//            for (Map.Entry<Date, List<ReportDayCountEntity>> longListEntry : collect.entrySet()) {
            for (Map.Entry<Date, List<ReportLineEntity>> longListEntry : dayCollect.entrySet()) {

                List<ReportLineEntity> value = longListEntry.getValue();
                double finishCount = getFinishCount(value, workOrder.getCoefficient());
                recordWorkOrderDayCountService.saveOrUpdateWorkOrderDayCount(workOrder, finishCount, null, longListEntry.getKey());
                Double input = inputMap.get(longListEntry.getKey());
                //修改投入数
                if (input != null && !input.equals(0.0)) {
                    recordWorkOrderDayCountService.updateOrSaveInput(workOrder, longListEntry.getKey(), input);
                }
            }
        } else {
            //如果不需要更新每日产量，则将原有的数据插入回去
            for (RecordWorkOrderDayCountEntity entity : entityList) {
                recordWorkOrderDayCountService.saveOrUpdateWorkOrderDayCount(workOrder, entity.getCount(), null, entity.getTime());
            }
        }

        //更新每天的workOrderDayCount的不合格数
        if (updateUnqualified) {
            for (Map.Entry<Date, List<ReportLineEntity>> longListEntry : dayCollect.entrySet()) {
                double totalUnqualified = getUnqualified(longListEntry.getValue());
                recordWorkOrderDayCountService.saveOrUpdateWorkOrderDayCount(workOrder, null, totalUnqualified, longListEntry.getKey());
            }
        } else {
            //如果不需要更新每日不合格数，则将原有的数据插入回去
            for (RecordWorkOrderDayCountEntity entity : entityList) {
                recordWorkOrderDayCountService.saveOrUpdateWorkOrderDayCount(workOrder, null, entity.getUnqualified(), entity.getTime());
            }
        }

        this.refreshReportLineBasicUnitDayCount(workOrder, reportLineEntities);

//        //需要刷新oee的日期都加入集合中
//        workOrderDates.addAll(dayCollect.keySet());
//        //workOrderDates.addAll(collect.keySet());
//
//        //组装成list调用公共方法
//        ProductionLineService productionLineService = SpringUtil.getBean(ProductionLineService.class);
//        ProductionLineEntity lineEntity = productionLineService.getById(workOrder.getLineId());
//        if (lineEntity == null) {
//            return;
//        }
//        List<ProductionLineEntity> lineList = new ArrayList<>();
//        lineList.add(lineEntity);
//        Map<Integer, Integer> map = new HashMap<>(2);
//        map.put(lineEntity.getProductionLineId(), lineEntity.getModelId());
//        //更新该产线涉及到的所有记录的oee
//        for (Date date : workOrderDates) {
//            refreshLineOee(date, lineList, map);
//        }

    }

    private void refreshReportLineBasicUnitDayCount(WorkOrderEntity workOrder, List<ReportLineEntity> reportLines) {
        Map<String, List<ReportLineEntity>> basicUnitDayCountGroup = reportLines.stream().collect(Collectors.groupingBy(ReportLineEntity::basicUnitDayCountUniCode));
        List<WorkOrderBasicUnitDayCountEntity> basicUnitDayCounts = basicUnitDayCountGroup.values().stream().map(innerReports -> {
            ReportLineEntity baseInfo = innerReports.get(0);
            double count = getFinishCount(innerReports, workOrder.getCoefficient());
            double unqualified = getUnqualified(innerReports);
            return WorkOrderBasicUnitDayCountEntity.builder()
                    .workOrderNumber(baseInfo.getWorkOrder())
                    .productionBasicUnitType(baseInfo.getWorkCenterType())
                    .productionBasicUnitId(baseInfo.getProductionBasicUnitId())
                    .recordDate(baseInfo.getReportDate())
                    .materialCode(workOrder.getMaterialCode())
                    .count(count)
                    .unqualified(unqualified)
                    .isMain(true)
                    .build();
        }).collect(Collectors.toList());
        // 关联资源的, 先过滤的没有的
        Map<String, List<ReportLineEntity>> relevanceUnitDayCountGroup = reportLines.stream().filter(e -> StringUtils.isNotBlank(e.getRelevanceUnitDayCountUniCode()))
                .collect(Collectors.groupingBy(ReportLineEntity::getRelevanceUnitDayCountUniCode));
        List<WorkOrderBasicUnitDayCountEntity> relevanceUnitDayCounts = relevanceUnitDayCountGroup.values().stream().map(innerReports -> {
            ReportLineEntity baseInfo = innerReports.get(0);
            double count = getFinishCount(innerReports, workOrder.getCoefficient());
            double unqualified = getUnqualified(innerReports);
            return WorkOrderBasicUnitDayCountEntity.builder()
                    .workOrderNumber(baseInfo.getWorkOrder())
                    .productionBasicUnitType(baseInfo.getRelevanceType())
                    .productionBasicUnitId(baseInfo.getRelevanceUnitId())
                    .recordDate(baseInfo.getReportDate())
                    .materialCode(workOrder.getMaterialCode())
                    .count(count)
                    .unqualified(unqualified)
                    .isMain(false)
                    .build();
        }).collect(Collectors.toList());
        // 从业务来说 basicUnit与relevanceUnit的生产资源不会有交集（且），这里可以分开更新
        workOrderBasicUnitDayCountService.batchUpsertByUniCode(basicUnitDayCounts, true);
        workOrderBasicUnitDayCountService.batchUpsertByUniCode(relevanceUnitDayCounts, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCount(ReportLineEntity entity) {
        log.info("修改报工接口：{}", JSON.toJSONString(entity));
        UnitUtil.formatObj(entity);
        ReportLineEntity old = reportLineMapper.selectById(entity.getId());
        if (old == null) {
            throw new ResponseException("找不到该报工记录");
        }
        if (old.hasAudit()) {
            throw new ResponseException("该报工记录已审核，无法修改");
        }
        Date now = new Date();
        if (entity.getReportTime() == null) {
            entity.setReportTime(Objects.nonNull(old.getReportTime()) ? old.getReportTime() : now);
        }
        if (entity.getReportEndTime() == null) {
            entity.setReportEndTime(Objects.nonNull(old.getReportEndTime()) ? old.getReportEndTime() : now);
        }
        // reportDate 需要跟着reportTime走。兼容旧的处理有上报reportDate
        if (entity.getReportDate() == null) {
            entity.setReportDate(dictService.getRecordDate(entity.getReportTime()));
        }
        WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(entity.getWorkOrder());
        //兼容除产线报工外的小程序及接口调用
        /*if (CollectionUtils.isEmpty(entity.getReportDayCountList())) {
            entity.setReportDayCountList(reportDayCountService.getReportDayCountEntities(workOrder, entity.getId()));
        }*/
        // 如果为批次管理物料，且生产批次配置为必填，则必填
        workOrderBatchJudge(entity.getBatch(), workOrder.getMaterialCode());

        //是否上报了产量
        boolean updateFinishCount = entity.getFinishCount() != null;
        //是否上报了不合格数
        boolean updateUnqualified = entity.getUnqualified() != null;

        //更新report_line表
        updateReportLine(entity, now, updateFinishCount, updateUnqualified, workOrder);
        //工装
        setProcessAssembly(entity.getProcessAssemblyList(), entity.getId());
        /*if (updateFinishCount) {
            //计算每日报工数
            reportDayCountService.saveOrUpdateReportDayCount(entity.getReportDayCountList(), now, entity.getId(), entity.getFinishCount());
        }*/

        //查询该工单所有上报记录
        List<ReportLineEntity> reports = getByWorkOrder(entity.getWorkOrder());
        //更新工单有效工时
        updateWorkOrderEffectiveHours(entity.getEffectiveHours(), workOrder, reports);
        updateAllWorkOrderDayCount(workOrder, reports, updateFinishCount, updateUnqualified);

        //修改时间
        updateOutPut(entity.getReportDate());
        if (entity.getReportDate().getTime() != old.getReportDate().getTime()) {
            updateOutPut(old.getReportDate());
        }
        //更新工单的相关记录
        WorkOrderEntity finalWorkOrder = updateRelative(reports, updateFinishCount, updateUnqualified);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
            @Override
            public void afterCommit() {
                taskExecutor.execute(() -> {
                    // 更新订单的进度
                    if (entity.getInner()) {
                        updateOrderProgress(finalWorkOrder);
                    }
                    // 发送报工事件消息
                    messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_RECORD_TOPIC, KafkaMessageTypeEnum.REPORT_LINE_UPDATE);
                    // 给任务中心推送报工消息
                    WorkOrderTaskDTO taskDTO = WorkOrderTaskDTO.builder()
                            .workOrderNumber(finalWorkOrder.getWorkOrderNumber())
                            .reporter(entity.getUserName())
                            .log(entity.getUserName() + "进行了报工")
                            .relateType(TaskRelationTypeEnum.WORK_ORDER_REPORT.getTypeCode())
                            .relateId(String.valueOf(entity.getId()))
                            .build();
                    workOrderExtendService.pushToTask(true, taskDTO);
                    messagePushToKafkaService.pushNewMessage(taskDTO, Constants.KAFKA_VALUE_CHAIN_TOPIC, KafkaMessageTypeEnum.REPORT_LINE_UPDATE);
                    // 更新人员计时计件
                    staffPieceWorkTimeService.updateStaffTimingPiece(entity, finalWorkOrder.getWorkOrderNumber(), null);
                    // 刷新关联批次的生产数量和不良数量
                    dealBarCode(entity.getBatch(), finalWorkOrder, reports);
                    if (!Objects.equals(old.getBatch(), entity.getBatch())) {
                        dealBarCode(old.getBatch(), finalWorkOrder, reports);
                    }
                    // 不良通知
                    recordWorkOrderUnqualifiedService.defectNotice(finalWorkOrder);
                    // 增加生产基本单元产量记录表
                    workOrderBasicUnitCountService.addRecord(finalWorkOrder, entity.getProductionBasicUnitId(), true);
                    if (!Objects.equals(entity.getProductionBasicUnitId(), old.getProductionBasicUnitId())) {
                        workOrderBasicUnitCountService.addRecord(finalWorkOrder, old.getProductionBasicUnitId(), true);
                    }
                    // 关联资源的产量记录表
                    if (entity.getRelevanceUnitId() != null) {
                        workOrderBasicUnitCountService.addRecord(finalWorkOrder, entity.getRelevanceUnitId(), false);
                        if (!Objects.equals(entity.getRelevanceUnitId(), old.getRelevanceUnitId())) {
                            workOrderBasicUnitCountService.addRecord(finalWorkOrder, old.getRelevanceUnitId(), false);
                        }
                    }
                });
            }
        });
    }

    private List<ReportLineEntity> getByWorkOrder(String workOrderNumbers) {
        List<String> workOrderNumberList = Arrays.asList(workOrderNumbers.split(Constant.SEP));
        QueryWrapper<ReportLineEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().in(ReportLineEntity::getWorkOrder, workOrderNumberList);
        //自动报工不计入工单，则只查出手动报工
        if (businessConfigValueService.getValueByRedis(ConfigConstant.AUTO_REPORT_COUNT_FINISH).equals(Constant.FALSES)) {
            queryWrapper.lambda().eq(ReportLineEntity::getType, ReportLineTypeEnum.REPORT);
        }
        return reportLineMapper.selectList(queryWrapper);
    }


    /**
     * 刷新产线OEE
     */
    private void refreshLineOee(Date reportDate, List<ProductionLineEntity> lineEntities, Map<Integer, Integer> map) {
        Date end;
        Date beginTime = dictService.getBeginTimeByReportDate(reportDate);
        // 如果时间为当天，则取当前时间
        if (reportDate.getTime() == dictService.getRecordDate(reportDate).getTime()) {
            // 刷新变更前后的那一天产线OEE
            end = new Date();
        } else {
            // 加一天&&减一秒，目的是获取历史当天首班最早开始时间
            Date date = DateUtil.addDate(beginTime, 1);
            end = DateUtil.addSec(date, -1);
        }
        List<LineOeeDTO> lineOee = commonService.getLineOee(lineEntities, end);
        commonService.updateOee(lineOee, beginTime, end, map);
    }

    private void updateReportLine(ReportLineEntity entity, Date now, boolean updateFinishCount, boolean updateUnqualified, WorkOrderEntity workOrder) {
        // 旧的，克隆一份
        ReportLineEntity old = BeanUtil.copyProperties(reportLineMapper.selectById(entity.getId()), ReportLineEntity.class);
        ShiftEntity shiftEntity = shiftMapper.selectById(entity.getShiftId());
        entity.setShiftType(shiftEntity == null ? null : shiftEntity.getShiftType());
        String reporter = StringUtils.isBlank(entity.getUserName()) ? null : sysUserService.lambdaQuery().eq(SysUserEntity::getUsername, entity.getUserName()).one().getNickname();
        String operatorNames = null;
        if (StringUtils.isNotBlank(entity.getOperator())) {
            List<String> userNames = Arrays.stream(entity.getOperator().split(Constant.SEP)).collect(Collectors.toList());
            List<String> operatorNameList = new ArrayList<>();
            for (String userName : userNames) {
                String operator = StringUtils.isBlank(entity.getOperator()) ? null : sysUserService.lambdaQuery().eq(SysUserEntity::getUsername, userName).one().getNickname();
                operatorNameList.add(operator);
            }
            operatorNames = String.join(Constant.SEP, operatorNameList);
        }
        setSupplier(entity);
        entity.setUserNickname(reporter);
        entity.setOperatorName(operatorNames);
        // 一些基础数据，不会变的，兼容前端少传
        WorkCenterEntity workCenter = workCenterService.getByIdCache(workOrder.getWorkCenterId());
        buildWorkCenterData(entity, workCenter);
        entity.setType(ReportType.REPORT.getType());
        entity.setUserName(userAuthenService.getUsername());
        entity.setUserName(Optional.ofNullable(userAuthenService.getUserInfo()).map(MyAuthenticationUserDetail::getNickname).orElse(null));
        setRelevanceResource(entity);
        checkSKuAndBarcode(entity, workOrder);
        WorkOrderFinishCountIncludeDefectConfDTO config = getWorkOrderFinishCountIncludeDefectConf();

        LambdaUpdateWrapper<ReportLineEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ReportLineEntity::getId, entity.getId());
        updateWrapper.set(ReportLineEntity::getAutoCount, entity.getAutoCount());
        updateWrapper.set(ReportLineEntity::getFinishCount, entity.getFinishCount());
        updateWrapper.set(ReportLineEntity::getUnqualified, entity.getUnqualified());
        updateWrapper.set(ReportLineEntity::getEffectiveHours, entity.getEffectiveHours());
        updateWrapper.set(ReportLineEntity::getShiftType, entity.getShiftType());
        updateWrapper.set(ReportLineEntity::getShiftId, entity.getShiftId());
        updateWrapper.set(ReportLineEntity::getUserName, entity.getUserName());
        updateWrapper.set(ReportLineEntity::getUserNickname, entity.getUserNickname());
        updateWrapper.set(ReportLineEntity::getOperator, entity.getOperator());
        updateWrapper.set(ReportLineEntity::getOperatorName, entity.getOperatorName());
        updateWrapper.set(StringUtils.isNotBlank(entity.getType()), ReportLineEntity::getType, entity.getType());
        updateWrapper.set(ReportLineEntity::getBatch, entity.getBatch());
        updateWrapper.set(ReportLineEntity::getReportDate, entity.getReportDate());
        updateWrapper.set(ReportLineEntity::getReportTime, entity.getReportTime());
        updateWrapper.set(ReportLineEntity::getUpdateTime, now);
        updateWrapper.set(ReportLineEntity::getResourceLineId, entity.getResourceLineId());
        updateWrapper.set(ReportLineEntity::getResourceLineCode, entity.getResourceLineCode());
        updateWrapper.set(ReportLineEntity::getResourceLineName, entity.getResourceLineName());
        updateWrapper.set(ReportLineEntity::getResourceTeamId, entity.getResourceTeamId());
        updateWrapper.set(ReportLineEntity::getResourceTeamCode, entity.getResourceTeamCode());
        updateWrapper.set(ReportLineEntity::getResourceTeamName, entity.getResourceTeamName());
        updateWrapper.set(ReportLineEntity::getResourceDeviceId, entity.getResourceDeviceId());
        updateWrapper.set(ReportLineEntity::getResourceDeviceCode, entity.getResourceDeviceCode());
        updateWrapper.set(ReportLineEntity::getResourceDeviceName, entity.getResourceDeviceName());
        updateWrapper.set(ReportLineEntity::getIsIncludeDefect, config.getIsInclude());
        updateWrapper.set(ReportLineEntity::getUpdateTime, now);
        updateWrapper.set(entity.getCreateTime() != null, ReportLineEntity::getUpdateTime, entity.getCreateTime());
        updateWrapper.set(ReportLineEntity::getDefectDesc, entity.getDefectDesc());
        updateWrapper.set(ReportLineEntity::getSupplierCode, entity.getSupplierCode());
        // 更新生产基本单元
        if (WorkCenterTypeEnum.LINE.getCode().equals(old.getWorkCenterType())) {
            if (!Objects.equals(entity.getLineId(), old.getLineId())) {
                List<WorkOrderBasicUnitRelationEntity> relations = workOrderBasicUnitRelationService.getLineRelations(old.getWorkOrder(), null);
                if (CollectionUtils.isEmpty((relations))) {
                    throw new ResponseException(RespCodeEnum.WORK_ORDER_NO_HAS_PRODUCING_BASIC_UNIT);
                }
                Map<Integer, WorkOrderBasicUnitRelationEntity> idMap = relations.stream().collect(Collectors.toMap(WorkOrderBasicUnitRelationEntity::getProductionBasicUnitId, Function.identity()));
                WorkOrderBasicUnitRelationEntity relation = idMap.get(entity.getLineId());
                // 有则校验
                if (relation == null) {
                    throw new ResponseException(RespCodeEnum.WORK_ORDER_NO_MAPPING_PRODUCING_BASIC_UNIT);
                }
                updateWrapper.set(ReportLineEntity::getLineId, relation.getProductionBasicUnitId());
                updateWrapper.set(ReportLineEntity::getLineName, relation.getProductionBasicUnitName());
            }
        } else if (WorkCenterTypeEnum.DEVICE.getCode().equals(old.getWorkCenterType())) {
            if (!Objects.equals(entity.getDeviceId(), old.getDeviceId())) {
                List<WorkOrderBasicUnitRelationEntity> relations = workOrderBasicUnitRelationService.getDeviceRelations(old.getWorkOrder(), null);
                if (CollectionUtils.isEmpty((relations))) {
                    throw new ResponseException(RespCodeEnum.WORK_ORDER_NO_HAS_PRODUCING_BASIC_UNIT);
                }
                Map<Integer, WorkOrderBasicUnitRelationEntity> idMap = relations.stream().collect(Collectors.toMap(WorkOrderBasicUnitRelationEntity::getProductionBasicUnitId, Function.identity()));
                WorkOrderBasicUnitRelationEntity relation = idMap.get(entity.getDeviceId());
                // 有则校验
                if (relation == null) {
                    throw new ResponseException(RespCodeEnum.WORK_ORDER_NO_MAPPING_PRODUCING_BASIC_UNIT);
                }
                updateWrapper.set(ReportLineEntity::getDeviceId, relation.getProductionBasicUnitId());
                updateWrapper.set(ReportLineEntity::getDeviceName, relation.getProductionBasicUnitName());
            }
        } else if (WorkCenterTypeEnum.TEAM.getCode().equals(old.getWorkCenterType())) {
            if (!Objects.equals(entity.getTeamId(), old.getTeamId())) {
                List<WorkOrderBasicUnitRelationEntity> relations = workOrderBasicUnitRelationService.getTeamRelations(old.getWorkOrder(), null);
                if (CollectionUtils.isEmpty((relations))) {
                    throw new ResponseException(RespCodeEnum.WORK_ORDER_NO_HAS_PRODUCING_BASIC_UNIT);
                }
                Map<Integer, WorkOrderBasicUnitRelationEntity> idMap = relations.stream().collect(Collectors.toMap(WorkOrderBasicUnitRelationEntity::getProductionBasicUnitId, Function.identity()));
                WorkOrderBasicUnitRelationEntity relation = idMap.get(entity.getTeamId());
                // 有则校验
                if (relation == null) {
                    throw new ResponseException(RespCodeEnum.WORK_ORDER_NO_MAPPING_PRODUCING_BASIC_UNIT);
                }
                updateWrapper.set(ReportLineEntity::getTeamId, relation.getProductionBasicUnitId());
                updateWrapper.set(ReportLineEntity::getTeamName, relation.getProductionBasicUnitName());
            }
        }
        reportLineMapper.update(entity, updateWrapper);


        //如果上报完成数不为空且是最后一条记录

        //如果更新的是最后一条，则需要更新计数器的记录时间
        LambdaQueryWrapper<ReportLineEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReportLineEntity::getWorkOrder, entity.getWorkOrder())
                .eq(ReportLineEntity::getType, ReportType.REPORT.getType())
                .orderByDesc(ReportLineEntity::getCreateTime)
                .orderByDesc(ReportLineEntity::getId)
                .last("limit 1");
        ReportLineEntity lastReport = reportLineMapper.selectOne(wrapper);

        boolean autoClean = Boolean.parseBoolean(businessConfigValueService.getValueByRedis(ConfigConstant.REPORT_CLEAN_AUTO_COUNT));

        //判断是否为在该工单最后一条报工记录
        boolean isUpdateLastReport = lastReport != null && lastReport.getId().equals(entity.getId());

        if (autoClean && updateFinishCount && isUpdateLastReport) {
            resetAutoCount(entity, now, workOrder.getWorkCenterType(), true);
        }
        if (autoClean && updateUnqualified && isUpdateLastReport) {
            resetAutoCount(entity, now, workOrder.getWorkCenterType(), false);
        }

        //查询原来的不良图片
        LambdaQueryWrapper<UnqualifiedImgEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UnqualifiedImgEntity::getReportId, entity.getId());
        List<UnqualifiedImgEntity> unqualifiedImgEntities = unqualifiedImgMapper.selectList(queryWrapper);
        for (UnqualifiedImgEntity unqualifiedImgEntity : unqualifiedImgEntities) {
            uploadService.referencedFile(unqualifiedImgEntity.getUrl());
            //删除不良图片表对应的记录
            unqualifiedImgMapper.deleteById(unqualifiedImgEntity.getId());
        }
        //插入新不良图片到新表
        String[] picUrls = entity.getPicUrls();
        if (picUrls != null && picUrls.length > 0) {
            for (String picUrl : picUrls) {
                UnqualifiedImgEntity imgEntity = UnqualifiedImgEntity.builder().reportId(entity.getId()).url(picUrl).build();
                unqualifiedImgMapper.insert(imgEntity);
                uploadService.markUploadFile(picUrl, imgEntity);
            }
        }
//        applicationContext.publishEvent(new ReportLineUpdateEvent(this, old, entity));
    }

    /**
     * 如果开启 `完成数是否包含不良`的业务配置，在计算完成数时需要扣除当前上报的不良数
     */
    @Override
    public double getFinishCount(List<ReportLineEntity> reports, Double coefficient) {
        WorkOrderFinishCountIncludeDefectConfDTO config = getWorkOrderFinishCountIncludeDefectConf();
        double calCoefficient = Optional.ofNullable(coefficient).orElse(1d);
        return reports.stream().filter(e -> e.getFinishCount() != null).mapToDouble(e -> {
            double curFinish = e.getFinishCount() * calCoefficient;
            if (Boolean.TRUE.equals(config.getIsInclude())) {
                double curUnqualified = Optional.ofNullable(e.getUnqualified()).orElse(0d);
                // 本次完成数 = 上报完成数 - 上报不良数, 且不能为负数
                return Math.max(MathUtil.sub(curFinish, curUnqualified), 0d);
            }
            return curFinish;
        }).sum();
    }

    private double getUnqualified(List<ReportLineEntity> reports) {
        return reports.stream().filter(o -> o.getUnqualified() != null).mapToDouble(ReportLineEntity::getUnqualified).sum();
    }

    /**
     * 自动清零
     *
     * @param entity
     * @param now
     * @param workCenterType
     * @param updateFinish   true清除完成数，false清除不合格数
     */
    private void resetAutoCount(ReportLineEntity entity, Date now, String workCenterType, Boolean updateFinish) {
        //更新最新的一条报工记录则自动计数清零
        LambdaUpdateWrapper<ReportLineEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ReportLineEntity::getWorkOrder, entity.getWorkOrder())
                .eq(ReportLineEntity::getType, ReportType.AUTO.getType());
        ReportLineEntity build;
        if (updateFinish) {
            build = ReportLineEntity.builder().finishCount(0.0).updateTime(now).build();
        } else {
            build = ReportLineEntity.builder().unqualified(0.0).updateTime(now).build();
        }

        if (WorkCenterTypeEnum.LINE.getCode().equals(workCenterType)) {
            wrapper.eq(ReportLineEntity::getLineId, entity.getLineId());
        } else if (WorkCenterTypeEnum.DEVICE.getCode().equals(workCenterType)) {
            wrapper.eq(ReportLineEntity::getDeviceId, entity.getDeviceId());
        } else {
            wrapper.eq(ReportLineEntity::getTeamId, entity.getTeamId());
        }
        reportLineMapper.update(build, wrapper);
    }

    private void updateOutPut(Date recordDate) {
        //更新dfs_output
        List<Double> result = getReportCountByDate(recordDate);
        RecordOutputEntity output = RecordOutputEntity.builder()
                .completed(result.get(0))
                .time(recordDate)
                .build();
        recordOutputService.insertRecordOutPut(output);
    }

    /**
     * 更新工单的相关记录
     *
     * @param list
     */
    private WorkOrderEntity updateRelative(List<ReportLineEntity> list, boolean updateFinishCount, boolean updateUnqualified) {
        WorkOrderEntity workOrder = workOrderService.getWorkOrderByNumber(list.get(0).getWorkOrder());
        double count = 0.0;
        double unqualified = 0.0;
        if (CollectionUtils.isNotEmpty(list)) {
            count = getFinishCount(list, workOrder.getCoefficient());
            unqualified = getUnqualified(list);
        }
        //更新工单
        updateWorkOrder(workOrder, updateFinishCount, updateUnqualified, count, unqualified);

        workOrder = workOrderService.getSimpleWorkOrderByNumber(list.get(0).getWorkOrder());
        return workOrder;
    }

    /**
     * 更新订单的进度
     */
    @Override
    public void updateOrderProgress(WorkOrderEntity workOrder) {
        if (StringUtils.isBlank(workOrder.getProductOrderNumber())) {
            return;
        }
        DataxProductOrderEntity productOrder = dataxProductOrderService.lambdaQuery().eq(DataxProductOrderEntity::getProductOrderNumber, workOrder.getProductOrderNumber()).last("limit 1").one();
        //更新订单的进度
        if (productOrder != null) {
            messagePushToKafkaService.pushNewMessage(productOrder, Constants.KAFKA_VALUE_CHAIN_TOPIC, AmsEventTypeEnum.PRODUCT_ORDER_PROCESS_CAL);
        }
    }

    /**
     * @param workOrderNumber
     * @param dto
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void dealReportCountRecord(String workOrderNumber, ReportDTO dto) {
        Integer action = dto.getAction();
        Date time = dto.getTime();
        Date now = new Date();
/*        if (time != null && time.after(now) && dto.getFakerTime() == null) {
            throw new ResponseException(RespCodeEnum.DFS_INVEST_TIME_LATER_THAN_CURRENT_TIME);
        }*/

        WorkOrderEntity entity = workOrderService.getWorkOrderByNumber(workOrderNumber);
        entity.setState(getWorkOrderStateByAction(action));
        // 判断投产时是否选择了基本生产单元
        if (WorkOrderStateEnum.INVESTMENT.getCode().equals(entity.getState())) {
            if (CollectionUtils.isNotEmpty(dto.getProductBasicUnitIds())) {
                WorkOrderExtendService workOrderExtendService = SpringUtil.getBean(WorkOrderExtendService.class);
                workOrderExtendService.changeWorkOrderInvestProductBasicUnit(WorkOrderProductBasicUnitChangeDTO.builder()
                        .workOrderNumber(workOrderNumber)
                        .productBasicUnitIds(dto.getProductBasicUnitIds())
                        .build());
                // 因为上述方法刷新的生产基本单元，这里需要重新赋值
                entity = workOrderService.getWorkOrderByNumber(workOrderNumber);
                entity.setState(WorkOrderStateEnum.INVESTMENT.getCode());
            }
            //第一次投产需要设置投产时间和产线
            entity.setOldInvestTime(now);
            Date changeTime = time == null ? now : time;
            entity.setActualStartDate(entity.getActualStartDate() != null ? entity.getActualStartDate() : changeTime);
            entity.setIsChangeInvestTime(time != null);
        }
        entity.setIsAutoReport(dto.getIsAutoReport());
        // 如果工单挂起/完成，则需要将工单目前正在投产的生产基本单元置为挂起
        if (WorkOrderStateEnum.HANG_UP.getCode().equals(entity.getState()) || WorkOrderStateEnum.FINISHED.getCode().equals(entity.getState())) {
            WorkOrderExtendService workOrderExtendService = SpringUtil.getBean(WorkOrderExtendService.class);
            workOrderExtendService.dealProductBasicUnitRecordWhenHangupWorkOrder(workOrderNumber);
        }

        //更新工单状态
        if (entity.getState().equals(WorkOrderStateEnum.FINISHED.getCode())) {
            entity.setActualEndDate(new Date());
        }
        // 获取工序工艺
        entity.setCraftProcedureEntities(workOrderProcedureRelationService.getCraftProcedureListByWorkOrderNumber(entity.getWorkOrderNumber()));
        entity.setFakerTime(dto.getFakerTime());
        // 避免刷新工单关联关系表
        workOrderService.updateByWorkId(WorkOrderSmartUpdateDTO.builder()
                .workOrder(entity)
                .username(dto.getUsername())
                .isUpdateProductBasicUnitRelation(false)
                .build());
    }

    @Override
    public void insertAutoRecord(WorkOrderEntity entity, Date now) {
        //投产时插入自动报工记录，仅工作中心为产线时插入，其余情况由数采上数据再插入
        if (!entity.getState().equals(WorkOrderStateEnum.INVESTMENT.getCode())) {
            return;
        }
        if (WorkCenterTypeEnum.LINE.getCode().equals(entity.getWorkCenterType())) {
            LambdaQueryWrapper<ReportLineEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ReportLineEntity::getWorkOrder, entity.getWorkOrderNumber())
                    .eq(ReportLineEntity::getType, ReportType.AUTO.getType());
            //如果该产线没有自动报工记录，则插入一条
            if (reportLineMapper.selectCount(wrapper) == 0) {
                reportLineMapper.insert(
                        ReportLineEntity.builder()
                                .type(ReportType.AUTO.getType())
                                .lineId(entity.getLineId())
                                .workOrder(entity.getWorkOrderNumber())
                                .finishCount(0.0)
                                .reportDate(dictService.getRecordDate(now))
                                .reportTime(now)
                                .createTime(now)
                                .updateTime(now)
                                .build()
                );
            }
        }

    }

    private ReportLineEntity dealReportLineReport(ReportLineEntity reportLineEntity, boolean updateFinishCount, boolean updateUnqualified, String workCenterType, Date now) {
        WorkOrderFinishCountIncludeDefectConfDTO config = getWorkOrderFinishCountIncludeDefectConf();
        //插入记录
        reportLineEntity.setId(null);
        reportLineEntity.setIsIncludeDefect(config.getIsInclude());
        reportLineMapper.insert(reportLineEntity);
        //插入不良图片表
        String[] picUrls = reportLineEntity.getPicUrls();
        if (picUrls != null) {
            for (String picUrl : picUrls) {
                UnqualifiedImgEntity imgEntity = UnqualifiedImgEntity.builder().reportId(reportLineEntity.getId()).url(picUrl).build();
                unqualifiedImgMapper.insert(imgEntity);
                //调用uploadInterface.markUploadFile
                uploadService.markUploadFile(picUrl, imgEntity);
            }
        }

        boolean autoClean = Boolean.parseBoolean(businessConfigValueService.getValueByRedis(ConfigConstant.REPORT_CLEAN_AUTO_COUNT));
        //报了产量且配置需要清除时才清零
        if (updateFinishCount && autoClean) {
            //自动报工记录清零
            resetAutoCount(reportLineEntity, now, workCenterType, true);
        }
        if (updateUnqualified && autoClean) {
            //自动报工记录清零
            resetAutoCount(reportLineEntity, now, workCenterType, false);
        }
//        applicationContext.publishEvent(new ReportLineUpdateEvent(this, null, reportLineEntity));
        return reportLineEntity;
    }


    @Override
    public Page<ReportLineEntity> selectStoreHistory(String workOrder, String batch, Integer shiftId, Long startDate, Long endDate, Integer current, Integer size) {
        LambdaQueryWrapper<ReportLineEntity> countWrapper = new LambdaQueryWrapper<>();
        countWrapper.eq(ReportLineEntity::getWorkOrder, workOrder)
                .eq(ReportLineEntity::getType, ReportType.REPORT)
                .orderByDesc(ReportLineEntity::getCreateTime)
                .orderByDesc(ReportLineEntity::getId);
        WrapperUtil.eq(countWrapper, ReportLineEntity::getShiftId, shiftId);
        WrapperUtil.like(countWrapper, ReportLineEntity::getBatch, batch);
        if (startDate != null && endDate != null) {
            countWrapper.between(ReportLineEntity::getReportDate, new Date(startDate), new Date(endDate));
        }
        Page<ReportLineEntity> page;
        if (current == null || size == null) {
            //pad查询最近一个月记录
            List<ReportLineEntity> list = reportLineMapper.selectList(countWrapper);
            // 设置入库状态
            for (ReportLineEntity reportLineEntity : list) {
                reportLineEntity.setStoreStateName(StoreStateEnum.getNameByCode(reportLineEntity.getStoreState()));
            }
            page = new Page<>(1, list.size(), list.size());
            page.setRecords(list);
        } else {
            page = reportLineMapper.selectPage(new Page<>(current, size), countWrapper);
        }
        return page;
    }

    private Integer getWorkOrderStateByAction(Integer action) {
        Integer state = null;
        if (action.equals(Constant.START)) {
            state = WorkOrderStateEnum.INVESTMENT.getCode();
        }
        if (action.equals(Constant.END)) {
            state = WorkOrderStateEnum.FINISHED.getCode();
        }
        if (action.equals(Constant.PAUSE)) {
            state = WorkOrderStateEnum.HANG_UP.getCode();
        }
        return state;
    }

    private List<Double> getReportCountByDate(Date recordDate) {
        double sumFinishCount = 0;
        double sumUnqualifiedCount = 0;
        LambdaQueryWrapper<ReportLineEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReportLineEntity::getReportDate, recordDate);
        List<ReportLineEntity> list = reportLineMapper.selectList(wrapper);
        if (CollectionUtils.isNotEmpty(list)) {
            sumFinishCount = list.stream().filter(o -> o.getFinishCount() != null).mapToDouble(ReportLineEntity::getFinishCount).sum();
            sumUnqualifiedCount = list.stream().filter(o -> o.getUnqualified() != null).mapToDouble(ReportLineEntity::getUnqualified).sum();
        }
        List<Double> result = new ArrayList<>();
        result.add(sumFinishCount);
        result.add(sumUnqualifiedCount);
        return result;
    }


    @Override
    public AllCountDTO getCountSum() {
        AllCountDTO allCountDTO = new AllCountDTO();
        String dateStr = DateUtil.dateStr(new Date());
        // 当天完成数汇总
        double daySum = getDaySum(dateStr);
        allCountDTO.setDaySumCount(daySum);
        // 当月完成数汇总
        LambdaQueryWrapper<RecordWorkOrderDayCountEntity> monthQW = new LambdaQueryWrapper<>();
        double monthSum = getMonthSum(dateStr, monthQW);
        allCountDTO.setMonthSumCount(monthSum);
        // 当月完成平均数汇总
        double monthAvg;
        long finishCount = recordWorkOrderDayCountService.count(monthQW);
        if (finishCount != 0) {
            monthAvg = monthSum / finishCount;
        } else {
            monthAvg = 0.0;
        }
        allCountDTO.setMonthAvgCount((double) Math.round(monthAvg));
        return allCountDTO;
    }

    /**
     * 当月完成数汇总
     *
     * @param dateStr
     * @param monthQW
     * @return
     */
    private double getMonthSum(String dateStr, LambdaQueryWrapper<RecordWorkOrderDayCountEntity> monthQW) {
        monthQW.like(RecordWorkOrderDayCountEntity::getTime, dateStr.substring(0, dateStr.length() - 3));
        List<RecordWorkOrderDayCountEntity> monthList = recordWorkOrderDayCountService.list(monthQW);
        return monthList.stream().filter(o -> o.getCount() != null)
                .mapToDouble(RecordWorkOrderDayCountEntity::getCount).sum();
    }

    /**
     * 当天完成数汇总
     *
     * @param dateStr
     * @return
     */
    private double getDaySum(String dateStr) {
        LambdaQueryWrapper<RecordWorkOrderDayCountEntity> dayQW = new LambdaQueryWrapper<>();
        dayQW.like(RecordWorkOrderDayCountEntity::getTime, dateStr);
        List<RecordWorkOrderDayCountEntity> dayList = recordWorkOrderDayCountService.list(dayQW);
        return dayList.stream().filter(RecordWorkOrderDayCountEntity -> RecordWorkOrderDayCountEntity.getCount() != null)
                .mapToDouble(RecordWorkOrderDayCountEntity::getCount).sum();
    }

    @Override
    public GridCountDTO getGridCountSum(Integer gid) {
        GridCountDTO gridCountDTO = new GridCountDTO();
        String dateStr = DateUtil.dateStr(new Date());
        List<Integer> lineIds = getLineIds(gid);
        // 设置某车间所有产线下的当天产量总数
        LambdaQueryWrapper<RecordWorkOrderLineDayCountEntity> dayQW = new LambdaQueryWrapper<>();
        dayQW.like(RecordWorkOrderLineDayCountEntity::getTime, dateStr);
        dayQW.in(RecordWorkOrderLineDayCountEntity::getLineId, lineIds);
        List<RecordWorkOrderLineDayCountEntity> reportCountList = recordWorkOrderLineDayCountService.list(dayQW);
        double daySum = reportCountList.stream().filter(entity -> entity.getCount() != null)
                .mapToDouble(RecordWorkOrderLineDayCountEntity::getCount).sum();
        // 设置某车间下所有产线下的当月产量总数
        LambdaQueryWrapper<RecordWorkOrderLineDayCountEntity> monthQW = new LambdaQueryWrapper<>();
        monthQW.like(RecordWorkOrderLineDayCountEntity::getTime, dateStr.substring(0, dateStr.length() - 3));
        monthQW.in(RecordWorkOrderLineDayCountEntity::getLineId, lineIds);
        List<RecordWorkOrderLineDayCountEntity> monthCountList = recordWorkOrderLineDayCountService.list(monthQW);
        double LineMonthSum = monthCountList.stream().filter(entity -> entity.getCount() != null)
                .mapToDouble(RecordWorkOrderLineDayCountEntity::getCount).sum();
        // 设置某车间下所有产线下的当月产量平均数
        double monthAvg;
        long finishCount = recordWorkOrderLineDayCountService.count(monthQW);
        if (finishCount != 0) {
            monthAvg = LineMonthSum / finishCount;
        } else {
            monthAvg = 0;
        }
        //设置某车间下所有产线下 近七天每日产量汇总Map
        LinkedHashMap<String, Double> dayMap = new LinkedHashMap<>();
        // 获取七天结果
        for (int i = -6; i <= 0; i++) {
            Date date = DateUtil.addDate(DateUtil.parse(dateStr, DateUtil.DATE_FORMAT), i);
            List<RecordWorkOrderDayCountEntity> list = recordWorkOrderLineDayCountService.getByDateAndLineIds(date, lineIds);
            // 按日期分组求和
            Map<Date, Double> map = list.stream()
                    .filter(RecordWorkOrderDayCountEntity -> RecordWorkOrderDayCountEntity.getCount() != null)
                    .filter(RecordWorkOrderDayCountEntity -> RecordWorkOrderDayCountEntity.getTime() != null)
                    .collect(Collectors.groupingBy(RecordWorkOrderDayCountEntity::getTime, Collectors.summingDouble(RecordWorkOrderDayCountEntity::getCount)));
            dayMap.put(DateUtil.dateStr(date), map.get(date));
        }

        gridCountDTO.setDaySumCount(daySum);
        gridCountDTO.setMonthSumCount(LineMonthSum);
        gridCountDTO.setMonthAvgCount((double) Math.round(monthAvg));
        gridCountDTO.setDayMap(dayMap);
        return gridCountDTO;
    }

    @Override
    public LinkedHashMap<String, LinkedHashMap<String, Double>> getLineCountSum(Integer gid) {
        List<Integer> lineIds = getLineIds(gid);
        // 设置某车间下各个产线 近30天每日产量汇总Map
        LinkedHashMap<String, LinkedHashMap<String, Double>> dayMap = new LinkedHashMap<>();
        String dateStr = DateUtil.dateStr(new Date());

        // 获取30天结果
        for (int i = -29; i <= 0; i++) {
            Date date = DateUtil.addDate(DateUtil.parse(dateStr, DateUtil.DATE_FORMAT), i);
            List<RecordWorkOrderDayCountEntity> list = recordWorkOrderLineDayCountService.getByDateAndLineIds(date, lineIds);

            // 按日期分组 获取外层map
            Map<Date, List<RecordWorkOrderDayCountEntity>> reportDateMap = list.stream()
                    .filter(RecordWorkOrderDayCountEntity -> RecordWorkOrderDayCountEntity.getCount() != null)
                    .filter(RecordWorkOrderDayCountEntity -> RecordWorkOrderDayCountEntity.getTime() != null)
                    .collect(Collectors.groupingBy(RecordWorkOrderDayCountEntity::getTime, Collectors.toList()));
            for (Map.Entry<Date, List<RecordWorkOrderDayCountEntity>> dateListEntry : reportDateMap.entrySet()) {
                // 对产线分组 获取内层map
                LinkedHashMap<String, Double> innerMap = new LinkedHashMap<>();
                Map<Integer, Double> lineIdMap = dateListEntry.getValue().stream().collect(Collectors.groupingBy(RecordWorkOrderDayCountEntity::getLineId,
                        Collectors.summingDouble(RecordWorkOrderDayCountEntity::getCount)));
                for (Map.Entry<Integer, Double> sumEntry : lineIdMap.entrySet()) {
                    // 根据产线id获取产线名称
                    ProductionLineService productionLineService = SpringUtil.getBean(ProductionLineService.class);
                    LambdaQueryWrapper<ProductionLineEntity> queryWrapper = new LambdaQueryWrapper<>();
                    queryWrapper.eq(ProductionLineEntity::getProductionLineId, sumEntry.getKey());
                    ProductionLineEntity lineEntity = productionLineService.getOne(queryWrapper);
                    if (lineEntity != null) {
                        if (sumEntry.getValue() == null) {
                            innerMap.put(lineEntity.getName(), 0.0);
                        } else {
                            innerMap.put(lineEntity.getName(), sumEntry.getValue());
                        }
                    }
                }
                dayMap.put(DateUtil.dateStr(date), innerMap);
            }
        }

        // 对map中的key进行倒序排序
        Object[] key = dayMap.keySet().toArray();
        Arrays.sort(key, Collections.reverseOrder());
        LinkedHashMap<String, LinkedHashMap<String, Double>> collect = new LinkedHashMap<>();
        for (Object o : key) {
            collect.put(String.valueOf(o), dayMap.get(o));
        }
        return collect;
    }

    @Override
    public Map<Integer, String> getGridList() {
        LinkedHashMap<Integer, String> map = new LinkedHashMap<>();
        List<GridEntity> gridEntities = gridService.list();
        if (CollectionUtils.isEmpty(gridEntities)) {
            return new HashMap<>();
        }
        Map<Integer, List<GridEntity>> collect = gridEntities.stream().collect(Collectors.groupingBy(GridEntity::getGid));
        for (Map.Entry<Integer, List<GridEntity>> integerListEntry : collect.entrySet()) {
            String gridName = integerListEntry.getValue().stream().map(GridEntity::getGname).collect(Collectors.toList()).toString();
            map.put(integerListEntry.getKey(), gridName.substring(1, gridName.length() - 1));
        }
        // 对map中的key进行排序 并返回
        return map.entrySet().stream().sorted(Map.Entry.comparingByKey())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (clashKey1, clashKey2) -> clashKey1, LinkedHashMap::new));
    }

    private List<Integer> getLineIds(Integer gid) {
        // 根据车间id获取所有产线id
        LambdaQueryWrapper<ProductionLineEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ProductionLineEntity::getGid, gid);
        ProductionLineService productionLineService = SpringUtil.getBean(ProductionLineService.class);
        List<ProductionLineEntity> lineList = productionLineService.list(queryWrapper);
        if (CollectionUtils.isEmpty(lineList)) {
            throw new ResponseException(RespCodeEnum.GRID_DATA_NOT_FIND);
        }
        return lineList.stream().map(ProductionLineEntity::getProductionLineId).collect(Collectors.toList());
    }

    @Override
    public LineOccupyDTO confirmReportAction(Integer lineId) {
        ProductionLineService productionLineService = SpringUtil.getBean(ProductionLineService.class);
        ProductionLineEntity productionLineEntity = productionLineService.getById(lineId);
        if (productionLineEntity == null) {
            throw new ResponseException(RespCodeEnum.LINE_NOT_FOUND);
        }
        Set<Integer> otherLineId = commonService.getOtherLineId(lineId);
        List<Integer> integers = new ArrayList<>(otherLineId);
        integers.add(lineId);
        LambdaQueryWrapper<WorkOrderEntity> byLineQW = new LambdaQueryWrapper<>();
        if (CollectionUtils.isEmpty(integers)) {
            return null;
        }
        byLineQW.in(WorkOrderEntity::getLineId, integers)
                .eq(WorkOrderEntity::getState, WorkOrderStateEnum.INVESTMENT.getCode());
        List<WorkOrderEntity> list = workOrderService.list(byLineQW);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        } else {
            List<String> collect = list.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
            return LineOccupyDTO.builder().lineName(productionLineEntity.getName()).workOrderNumbers(collect).build();
        }
    }


    /**
     * 报工校验
     *
     * @param reportLineEntity
     */
    @Override
    public CheckReportBackDTO checkReport(CheckReportDTO reportLineEntity) {
        FullPathCodeDTO dto = FullPathCodeDTO.builder()
                .fullPathCode(ConfigConstant.VER_REPORT_NUM_CONFIG).build();
        VerReportNumConfigDTO config = businessConfigService.getValueDto(dto, VerReportNumConfigDTO.class);
        CheckReportBackDTO checkReportBackDTO = CheckReportBackDTO.builder().isLimit(false).isTips(false).build();
        if (!config.getEnable()) {
            return checkReportBackDTO;
        }
        String workOrderNumber = reportLineEntity.getWorkOrderNumber();
        // 查出工单实体
        WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
        if (workOrder == null) {
            throw new ResponseException("找不到" + workOrderNumber + "对应工单信息");
        }

        Double finishCount = reportLineEntity.getFinishCount() == null ? 0.0 : reportLineEntity.getFinishCount();
        Double inputCount = 0.0;
        if (reportLineEntity.getInputCount() != null) {
            inputCount = reportLineEntity.getInputCount();
        }
        // 查询该工单所有上报记录(包括自动报工记录)
        List<ReportLineEntity> workOrderReportList = getByWorkOrder(workOrderNumber);
        for (ReportLineEntity reportLineEntityTemp : workOrderReportList) {
            if (reportLineEntity.getFinishCount() != null && reportLineEntityTemp.getId().equals(reportLineEntity.getId())) {
                continue;
            }
            finishCount = MathUtil.add(finishCount, reportLineEntityTemp.getFinishCount());
        }
        // 查询该工单所有投入记录
        List<WorkOrderInputEntity> workOrderInputList = workOrderInputService.getWorkOrderInputList(workOrderNumber);
        for (WorkOrderInputEntity workOrderInputEntity : workOrderInputList) {
            if (reportLineEntity.getInputCount() != null && workOrderInputEntity.getId().equals(reportLineEntity.getId())) {
                continue;
            }
            inputCount = MathUtil.add(inputCount, workOrderInputEntity.getInput());
        }

        // 完成数大于投入数校验(委外工序不校验投入数)
        if (finishCount > inputCount) {
            if (Constants.LIMIT.equals(config.getCompletedOverInputEnable())) {
                checkReportBackDTO.setIsLimit(true);
                checkReportBackDTO.setLimitMessage(config.getCompletedOverInputLimit());
                return checkReportBackDTO;
            }
            if (Constants.TIPS.equals(config.getCompletedOverInputEnable())) {
                checkReportBackDTO.setIsTips(true);
                checkReportBackDTO.setAppendTipsMessage(config.getCompletedOverInputTips());
            }
        }

        // 上工序相关校验
        // 查询工艺工序
        List<CraftProcedureEntity> craftProcedureEntities = workOrderProcedureRelationService.getCraftProcedureListByWorkOrderNumber(workOrder.getWorkOrderNumber());
        if (CollectionUtils.isEmpty(craftProcedureEntities)) {
            return checkReportBackDTO;
        }
        if (CollectionUtils.isNotEmpty(config.getApplicableProcedure()) && !config.getApplicableProcedure().contains(craftProcedureEntities.get(0).getProcedureId())) {
            return checkReportBackDTO;
        }
        CraftProcedureEntity craftProcedureEntity = craftProcedureEntities.getFirst();
        if (StringUtils.isBlank(craftProcedureEntity.getSupProcedureId())) {
            return checkReportBackDTO;
        }

        //找到工单对应的生产订单
        List<ProductOrderEntity> productOrderEntityList = orderWorkOrderService.productOrderListByWorkId(workOrder);
        if (CollectionUtils.isEmpty(productOrderEntityList) || productOrderEntityList.size() > 1) {
            return checkReportBackDTO;
        }

        List<String> supProcedureIds = Arrays.stream(craftProcedureEntity.getSupProcedureId().split(Constant.SEP)).toList();
        List<CraftProcedureEntity> supProcedureEntities = craftProcedureService.listByIds(supProcedureIds);
        if (CollectionUtils.isEmpty(supProcedureEntities)) {
            return checkReportBackDTO;
        }
        //若上工序为委外工序，找到生产订单的上工序委外订单
        Double receiptCount = 0.0;
        String subcontractProcedureIds = supProcedureEntities.stream().filter(o -> !o.getIsSubContractingOperation().equals(ProcedureSubcontractTypeEnum.NO.getCode()))
                .map(CraftProcedureEntity::getId).map(String::valueOf).collect(Collectors.joining(Constant.SEP));
        if (StringUtils.isNotBlank(subcontractProcedureIds)) {
            SubcontractOrderSelectDTO selectDTO = SubcontractOrderSelectDTO.builder()
                    .showType("material")
                    .productOrderNumbers(Arrays.asList(productOrderEntityList.get(0).getProductOrderNumber()))
                    .procedureIds(subcontractProcedureIds)
                    .build();
            List<SubcontractOrderEntity> subcontractOrderList = JacksonUtil.getResponsePage(subcontractOrderInterface.getList(selectDTO), SubcontractOrderEntity.class).getRecords();
            // 计算收货数量
            for (SubcontractOrderEntity subcontractOrder : subcontractOrderList) {
                receiptCount = MathUtil.add(receiptCount, subcontractOrder.getDetailEntity().getReceiptQuantity());
            }
        }
        List<WorkOrderEntity> workOrderEntityListSup = new ArrayList<>();
        List<OrderPushDownRecordEntity> pushDownRecords = orderPushDownRecordService.getRecordList(PushDownRecordSelectDTO.builder()
                .targetOrderType(OrderNumTypeEnum.WORK_ORDER.getTypeCode())
                .targetOrderNumbers(Arrays.asList(workOrder.getWorkOrderNumber())).build()).getRecords();
        // 判断是否下推
        if (CollectionUtils.isNotEmpty(pushDownRecords)) {
            // 是下推创建
            // 筛选出同批次下推的所有工单号
            List<String> sameBatchWorkOrderNumbers = orderPushDownRecordService
                    .getRecordList(PushDownRecordSelectDTO.builder().pushDownCode(pushDownRecords.get(0).getPushDownCode()).build())
                    .getRecords()
                    .stream()
                    .map(OrderPushDownRecordEntity::getTargetOrderNumber)
                    .collect(Collectors.toList());

            // 查出同批次下推的上工序的工单工序关联数据
            LambdaQueryWrapper<WorkOrderProcedureRelationEntity> procedureRelationQueryWrapper = new LambdaQueryWrapper<>();
            procedureRelationQueryWrapper
                    .in(WorkOrderProcedureRelationEntity::getCraftProcedureId, supProcedureIds)
                    .in(WorkOrderProcedureRelationEntity::getWorkOrderNumber, sameBatchWorkOrderNumbers);
            List<WorkOrderProcedureRelationEntity> workOrderProcedureSup = workOrderProcedureRelationService.list(procedureRelationQueryWrapper);
            if (CollectionUtils.isNotEmpty(workOrderProcedureSup)) {
                // 根据工单id查出工单
                workOrderEntityListSup = workOrderService.listByIds(workOrderProcedureSup.stream().map(WorkOrderProcedureRelationEntity::getWorkOrderId).toList());
                if (CollectionUtils.isEmpty(workOrderEntityListSup)) {
                    throw new ResponseException(RespCodeEnum.WORK_ORDER_SELECT_FAIL.fmtDes(workOrderProcedureSup.stream()
                            .map(WorkOrderProcedureRelationEntity::getWorkOrderNumber).collect(Collectors.joining(Constant.SEP))));
                } else {
                    boolean isSetTips = false;
                    for (WorkOrderEntity workOrderEntitySup : workOrderEntityListSup) {
                        // 上工序未完成后工序不允许报工
                        if (workOrderEntitySup.getPlanQuantity() > workOrderEntitySup.getFinishCount()) {
                            if (Constants.LIMIT.equals(config.getVerSupNoFinishNextNoReportEnable())) {
                                checkReportBackDTO.setIsLimit(true);
                                checkReportBackDTO.setLimitMessage(config.getVerSupNoFinishNextNoReportLimit());
                                return checkReportBackDTO;
                            }
                            if (Constants.TIPS.equals(config.getVerSupNoFinishNextNoReportEnable()) && !isSetTips) {
                                // 避免设置重复提示
                                isSetTips = true;
                                checkReportBackDTO.setIsTips(true);
                                checkReportBackDTO.setAppendTipsMessage(config.getVerSupNoFinishNextNoReportTips());
                            }
                        }
                    }
                }
            }

        } else {
            // 是手动创建
            //找到订单下所有工单
            List<WorkOrderEntity> workOrderEntityList = orderWorkOrderService.listWorkOrderByOrderId(productOrderEntityList.get(0).getProductOrderId(), OrderNumTypeEnum.PRODUCT_ORDER.getTypeCode());
            if (CollectionUtils.isEmpty(workOrderEntityList)) {
                return checkReportBackDTO;
            }
            // 查出同一订单下同工序的所有工单号
            LambdaQueryWrapper<WorkOrderProcedureRelationEntity> procedureRelationQueryWrapper = new LambdaQueryWrapper<>();
            procedureRelationQueryWrapper
                    .eq(WorkOrderProcedureRelationEntity::getCraftProcedureId, craftProcedureEntity.getId())
                    .in(WorkOrderProcedureRelationEntity::getWorkOrderNumber, workOrderEntityList.stream().map(WorkOrderEntity::getWorkOrderNumber).toList());
            List<WorkOrderProcedureRelationEntity> workOrderProcedureListNow = workOrderProcedureRelationService.list(procedureRelationQueryWrapper);
            if (CollectionUtils.isEmpty(workOrderProcedureListNow)) {
                return checkReportBackDTO;
            }

            List<String> sameProcedureWorkOrderNumbers = workOrderProcedureListNow
                    .stream()
                    .map(WorkOrderProcedureRelationEntity::getWorkOrderNumber)
                    .filter(number -> !Objects.equals(number, workOrderNumber))
                    .toList();
            if (CollectionUtils.isEmpty(sameProcedureWorkOrderNumbers)) {
                return checkReportBackDTO;
            }
            // 查出同工序的所有工单的所有上报记录(包括自动报工记录,除去当前工单)
            QueryWrapper<ReportLineEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().in(ReportLineEntity::getWorkOrder, sameProcedureWorkOrderNumbers);
            List<ReportLineEntity> sameProcedureReportList = reportLineMapper.selectList(queryWrapper);
            for (ReportLineEntity reportLine : sameProcedureReportList) {
                if (reportLineEntity.getFinishCount() != null && reportLine.getId().equals(reportLineEntity.getId())) {
                    continue;
                }
                finishCount = MathUtil.add(finishCount, reportLine.getFinishCount());
            }

            // 查出同工序的所有工单的所有投入记录(除去当前工单)
            List<WorkOrderInputEntity> sameProcedureInputList = workOrderInputService.lambdaQuery().in(WorkOrderInputEntity::getWorkOrderNumber, sameProcedureWorkOrderNumbers).list();
            for (WorkOrderInputEntity workOrderInput : sameProcedureInputList) {
                if (reportLineEntity.getInputCount() != null && workOrderInput.getId().equals(reportLineEntity.getId())) {
                    continue;
                }
                inputCount = MathUtil.add(inputCount, workOrderInput.getInput());
            }
            // 查出同一订单下上工序的所有工单
            LambdaQueryWrapper<WorkOrderProcedureRelationEntity> procedureRelationSupQueryWrapper = new LambdaQueryWrapper<>();
            procedureRelationSupQueryWrapper
                    .in(WorkOrderProcedureRelationEntity::getCraftProcedureId, supProcedureIds)
                    .in(WorkOrderProcedureRelationEntity::getWorkOrderNumber, workOrderEntityList.stream().map(WorkOrderEntity::getWorkOrderNumber).toList());
            List<WorkOrderProcedureRelationEntity> workOrderProcedureListSup = workOrderProcedureRelationService.list(procedureRelationSupQueryWrapper);

            if (CollectionUtils.isNotEmpty(workOrderProcedureListSup)) {
                workOrderEntityListSup = workOrderService.listByIds(workOrderProcedureListSup.stream().map(WorkOrderProcedureRelationEntity::getWorkOrderId).toList());
                if (CollectionUtils.isEmpty(workOrderEntityListSup)) {
                    throw new ResponseException(RespCodeEnum.WORK_ORDER_SELECT_FAIL.fmtDes(workOrderProcedureListSup.stream()
                            .map(WorkOrderProcedureRelationEntity::getWorkOrderNumber).collect(Collectors.joining(Constant.SEP))));
                }
            }
        }
        // 上工序工单完成数
        Double finishCountSup = workOrderEntityListSup.stream().map(WorkOrderEntity::getFinishCount).mapToDouble(Double::doubleValue).sum();

        // 投入数大于上工序完成数校验
        if (inputCount > finishCountSup + receiptCount) {
            if (Constants.LIMIT.equals(config.getInputOverLastCompletedEnable())) {
                checkReportBackDTO.setIsLimit(true);
                checkReportBackDTO.setLimitMessage(config.getInputOverLastCompletedLimit());
                return checkReportBackDTO;
            }
            if (Constants.TIPS.equals(config.getInputOverLastCompletedEnable())) {
                checkReportBackDTO.setIsTips(true);
                checkReportBackDTO.setAppendTipsMessage(config.getInputOverLastCompletedTips());
            }
        }
        // 完成数大于上工序完成数校验
        if (finishCount > finishCountSup + receiptCount) {
            if (Constants.LIMIT.equals(config.getCompletedOverLastCompletedEnable())) {
                checkReportBackDTO.setIsLimit(true);
                checkReportBackDTO.setLimitMessage(config.getCompletedOverLastCompletedLimit());
                return checkReportBackDTO;
            }
            if (Constants.TIPS.equals(config.getCompletedOverLastCompletedEnable())) {
                checkReportBackDTO.setIsTips(true);
                checkReportBackDTO.setAppendTipsMessage(config.getCompletedOverLastCompletedTips());
            }
        }

        return checkReportBackDTO;
    }

    @Override
    public CheckReportBackDTO checkFinish(CheckReportDTO checkReportDTO) {
        FullPathCodeDTO dto = FullPathCodeDTO.builder()
                .fullPathCode(ConfigConstant.VER_FINISH_NUM_CONFIG).build();
        ShowConfigDTO config = businessConfigService.getValueDto(dto, ShowConfigDTO.class);
        CheckReportBackDTO checkReportBackDTO = CheckReportBackDTO.builder().isLimit(false).isTips(false).build();
        if (Boolean.FALSE.equals(config.getEnable())) {
            return checkReportBackDTO;
        }
        String workOrderNumber = checkReportDTO.getWorkOrderNumber();
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
        if (workOrderEntity == null) {
            throw new ResponseException("找不到" + workOrderNumber + "对应工单信息");
        }
        Double finishCount = productFlowCodeRecordService.getReportCount(workOrderNumber, Constant.REPORT_LINE);
        if (!workOrderEntity.getPlanQuantity().equals(finishCount)) {
            checkReportBackDTO.setIsTips(true);
            checkReportBackDTO.setAppendTipsMessage("工单完成数不等于计划数，完成数为" + finishCount + "，计划数为" + workOrderEntity.getPlanQuantity());
        }
        return checkReportBackDTO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(List<ReportLineAuditDTO> dtos, com.yelink.oplog.context.RequestContextHelper.RequestContext context) {
        if (CollectionUtils.isEmpty(dtos)) {
            return;
        }
        ReportLineService reportLineService = SpringUtil.getBean(ReportLineService.class);
        assert reportLineService != null;
        String auditor = userAuthenService.getUsername();
        Date now = new Date();
        // 获取报工记录
        List<Integer> reportLineIds = dtos.stream().map(ReportLineAuditDTO::getReportLineId).distinct().collect(Collectors.toList());
        List<ReportLineEntity> reportLines = reportLineMapper.selectBatchIds(reportLineIds);
        Map<Integer, ReportLineEntity> reportLineIdMap = reportLines.stream().collect(Collectors.toMap(ReportLineEntity::getId, Function.identity()));
        Map<Integer, ReportLineEntity> oldReportLineIdMap = reportLines.stream().collect(Collectors.toMap(ReportLineEntity::getId, Function.identity()));
        // 构建数据
        List<ReportLineAuditLogEntity> auditLogs = dtos.stream().map(dto -> {
            ReportLineEntity reportLine = reportLineIdMap.get(dto.getReportLineId());
            if (reportLine == null) {
                throw new ResponseException("找不到报工记录id=" + dto.getReportLineId());
            }
            // 如果是自动报工, 先赋值
            if (!reportLine.isManual()) {
                reportLine.setFinishCount(reportLine.getAutoCount());
                reportLine.setUnqualified(reportLine.getReportUnqualified());
                // 这里审核后要变成为手动报工
                reportLine.setType(ReportType.REPORT.getType());
                //自动报工不计入产量的情况下进行自动报工记录的审核，需要把是否更新改为是,dealAuditRelationData中更新工单
                if (businessConfigValueService.getValueByRedis(ConfigConstant.AUTO_REPORT_COUNT_FINISH).equals(Constant.FALSES)) {
                    reportLine.setUpdateCount(true);
                    reportLine.setUpdateUnqualified(true);
                }
            }
            // 入参格式化， 没有传取已有的
            Double newCount = Optional.ofNullable(dto.getAuditCount()).orElse(reportLine.getFinishCount());
            Double newUnqualified = Optional.ofNullable(dto.getAuditUnqualified()).orElse(reportLine.getUnqualified());
            // 判断是否有更新数量
            if (reportLine.getUpdateCount() == null) {
                reportLine.setUpdateCount(!Objects.equals(reportLine.getFinishCount(), newCount));
            }
            if (reportLine.getUpdateUnqualified() == null) {
                reportLine.setUpdateUnqualified(!Objects.equals(reportLine.getUnqualified(), newUnqualified));
            }
            // 未审核过， 需要将旧值（即上报值放到report_xxx中）
            if (!reportLine.hasAudit()) {
                reportLine.setReportCount(reportLine.getFinishCount());
                reportLine.setReportUnqualified(reportLine.getUnqualified());
            }
            // 审核值
            reportLine.setFinishCount(newCount);
            reportLine.setUnqualified(newUnqualified);
            reportLine.setUnqualified(reportLine.getUnqualified());
            reportLine.setAuditHumanHour(Optional.ofNullable(dto.getAuditHumanHour()).orElse(reportLine.getReportHumanHour()));
            reportLine.setUpdateTime(now);
            reportLine.setAuditTime(now);
            reportLine.setAuditor(auditor);
            // 日志
            ReportLineAuditLogEntity auditLog = ReportLineAuditLogEntity.builder()
                    .reportLineId(reportLine.getId())
                    .auditor(auditor)
                    .auditTime(now)
                    .auditCount(newCount)
                    .auditUnqualified(newUnqualified)
                    .auditHumanHour(reportLine.getAuditHumanHour())
                    .build();
            auditLog.setId(null);
            return auditLog;
        }).collect(Collectors.toList());

        // 更新报工
        reportLineService.updateBatchById(reportLines);
        // 查询每个reportLineId对应的最新审核记录
        Map<Integer, ReportLineAuditLogEntity> latestAuditLogMap = new HashMap<>();
        for (ReportLineAuditLogEntity newAuditLogEntity : auditLogs) {
            // 根据reportLineId查询最新的一条记录
            ReportLineAuditLogEntity oldAuditLogEntity = reportLineAuditLogService.lambdaQuery()
                    .eq(ReportLineAuditLogEntity::getReportLineId, newAuditLogEntity.getReportLineId())
                    .orderByDesc(ReportLineAuditLogEntity::getId)
                    .last("limit 1")
                    .one();
            if (oldAuditLogEntity != null) {
                latestAuditLogMap.put(newAuditLogEntity.getReportLineId(), oldAuditLogEntity);
            } else {
                // 如果为空则构造个空对象
                ReportLineAuditLogEntity emptyAuditLog = ReportLineAuditLogEntity.builder()
                        .reportLineId(newAuditLogEntity.getReportLineId())
                        .build();
                latestAuditLogMap.put(newAuditLogEntity.getReportLineId(), emptyAuditLog);
            }
        }
        // 保存日志
        reportLineAuditLogService.saveBatch(auditLogs);
        // 批量添加操作日志
        String batchId = opLogManualRecorder.startBatch();
        for (ReportLineAuditLogEntity newAuditLogEntity : auditLogs) {
//            ReportLineEntity oldReportLine = oldReportLineIdMap.get(newAuditLogEntity.getId());
            ReportLineAuditLogEntity oldAuditLogEntity = latestAuditLogMap.get(newAuditLogEntity.getReportLineId());
            // 使用新的操作日志框架：手动记录日志（共享同一个 batchId，使用传入的上下文）
            opLogManualRecorder.recordWithContext(
                    OpLogRecordRequest.inBatchWithChange(
                            batchId,
                            "生产工单报工记录",
                            OperationType.UPDATE,
                            "生产工单报工记录",
                            String.valueOf(newAuditLogEntity.getReportLineId()),
                            "批量修改了id为" + newAuditLogEntity.getReportLineId() + "的生产工单报工记录",
                            auditor,
                            oldAuditLogEntity,
                            newAuditLogEntity
                    ),
                    context
            );
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
            @Override
            public void afterCommit() {
                SpringUtil.getBean(ReportCountServiceImpl.class).dealAuditRelationData(reportLines);
            }
        });
    }

    @Async
    public void dealAuditRelationData(List<ReportLineEntity> reportLines) {
        Date now = new Date();
        ReportLineService reportLineService = SpringUtil.getBean(ReportLineService.class);
        assert reportLineService != null;
        List<ReportLineEntity> filterReportLines = reportLines.stream().filter(e -> e.getUpdateCount() || e.getUpdateUnqualified()).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(filterReportLines)) {
            return;
        }
        // <工单号, 本批审核且需要更新统计的报工记录>  （同工单的报工记录， 大部分只要更新一次统计就行）
        Map<String, List<ReportLineEntity>> workOrderReportGroup = filterReportLines.stream().collect(Collectors.groupingBy(ReportLineEntity::getWorkOrder));
        Set<String> workOrderNumbers = workOrderReportGroup.keySet();
        // <工单号, 所有报工记录>
        List<ReportLineEntity> allReports = CollectionUtils.isEmpty(workOrderNumbers) ? Collections.emptyList() : getByWorkOrder(workOrderNumbers.stream().collect(Collectors.joining(Constant.SEP)));
        Map<String, List<ReportLineEntity>> workOrderAllReportGroup = allReports.stream().collect(Collectors.groupingBy(ReportLineEntity::getWorkOrder));
        // <工单号, 工单>
        List<WorkOrderEntity> workOrders = workOrderService.simpleList(workOrderNumbers);
        Map<String, WorkOrderEntity> workOrderMap = workOrders.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, Function.identity()));
        for (Map.Entry<String, List<ReportLineEntity>> entry : workOrderReportGroup.entrySet()) {
            String workOrderNumber = entry.getKey();
            WorkOrderEntity workOrder = workOrderMap.get(workOrderNumber);
            if (workOrder == null) {
                throw new ResponseException("找不到工单=" + workOrderNumber);
            }
            List<ReportLineEntity> auditReports = entry.getValue();
            boolean updateFinishCount = auditReports.stream().anyMatch(ReportLineEntity::getUpdateCount);
            boolean updateUnqualified = auditReports.stream().anyMatch(ReportLineEntity::getUpdateUnqualified);
            // 有更新才关联更新其他的
            if (!updateFinishCount && !updateUnqualified) {
                continue;
            }
            // 当前工单的所有报工记录
            List<ReportLineEntity> reports = workOrderAllReportGroup.get(workOrderNumber);
            // 1. 更新工单的相关记录
            workOrder = updateRelative(reports, updateFinishCount, updateUnqualified);
            // 更新订单的进度
            updateOrderProgress(workOrder);
            // 2. 工单每日统计
            updateAllWorkOrderDayCount(workOrder, reports, updateFinishCount, updateUnqualified);
            // 自动清零
            //boolean autoClean = Boolean.parseBoolean(businessConfigValueService.getValueByRedis(ConfigConstant.REPORT_CLEAN_AUTO_COUNT));

            // 3. 批量分组： 工单-批次
            Map<String, List<ReportLineEntity>> batchReportGroup = reports.stream().filter(e -> StringUtils.isNotBlank(e.getBatch())).collect(Collectors.groupingBy(ReportLineEntity::getBatch));
            for (Map.Entry<String, List<ReportLineEntity>> batchEntry : batchReportGroup.entrySet()) {
                // 3.1 批次相关
                dealBarCode(batchEntry.getKey(), workOrder, batchEntry.getValue());
            }

            // 4. 批量分组： 工单-生产基本单元
            Map<Integer, List<ReportLineEntity>> basicUnitReportGroup = reports.stream().filter(e -> e.getProductionBasicUnitId() != null).collect(Collectors.groupingBy(ReportLineEntity::getProductionBasicUnitId));
            for (Map.Entry<Integer, List<ReportLineEntity>> basicUnitEntry : basicUnitReportGroup.entrySet()) {
                // 4.1 工单生产基本单元统计
                workOrderBasicUnitCountService.addRecord(workOrder, basicUnitEntry.getKey(), true);
            }
            // 5. 被审核的报工项
            for (ReportLineEntity auditReport : auditReports) {
                // 5.1 自动清零
                /*if(autoClean) {
                    // 如果更新的是最后一条，则需要更新计数器的记录时间自动清零
                    LambdaQueryWrapper<ReportLineEntity> wrapper = new LambdaQueryWrapper<>();
                    wrapper.eq(ReportLineEntity::getWorkOrder, workOrderNumber)
                            .eq(ReportLineEntity::getType, ReportType.REPORT.getType())
                            .orderByDesc(ReportLineEntity::getId)
                            .last("limit 1");
                    ReportLineEntity lastReport = reportLineMapper.selectOne(wrapper);
                    boolean isUpdateLastReport = lastReport != null && lastReport.getId().equals(auditReport.getId());
                    if (updateFinishCount && isUpdateLastReport) {
                        resetAutoCount(auditReport, now, workOrder.getWorkCenterType(), true);
                    }
                    if (updateUnqualified && isUpdateLastReport) {
                        resetAutoCount(auditReport, now, workOrder.getWorkCenterType(), false);
                    }
                }*/
                // 3.2 不知道干啥的
                staffPieceWorkTimeService.updateStaffTimingPiece(auditReport, workOrder.getWorkOrderNumber(), null);
            }
        }
        // 6. 批量分组： 按上报日期
        Map<Date, List<ReportLineEntity>> dateReportGroup = reportLines.stream().filter(e -> e.getReportDate() != null).collect(Collectors.groupingBy(ReportLineEntity::getReportDate));
        for (Map.Entry<Date, List<ReportLineEntity>> dateEntry : dateReportGroup.entrySet()) {
            // 6.1 更新产量表
            updateOutPut(dateEntry.getKey());
        }
    }
}
