package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.code.MaintainTypeEnum;
import com.yelink.dfs.entity.attendance.dto.AttendanceRecordDTO;
import com.yelink.dfs.entity.attendance.vo.AttendanceRecordVO;
import com.yelink.dfs.entity.code.CodeReportEntity;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.WorkOrder10minSumEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.WorkOrder10minDetailDTO;
import com.yelink.dfs.entity.order.dto.WorkOrderNumber10minDTO;
import com.yelink.dfs.entity.order.vo.WorkOrder10minDetailVO;
import com.yelink.dfs.entity.order.vo.WorkOrder10minOrderInfoVO;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrder10minEntity;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderEntity;
import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfs.mapper.attendance.AttendanceRecordMapper;
import com.yelink.dfs.service.attendance.AttendanceRecordService;
import com.yelink.dfs.service.code.CodeReportService;
import com.yelink.dfs.service.maintain.MaintainRecordService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrder10minService;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrderService;
import com.yelink.dfs.service.target.record.ReportLineService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.config.ConfigConstant;
import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import com.yelink.dfscommon.dto.dfs.DefectDefineDTO;
import com.yelink.dfscommon.dto.dfs.DefectRecordDTO;
import com.yelink.dfscommon.entity.TimeRange;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.MathUtil;
import com.yelink.dfscommon.utils.NullableDouble;
import com.yelink.dfscommon.vo.TopItemVO;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author shiqidi
 */
@Service
@AllArgsConstructor
public class MetricsWorkOrder10minExtendService  {
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService;
    @Resource
    private MaintainRecordService maintainRecordService;
    @Resource
    private ReportLineService reportLineService;
    @Resource
    private MetricsWorkOrder10minService metricsWorkOrder10minService;
    @Resource
    private MetricsWorkOrderService metricsWorkOrderService;
    @Resource
    private CodeReportService codeReportService;
    @Resource
    private MaterialService materialService;
    @Resource
    private ProductionLineService productionLineService;
    @Resource
    private AttendanceRecordService attendanceRecordService;

    public List<String> orderNumberList(WorkOrderNumber10minDTO dto) {
        LambdaQueryWrapper<MetricsWorkOrder10minEntity> wrapper = Wrappers.lambdaQuery(MetricsWorkOrder10minEntity.class);
        List<Integer> lineIds = null;
        // 先看车间
        if(dto.getGid() != null) {
            lineIds = productionLineService.listLineByGid(dto.getGid()).stream().map(ProductionLineEntity::getProductionLineId).collect(Collectors.toList());
            if(CollUtil.isEmpty(lineIds)) {
                return Collections.emptyList();
            }
        }
        // 查产线
        if(dto.getLineId() != null || lineIds != null) {
            List<WorkOrderEntity> workOrders = workOrderService.lambdaQuery()
                    .eq(dto.getLineId() != null, WorkOrderEntity::getLineId, dto.getLineId())
                    .in(lineIds != null, WorkOrderEntity::getLineId, lineIds)
                    .list();
            if(CollUtil.isEmpty(workOrders)) {
                return Collections.emptyList();
            }
            List<String> workOrderNumbers = workOrders.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
            wrapper.in(MetricsWorkOrder10minEntity::getWorkOrderNumber, workOrderNumbers);
        }
        wrapper.ge(MetricsWorkOrder10minEntity::getRecordTime, dto.getStartTime()).lt(MetricsWorkOrder10minEntity::getRecordTime, dto.getEndTime());
        List<MetricsWorkOrder10minEntity> workOrder10minEntity = metricsWorkOrder10minService.list(wrapper);
        return workOrder10minEntity.stream().map(MetricsWorkOrder10minEntity::getWorkOrderNumber).distinct().collect(Collectors.toList());
    }

