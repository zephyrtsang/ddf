package com.yelink.dfs.service.impl.target.metrics.method.staff;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.attendance.dto.AttendanceRecordDTO;
import com.yelink.dfs.entity.attendance.vo.AttendanceRecordVO;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsStaffWorkOrderDailyEntity;
import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfs.service.attendance.AttendanceRecordService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.target.metrics.MetricsStaffWorkOrderDailyService;
import com.yelink.dfs.service.target.record.ReportLineService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.metrics.api.time.DailyVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
 * 员工-工单每日统计
 * @author idea
 */
@Slf4j
@Service("staffWorkOrderDaily")
public class StaffWorkOrderDailyImpl extends AbstractMethodServiceImpl {

    @Resource
    private SysUserService userService;
    @Resource
    private ReportLineService reportLineService;
    @Resource
    private AttendanceRecordService attendanceRecordService;
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private MaterialService materialService;
    @Resource
    private ProductionLineService lineService;
    @Resource
    private GridService gridService;
    @Resource
    private MetricsStaffWorkOrderDailyService metricsStaffWorkOrderDailyService;

    @Override
    public void deal(TargetModelEntity entity) {
        // 先找指标的数据源关联的工单: 报工 + 打卡
        DailyVO dailyVO = getDailyVO();
        List<ReportLineEntity> reportLines = reportLineService.lambdaQuery().eq(ReportLineEntity::getReportDate, dailyVO.getRecordTime()).isNotNull(ReportLineEntity::getOperator).list();
        List<AttendanceRecordVO> attendanceRecords = attendanceRecordService.recordList(
                AttendanceRecordDTO.builder()
                        .recordDate(dailyVO.getRecordTime())
                        .simple(true)
                        .smartCal(true)
                        .build()
        ).getRecords();
        // 合并获取有关的工单
        List<String> workOrderNumbers = Stream.concat(
                reportLines.stream().map(ReportLineEntity::getWorkOrder),
                attendanceRecords.stream().map(AttendanceRecordVO::getWorkOrderNumber)
        ).distinct().collect(Collectors.toList());
        if(CollUtil.isEmpty(workOrderNumbers)) {
            log.info("[员工-工单每日统计] 今日没有人员打卡或报工的工单");
            return;
        }
        List<WorkOrderEntity> workOrders = workOrderService.simpleList(workOrderNumbers);
        Map<String, WorkOrderEntity> workOrderNumberMap = workOrders.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, Function.identity()));
        // 二维map<用户名, 工单, 报工集合>
        HashBasedTable<String, String, List<ReportLineEntity>> userWorkOrderReportLinesTable = HashBasedTable.create();
        for (ReportLineEntity reportLine : reportLines) {
            String workOrderNumber = reportLine.getWorkOrder();
            String operatorStr = reportLine.getOperator();
            if(StrUtil.isBlank(operatorStr)) {
                continue;
            }
            String[] usernameArr = operatorStr.split(Constant.SEP);
            for (String username : usernameArr) {
                List<ReportLineEntity> inners = userWorkOrderReportLinesTable.get(username, workOrderNumber);
                if(inners == null) {
                    inners = new ArrayList<>();
                }
                inners.add(reportLine);
                userWorkOrderReportLinesTable.put(username, workOrderNumber, inners);
            }
        }
        // map<唯一键, 报工集合>
        Map<String, List<AttendanceRecordVO>> uniCodeAttendanceGroup = attendanceRecords.stream().collect(Collectors.groupingBy(AttendanceRecordVO::buildUserOrderCode));
        // 查用户
        List<String> usernames = Stream.concat(
                userWorkOrderReportLinesTable.rowKeySet().stream(),
                attendanceRecords.stream().map(AttendanceRecordVO::getUserName)
        ).distinct().collect(Collectors.toList());
        if(CollUtil.isEmpty(usernames)) {
            log.warn("[员工-工单每日统计] 合并查询的数据：人员为空");
            return;
        }
        // 人员昵称
        Map<String, String> nameNickMap = userService.getUserNameNickMap(usernames);
        List<String> materialCodes = workOrders.stream().map(WorkOrderEntity::getMaterialCode).distinct().collect(Collectors.toList());
        // 物料名称
        Map<String, String> materialCodeNameMap = materialService.getMaterialCodeNameMap(materialCodes);
        // 车间 -> 产线
        Map<String, Integer> orderNumberLineIdMap = workOrders.stream().filter(o -> o.getLineId() != null).collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, WorkOrderEntity::getLineId));
        List<ProductionLineEntity> lines = CollUtil.isEmpty(orderNumberLineIdMap) ? Collections.emptyList() : lineService.listByIds(orderNumberLineIdMap.values());
        Map<Integer, Integer> lineIdGidIdMap = lines.stream().filter(o -> o.getGid() != null).collect(Collectors.toMap(ProductionLineEntity::getProductionLineId, ProductionLineEntity::getGid));
        Map<Integer, String> gridIdNameMap = gridService.getIdNameMap(lineIdGidIdMap.values());

        Map<String, MetricsStaffWorkOrderDailyEntity> uniCodeResultMap = new HashMap<>(16);

        // 数据源1： 报工
        for (Table.Cell<String, String, List<ReportLineEntity>> reportLineCell : userWorkOrderReportLinesTable.cellSet()) {
            String username = reportLineCell.getRowKey();
            String workOrderNumber = reportLineCell.getColumnKey();
            List<ReportLineEntity> innerReportLines = reportLineCell.getValue();
            if(CollUtil.isEmpty(innerReportLines)) {
                continue;
            }
            String uniCode = username + Constant.UNDERLINE + workOrderNumber + Constant.UNDERLINE + DateUtil.dateStr(dailyVO.getRecordTime());
            MetricsStaffWorkOrderDailyEntity result = uniCodeResultMap.get(uniCode);
            if(result == null) {
                result = initResult(dailyVO, workOrderNumberMap, nameNickMap, materialCodeNameMap, orderNumberLineIdMap, lineIdGidIdMap, gridIdNameMap, username, workOrderNumber);
            }
            // 报工数
            Double produceQuantity = innerReportLines.stream().map(ReportLineEntity::getFinishCount).filter(e -> e != null && e > 0).reduce(Double::sum).orElse(0d);
            // 报工时长
            Double reportHour = innerReportLines.stream().map(ReportLineEntity::getDurationH).reduce(Double::sum).orElse(0d);
            result.setProduceQuantity(produceQuantity);
            result.setReportHour(reportHour);
            uniCodeResultMap.put(uniCode, result);
        }

        // 数据源2： 打卡
        for (Map.Entry<String, List<AttendanceRecordVO>> entry : uniCodeAttendanceGroup.entrySet()) {
            // 基础数据
            String uniCode = entry.getKey();
            List<AttendanceRecordVO> innerAttendances = entry.getValue();
            AttendanceRecordVO baseAttendance = innerAttendances.get(0);
            String username = baseAttendance.getUserName();
            String workOrderNumber = baseAttendance.getWorkOrderNumber();
            //
            MetricsStaffWorkOrderDailyEntity result = uniCodeResultMap.get(uniCode);
            if(result == null) {
                result = initResult(dailyVO, workOrderNumberMap, nameNickMap, materialCodeNameMap, orderNumberLineIdMap, lineIdGidIdMap, gridIdNameMap, username, workOrderNumber);
            }
            // 打卡时长
            double attendanceHour = innerAttendances.stream().map(AttendanceRecordVO::getDurationH).filter(Objects::nonNull)
                    .reduce(BigDecimal::add).map(BigDecimal::doubleValue).orElse(0d);
            result.setAttendanceHour(attendanceHour);
            uniCodeResultMap.put(uniCode, result);

        }

        if(CollUtil.isNotEmpty(uniCodeResultMap)) {
            List<MetricsStaffWorkOrderDailyEntity> results = new ArrayList<>(uniCodeResultMap.values());
            metricsStaffWorkOrderDailyService.saveOrUpdateBatchByUnique(results);
            targetAlarmService.triggerAlarmInner(entity, results);
        }
    }

    private MetricsStaffWorkOrderDailyEntity initResult(DailyVO dailyVO,
                                                        Map<String, WorkOrderEntity> workOrderNumberMap,
                                                        Map<String, String> nameNickMap,
                                                        Map<String, String> materialCodeNameMap,
                                                        Map<String, Integer> orderNumberLineIdMap,
                                                        Map<Integer, Integer> lineIdGidIdMap,
                                                        Map<Integer, String> gridIdNameMap,
                                                        String username,
                                                        String workOrderNumber) {
        WorkOrderEntity workOrder = workOrderNumberMap.get(workOrderNumber);
        // 产线
        Integer lineId = orderNumberLineIdMap.get(workOrderNumber);
        Integer gid = lineIdGidIdMap.get(lineId);
        // 物料
        String materialCode = workOrder.getMaterialCode();
        // 构建基础数据
        return MetricsStaffWorkOrderDailyEntity.builder()
                .recordTime(dailyVO.getRecordTime())
                .time(dailyVO.getNow())
                .workOrderNumber(workOrderNumber)
                .username(username)
                .nickname(nameNickMap.get(username))
                .materialCode(materialCode)
                .materialName(materialCodeNameMap.get(materialCode))
                .workCenterId(workOrder.getWorkCenterId())
                .workCenterName(workOrder.getWorkCenterName())
                .gid(gid)
                .gname(gridIdNameMap.get(gid))
                .build();
    }

}
