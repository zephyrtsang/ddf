package com.yelink.dfs.service.impl.target.metrics.method.staff;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.ReportType;
import com.yelink.dfs.entity.attendance.dto.AttendanceRecordDTO;
import com.yelink.dfs.entity.attendance.vo.AttendanceRecordVO;
import com.yelink.dfs.entity.code.CodeReportEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsStaffDailyEntity;
import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.service.attendance.AttendanceRecordService;
import com.yelink.dfs.service.code.CodeReportService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.target.metrics.MetricsStaffDailyService;
import com.yelink.dfs.service.target.record.ReportLineService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * 员工每日统计
 * @author idea
 */
@Slf4j
@Service("staffDaily")
public class StaffDailyImpl extends AbstractMethodServiceImpl {

    @Resource
    private DictService dictService;
    @Resource
    private AttendanceRecordService attendanceRecordService;
    @Resource
    private SysUserService userService;
    @Resource
    private MetricsStaffDailyService metricsStaffDailyService;
    @Resource
    private CodeReportService codeReportService;
    @Resource
    private ReportLineService reportLineService;
    @Override
    public void deal(TargetModelEntity entity) {
        Date now = new Date();
        Date recordDate = dictService.getRecordDate(now);
        // 1.1 查当日的工时
        Page<AttendanceRecordVO> page = attendanceRecordService.recordList(
                AttendanceRecordDTO.builder()
                        .recordDate(recordDate)
                        .simple(true)
                        .smartCal(true)
                        .build()
        );

        // 1.2 按人员分组 -> 过滤掉临时工
        Map<String, List<AttendanceRecordVO>> usernameAttendancesMap = page.getRecords().stream().filter(e -> e.getUserName() != null).collect(Collectors.groupingBy(AttendanceRecordVO::getUserName));

        // 2 扫码报工
        Date startTime = dictService.getBeginTimeByReportDate(recordDate);
        Date endTime = DateUtil.addDate(startTime, 1);
        List<CodeReportEntity> allCodeReports = codeReportService.lambdaQuery()
                .eq(CodeReportEntity::getIsReport, true)
                .ge(CodeReportEntity::getReportTime, startTime)
                .lt(CodeReportEntity::getReportTime, endTime)
                .isNotNull(CodeReportEntity::getReportBy)
                .list();
        Map<String, List<CodeReportEntity>> usernameCodeReportsMap = allCodeReports.stream().collect(Collectors.groupingBy(CodeReportEntity::getReportBy));

        // 3.1 工单报工的: 如果一条记录包含多个人，则每个人都要算一个
        List<ReportLineEntity> allReportLines = reportLineService.lambdaQuery()
                .eq(ReportLineEntity::getReportDate, recordDate)
                .eq(ReportLineEntity::getType, ReportType.REPORT.getType())
                .isNotNull(ReportLineEntity::getOperator)
                .list();
        // 3.2 用户名(多个按, 分隔) ： 报工记录列表
        Map<String, List<ReportLineEntity>> usersReportLinesMap = allReportLines.stream().collect(Collectors.groupingBy(ReportLineEntity::getOperator));
        // 3.3 用户名 ： 报工记录列表
        HashMap<String, List<ReportLineEntity>> usernameReportLinesMap = new HashMap<>(8);
        for(Map.Entry<String, List<ReportLineEntity>> entry: usersReportLinesMap.entrySet()) {
            String users = entry.getKey();
            String[] usernames = users.split(Constant.SEP);
            for(String username: usernames) {
                List<ReportLineEntity> reportLines = usernameReportLinesMap.containsKey(username)? usernameReportLinesMap.get(username) : new ArrayList<>();
                reportLines.addAll(entry.getValue());
                usernameReportLinesMap.put(username, reportLines);
            }
        }

        // 构建数据
        List<MetricsStaffDailyEntity> results = userService.list().stream()
                .map(SysUserEntity::getUsername)
                .filter(e -> usernameAttendancesMap.containsKey(e) || usernameCodeReportsMap.containsKey(e) || usersReportLinesMap.containsKey(e))
                .map(username -> {
                    MetricsStaffDailyEntity r = MetricsStaffDailyEntity.builder()
                            .username(username)
                            .recordDate(recordDate)
                            .time(now)
                            .build();
                    // 存在工时
                    List<AttendanceRecordVO> attendanceRecords = usernameAttendancesMap.get(username);
                    if(CollUtil.isNotEmpty(attendanceRecords)) {
                        double validWorkingHour = attendanceRecords.stream().map(AttendanceRecordVO::getDurationH).filter(Objects::nonNull)
                                .reduce(BigDecimal::add).map(e -> Double.valueOf(e.toString())).orElse(0d);
                        double inputWorkingHour = attendanceRecords.stream().map(AttendanceRecordVO::getOriginDurationH).filter(Objects::nonNull)
                                .reduce(BigDecimal::add).map(e -> Double.valueOf(e.toString())).orElse(0d);
                        r.setValidWorkingHour(validWorkingHour);
                        r.setInputWorkingHour(inputWorkingHour);
                    }
                    // 存在扫码报工
                    List<CodeReportEntity> codeReports = usernameCodeReportsMap.getOrDefault(username, Collections.emptyList());
                    List<ReportLineEntity> reportLines = usersReportLinesMap.getOrDefault(username, Collections.emptyList());
                    double reportFinishCount = reportLines.stream().map(ReportLineEntity::getFinishCount).reduce(Double::sum).orElse(0d);
                    r.setProduceQuantity(reportFinishCount + codeReports.size());
                    return r;
                })
                .collect(Collectors.toList());
        log.info("正在 [员工每日统计], 共{}条数据", results.size());
        if(CollUtil.isNotEmpty(results)) {
            metricsStaffDailyService.saveOrUpdateBatchByUnique(results, recordDate);
            targetAlarmService.triggerAlarmInner(entity, results);
        }
    }

}