    public WorkOrder10minDetailVO detail(WorkOrder10minDetailDTO dto) {
        List<MetricsWorkOrder10minEntity> list = metricsWorkOrder10minService.lambdaQuery()
                .eq(MetricsWorkOrder10minEntity::getWorkOrderNumber, dto.getWorkOrderNumber())
                .ge(MetricsWorkOrder10minEntity::getRecordTime, dto.getStartTime())
                .lt(MetricsWorkOrder10minEntity::getRecordTime, dto.getEndTime())
                .list();
        List<Date> dateList = list.stream().map(MetricsWorkOrder10minEntity::getRecordTime).collect(Collectors.toList());
        TimeRange productionTimeRange = new TimeRange();
        productionTimeRange.setStartTime(Collections.min(dateList));
        // 表统计差十分钟
        productionTimeRange.setEndTime(DateUtil.addMin(Collections.max(dateList), 10));

        // 1.数据求和
        double inputQuantity = sumQuantity(list, MetricsWorkOrder10minEntity::getInputQuantity);
        double produceQuantity = sumQuantity(list, MetricsWorkOrder10minEntity::getProduceQuantity);
//        double unqualifiedRecordQuantity = sumQuantity(list, MetricsWorkOrder10minEntity::getUnqualifiedRecordQuantity);
        //double workingPeopleQuantity = sumQuantity(list, MetricsWorkOrder10minEntity::getWorkingPeopleQuantity);
        double directAccessQuantity = sumQuantity(list, MetricsWorkOrder10minEntity::getDirectAccessQuantity);
        // 当天的工单打卡人数
        AttendanceRecordDTO selectDto = AttendanceRecordDTO.builder()
                .workOrderNumbers(Stream.of(dto.getWorkOrderNumber()).collect(Collectors.toList()))
                .startRecordDate(DateUtil.getDayBegin(dto.getStartTime()))
                .endRecordDate(DateUtil.getEndTimeOfCurrentDay(dto.getStartTime()))
                .build();
        Page<AttendanceRecordVO> pageData = ((AttendanceRecordMapper)attendanceRecordService.getBaseMapper()).recordList(selectDto, new Page<>(1, Integer.MAX_VALUE));
        double workingPeopleQuantity = pageData.getRecords().stream().map(AttendanceRecordVO::getUserId).distinct().count();

        // 2.不良项
        List<RecordWorkOrderUnqualifiedEntity> recordWorkOrderUnqualifiedList = recordWorkOrderUnqualifiedService.lambdaQuery()
                        .eq(RecordWorkOrderUnqualifiedEntity::getWorkOrderNumber, dto.getWorkOrderNumber())
                        .ge(RecordWorkOrderUnqualifiedEntity::getCreateDate, dto.getStartTime())
                        .lt(RecordWorkOrderUnqualifiedEntity::getCreateDate, dto.getEndTime())
                        .list();
        long unqualifiedTotalCount = recordWorkOrderUnqualifiedList.stream()
                .filter(e -> !recordWorkOrderUnqualifiedService.checkIsOk(DefectRecordDTO.builder()
                        .fid(e.getFid())
                        .defines(Collections.singletonList(DefectDefineDTO.builder()
                                .defectId(e.getDefectId())
                                .build()
                        ))
                        .build(),
                        FullPathCodeDTO.builder().fullPathCode(ConfigConstant.QUALITY_DEFECT_CONFIG).build()
                ))
                .map(RecordWorkOrderUnqualifiedEntity::getSequenceId).distinct().count();
        // 按照名称分组
        Map<String, List<RecordWorkOrderUnqualifiedEntity>> unqualifiedItemNameMap =
                recordWorkOrderUnqualifiedList.stream().filter(e -> e.getAbnormalName() != null).collect(Collectors.groupingBy(RecordWorkOrderUnqualifiedEntity::getAbnormalName));
        List<TopItemVO> unqualifiedSummaryItems = unqualifiedItemNameMap.entrySet().stream().map(e ->
                TopItemVO.builder()
                        .name(e.getKey())
                        // 流水码去重
                        .count((double) e.getValue().stream().map(RecordWorkOrderUnqualifiedEntity::getSequenceId).distinct().count())
                        .build()
        ).collect(Collectors.toList());
        // 2.2 报工不良 => 需要合并入其他
        List<ReportLineEntity> reportLines = reportLineService.lambdaQuery()
                .eq(ReportLineEntity::getWorkOrder, dto.getWorkOrderNumber())
                .ge(ReportLineEntity::getReportTime, dto.getStartTime())
                .lt(ReportLineEntity::getReportTime, dto.getEndTime())
                .list();
        unqualifiedSummaryItems.add(
                TopItemVO.builder()
                        .count(reportLines.stream().map(ReportLineEntity::getUnqualified).filter(Objects::nonNull).reduce(Double::sum).orElse(0d))
                        .build()
        );

        // 3.维修项
        List<MaintainRecordEntity> maintainRecordList = maintainRecordService.lambdaQuery()
                        .eq(MaintainRecordEntity::getWorkOrder, dto.getWorkOrderNumber())
                        .ge(MaintainRecordEntity::getCreateTime, dto.getStartTime())
                        .lt(MaintainRecordEntity::getCreateTime, dto.getEndTime())
                        .list();
        long maintainTotalCount = maintainRecordList.stream().map(MaintainRecordEntity::getBarCode).distinct().count();
        // 按照名称分组
        Map<String, List<MaintainRecordEntity>> maintainItemNameMap =
                maintainRecordList.stream().filter(e -> e.getMaintainName() != null).collect(Collectors.groupingBy(MaintainRecordEntity::getMaintainName));
        List<TopItemVO> maintainSummaryItems = maintainItemNameMap.entrySet().stream().map(e ->
                TopItemVO.builder()
                        .name(e.getKey())
                        .count((double) e.getValue().stream().map(MaintainRecordEntity::getBarCode).distinct().count())
                        .build()
        ).collect(Collectors.toList());

        return WorkOrder10minDetailVO.builder()
                .productionTimeRange(productionTimeRange)
                // 生产汇总
                .productSummary(
                        WorkOrder10minDetailVO.ProductSummary.builder()
                                .inputQuantity(inputQuantity)
                                .produceQuantity(produceQuantity)
                                .workingPeopleQuantity(workingPeopleQuantity)
                                .directAccessQuantity(directAccessQuantity)
//                                .directAccessRate(NullableDouble.of(directAccessQuantity).div(unqualifiedRecordQuantity + produceQuantity).cal())
                                .build()
                // 不良汇总
                ).unqualifiedSummary(
                        WorkOrder10minDetailVO.RecordSummary.builder()
                                .totalCount((double) unqualifiedTotalCount)
                                .items(unqualifiedSummaryItems)
                                .build()
                ).maintainSummary(
                        WorkOrder10minDetailVO.RecordSummary.builder()
                                .totalCount((double) maintainTotalCount)
                                .items(maintainSummaryItems)
                                .build()
                ).build();
    }

    private double sumQuantity(List<MetricsWorkOrder10minEntity> list, Function<MetricsWorkOrder10minEntity, Double> fn) {
        return list.stream().map(fn).reduce(Double::sum).orElse(0d);
    }

    public WorkOrder10minOrderInfoVO orderInfo(String workOrderNumber) {
        WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
        if(workOrder == null) {
            throw new ResponseException(String.format("找不到工单:%s", workOrderNumber));
        }
        double produceQuantity = workOrder.getFinishCount();
        double unqualifiedQuantity = workOrder.getUnqualified();
        // 查不良
        List<ReportLineEntity> reportLines = reportLineService.lambdaQuery().eq(ReportLineEntity::getWorkOrder, workOrderNumber).list();
        double reportLineUnqualified = reportLines.stream().map(ReportLineEntity::getUnqualified).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
        // 首次不良
        List<CodeReportEntity> codeReports = codeReportService.lambdaQuery()
                .eq(CodeReportEntity::getRelationNumber, workOrderNumber)
                .eq(CodeReportEntity::getIsFirstUnqualified, true)
                .list();
        // 维修记录
        List<MaintainRecordEntity> maintainRecords = maintainRecordService.lambdaQuery()
                .eq(MaintainRecordEntity::getWorkOrder, workOrderNumber)
                .list();
        // 维修总数
        double maintainRecordQuantity = maintainRecords.stream().map(MaintainRecordEntity::getBarCode).distinct().count();
        // 直通数
        double directAccessQuantity = produceQuantity - maintainRecords.stream().filter(
                e -> MaintainTypeEnum.FINISHED.getCode().equals(e.getMaintainResultType())
        ).map(MaintainRecordEntity::getBarCode).distinct().count();
        // 物料信息
        MaterialEntity material = materialService.getSimpleMaterialByCode(workOrder.getMaterialCode());
        // 投入总工时取工单打卡工时的总时长
        AttendanceRecordDTO selectDTO = AttendanceRecordDTO.builder()
                .workOrderNumbers(Stream.of(workOrderNumber).collect(Collectors.toList()))
                .simple(true)
                .smartCal(true)
                .build();
        Page<AttendanceRecordVO> attendanceRecords = attendanceRecordService.recordList(selectDTO);
        double inputWorkHours = attendanceRecords.getRecords().stream().map(AttendanceRecordVO::getDurationH).filter(Objects::nonNull)
                .reduce(BigDecimal::add).map(e -> Double.valueOf(e.toString())).orElse(0d);
        // 查绩效
        MetricsWorkOrderEntity metricsWorkOrder = metricsWorkOrderService.lambdaQuery().eq(MetricsWorkOrderEntity::getWorkOrderNumber, workOrderNumber).one();
        return WorkOrder10minOrderInfoVO.builder()
                .workOrderNumber(workOrderNumber)
                .workOrderName(workOrder.getWorkOrderName())
                .saleOrderNumber(workOrder.getSaleOrderNumber())
                .finishTime(workOrder.getActualEndDate())
                .produceQuantity(produceQuantity)
                .planQuantity(workOrder.getPlanQuantity())
                .unqualifiedQuantity(unqualifiedQuantity)
                .unqualifiedRecordQuantity(reportLineUnqualified + codeReports.size())
                .maintainRecordQuantity(maintainRecordQuantity)
                .directAccessQuantity(directAccessQuantity)
                .directAccessRate(NullableDouble.of(directAccessQuantity).div(unqualifiedQuantity + produceQuantity).cal())
                .inputWorkHours(MathUtil.round(inputWorkHours, 2))
                .material(material)
                .achievements(Optional.ofNullable(metricsWorkOrder).map(MetricsWorkOrderEntity::getAchievements).orElse(null))
                .productEfficiencyRate(Optional.ofNullable(metricsWorkOrder).map(MetricsWorkOrderEntity::getProductEfficiencyRate).orElse(null))
                .build();
    }
}
