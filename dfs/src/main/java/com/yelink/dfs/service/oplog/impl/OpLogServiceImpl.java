package com.yelink.dfs.service.oplog.impl;

import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.model.ExcelTask;
import com.asyncexcel.springboot.ExcelService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.controller.oplog.OpLogExportHandler;
import com.yelink.dfs.controller.oplog.OpLogExportV2Handler;
import com.yelink.dfs.entity.oplog.OpLogExportDTO;
import com.yelink.dfs.entity.oplog.OpLogExportReq;
import com.yelink.dfs.entity.oplog.OpLogQueryDTO;
import com.yelink.dfs.entity.oplog.OpLogTimeRangeDTO;
import com.yelink.dfs.entity.oplog.OpLogEntity;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.enums.OpLogTimeRangeEnum;
import com.yelink.dfs.mapper.oplog.OpLogMapper;
import com.yelink.dfs.service.oplog.OpLogService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.common.excel.BusinessCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 操作日志Service实现
 *
 * @author yelink
 * @version 2.0.0
 */
@Service
public class OpLogServiceImpl extends ServiceImpl<OpLogMapper, OpLogEntity> implements OpLogService {

    private static final Logger logger = LoggerFactory.getLogger(OpLogServiceImpl.class);

    private final ExcelService excelService;
    private final SysUserService sysUserService;

    public OpLogServiceImpl(ExcelService excelService, SysUserService sysUserService) {
        this.excelService = excelService;
        this.sysUserService = sysUserService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchSave(List<OpLogEntity> logs) {
        if (logs == null || logs.isEmpty()) {
            return 0;
        }

        try {
            // 使用MyBatis Plus的批量插入
            boolean success = saveBatch(logs);
            if (success) {
                logger.info("Successfully saved {} operation logs", logs.size());
                return logs.size();
            } else {
                logger.error("Failed to save operation logs");
                return 0;
            }
        } catch (Exception e) {
            logger.error("Error saving operation logs", e);
            throw e;
        }
    }

    @Override
    public Page<OpLogEntity> queryPage(OpLogQueryDTO queryDTO) {
        LambdaQueryWrapper<OpLogEntity> wrapper = new LambdaQueryWrapper<>();

        // 处理姓名查询：将姓名转换为用户名
        List<String> usernamesFromNicknames = convertNicknamesToUsernames(queryDTO.getNicknames());

        // 合并用户名列表
        List<String> allUsernames = mergeUsernames(queryDTO.getUsernames(), usernamesFromNicknames);

        // 精确查询
        wrapper.eq(Objects.nonNull(queryDTO.getId()), OpLogEntity::getId, queryDTO.getId())
//                .eq(queryDTO.getLogId() != null, OpLogEntity::getLogId, queryDTO.getLogId())
                .in(CollectionUtils.isNotEmpty(queryDTO.getIds()), OpLogEntity::getId, queryDTO.getIds())
                .in(CollectionUtils.isNotEmpty(allUsernames), OpLogEntity::getUsername, allUsernames)
                .like(StringUtils.isNotBlank(queryDTO.getBusUnitCode()), OpLogEntity::getBusUnitCode, queryDTO.getBusUnitCode())
                .like(StringUtils.isNotBlank(queryDTO.getModule()), OpLogEntity::getModule, queryDTO.getModule())
                .like(StringUtils.isNotBlank(queryDTO.getOpType()), OpLogEntity::getOpType, queryDTO.getOpType())
                .like(StringUtils.isNotBlank(queryDTO.getObjectId()), OpLogEntity::getObjectId, queryDTO.getObjectId())
                .like(StringUtils.isNotBlank(queryDTO.getObjectType()), OpLogEntity::getObjectType, queryDTO.getObjectType())
                .like(StringUtils.isNotBlank(queryDTO.getUserAgent()), OpLogEntity::getUserAgent, queryDTO.getUserAgent())
                .eq(StringUtils.isNotBlank(queryDTO.getBatchId()), OpLogEntity::getBatchId, queryDTO.getBatchId())
                .eq(StringUtils.isNotBlank(queryDTO.getRequestId()), OpLogEntity::getRequestId, queryDTO.getRequestId())
                .like(StringUtils.isNotBlank(queryDTO.getIp()), OpLogEntity::getIp, queryDTO.getIp())
                .eq(queryDTO.getStatus() != null, OpLogEntity::getStatus, queryDTO.getStatus())
                .like(StringUtils.isNotBlank(queryDTO.getDevice()), OpLogEntity::getDevice, queryDTO.getDevice())
                .eq(StringUtils.isNotBlank(queryDTO.getOs()), OpLogEntity::getOs, queryDTO.getOs())
                .eq(StringUtils.isNotBlank(queryDTO.getBrowser()), OpLogEntity::getBrowser, queryDTO.getBrowser())
                .like(StringUtils.isNotBlank(queryDTO.getLogExtendOne()), OpLogEntity::getLogExtendOne, queryDTO.getLogExtendOne())
                .like(StringUtils.isNotBlank(queryDTO.getLogExtendTwo()), OpLogEntity::getLogExtendTwo, queryDTO.getLogExtendTwo())
                .like(StringUtils.isNotBlank(queryDTO.getLogExtendThree()), OpLogEntity::getLogExtendThree, queryDTO.getLogExtendThree())
                .like(StringUtils.isNotBlank(queryDTO.getLogExtendFour()), OpLogEntity::getLogExtendFour, queryDTO.getLogExtendFour())
                .like(StringUtils.isNotBlank(queryDTO.getLogExtendFive()), OpLogEntity::getLogExtendFive, queryDTO.getLogExtendFive())
                .like(StringUtils.isNotBlank(queryDTO.getUsername()), OpLogEntity::getUsername, queryDTO.getUsername())
                .like(StringUtils.isNotBlank(queryDTO.getDetail()), OpLogEntity::getDetail, queryDTO.getDetail())
                .like(StringUtils.isNotBlank(queryDTO.getApiEndpoint()), OpLogEntity::getApiEndpoint, queryDTO.getApiEndpoint())
                .like(StringUtils.isNotBlank(queryDTO.getMethodSignature()), OpLogEntity::getMethodSignature, queryDTO.getMethodSignature());

        // 时间范围查询
        if (StringUtils.isNotBlank(queryDTO.getStartTime()) && StringUtils.isNotBlank(queryDTO.getEndTime())) {
            wrapper.between(OpLogEntity::getOperateTime, queryDTO.getStartTime(), queryDTO.getEndTime());
        } else if (StringUtils.isNotBlank(queryDTO.getStartTime())) {
            wrapper.ge(OpLogEntity::getOperateTime, queryDTO.getStartTime());
        } else if (StringUtils.isNotBlank(queryDTO.getEndTime())) {
            wrapper.le(OpLogEntity::getOperateTime, queryDTO.getEndTime());
        }

        // 排序：按操作时间倒序
        wrapper.orderByDesc(OpLogEntity::getOperateTime);
        // 分页查询
        Page<OpLogEntity> page = new Page<>(
                queryDTO.getCurrent() != null ? queryDTO.getCurrent() : 1,
                queryDTO.getSize() != null ? queryDTO.getSize() : 20
        );

        return this.page(page, wrapper);
    }

    @Override
    public List<OpLogExportDTO> convertToExportDTO(List<OpLogEntity> entities) {
        if (entities == null || entities.isEmpty()) {
            return List.of();
        }
        for (OpLogEntity logEntity : entities) {
            logEntity.setStatusName(logEntity.getStatus() != null && logEntity.getStatus() == 1 ? "成功" : "失败");
        }
        return JacksonUtil.convertArray(entities, OpLogExportDTO.class);
    }

    @Override
    public Long exportTask(OpLogQueryDTO queryDTO, String username) {
        DataExportParam<OpLogQueryDTO> dataExportParam = new DataExportParam<>();
        dataExportParam.setExportFileName(BusinessCodeEnum.OP_LOG_EXPORT.getCodeName());
        dataExportParam.setLimit(10000);
        dataExportParam.setBusinessCode(BusinessCodeEnum.OP_LOG_EXPORT.name());
        dataExportParam.setCreateUserCode(username);

        queryDTO.setTemplateSheetName("操作日志");
        Map<String, Object> parameters = new HashMap<>();
        parameters.put(OpLogQueryDTO.class.getName(), queryDTO);
        dataExportParam.setParameters(parameters);

        return excelService.doExport(dataExportParam, OpLogExportHandler.class);
    }

    @Override
    public IPage<ExcelTask> queryExportTasks(Integer current, Integer size) {
        ExcelTask excelTask = new ExcelTask();
        excelTask.setBusinessCode(BusinessCodeEnum.OP_LOG_EXPORT.name());
        IPage<ExcelTask> page = excelService.listPage(excelTask, current, size);
        return page;
    }

    @Override
    public ExcelTask queryExportTask(Long taskId) {
        ExcelTask excelTask = new ExcelTask();
        excelTask.setId(taskId);
        excelTask.setBusinessCode(BusinessCodeEnum.OP_LOG_EXPORT.name());
        IPage<ExcelTask> page = excelService.listPage(excelTask, 1, 1);

        if (page.getRecords().isEmpty()) {
            throw new ResponseException("没有查询到对应的导出任务详情");
        }

        return page.getRecords().get(0);
    }

    @Override
    public Long exportTaskV2(OpLogExportReq exportReq, String username) {
        DataExportParam<OpLogExportReq> dataExportParam = new DataExportParam<>();
        dataExportParam.setExportFileName(BusinessCodeEnum.OP_LOG_EXPORT.getCodeName());
        dataExportParam.setLimit(10000);
        dataExportParam.setBusinessCode(BusinessCodeEnum.OP_LOG_EXPORT.name());
        dataExportParam.setCreateUserCode(username);

        // 设置默认的模板sheet名称
        if (exportReq.getTemplateSheetName() == null) {
            exportReq.setTemplateSheetName("操作日志");
        }

        Map<String, Object> parameters = new HashMap<>();
        parameters.put(QueryDTO.class.getName(), exportReq);
        dataExportParam.setParameters(parameters);

        return excelService.doExport(dataExportParam, OpLogExportV2Handler.class);
    }

    @Override
    public List<OpLogTimeRangeDTO> getTimeRangeOptions() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT);
        LocalDateTime now = LocalDateTime.now();

        return Arrays.stream(OpLogTimeRangeEnum.values())
                .map(timeRange -> {
                    OpLogTimeRangeDTO dto = new OpLogTimeRangeDTO();
                    dto.setCode(timeRange.getCode());
                    dto.setName(timeRange.getName());

                    // 根据不同的时间范围计算开始和结束时间
                    switch (timeRange) {
                        case TODAY:
                            // 今天：00:00:00 到 23:59:59
                            dto.setStartTime(LocalDateTime.of(LocalDate.now(), LocalTime.MIN).format(formatter));
                            dto.setEndTime(LocalDateTime.of(LocalDate.now(), LocalTime.MAX).format(formatter));
                            break;

                        case YESTERDAY:
                            // 昨天：昨天00:00:00 到 昨天23:59:59
                            LocalDate yesterday = LocalDate.now().minusDays(1);
                            dto.setStartTime(LocalDateTime.of(yesterday, LocalTime.MIN).format(formatter));
                            dto.setEndTime(LocalDateTime.of(yesterday, LocalTime.MAX).format(formatter));
                            break;

                        case THIS_WEEK:
                            // 本周：本周一00:00:00 到 现在
                            LocalDate thisWeekMonday = LocalDate.now().with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));
                            dto.setStartTime(LocalDateTime.of(thisWeekMonday, LocalTime.MIN).format(formatter));
                            dto.setEndTime(now.format(formatter));
                            break;

                        case LAST_WEEK:
                            // 上周：上周一00:00:00 到 上周日23:59:59
                            LocalDate lastWeekMonday = LocalDate.now().with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY)).minusWeeks(1);
                            LocalDate lastWeekSunday = lastWeekMonday.plusDays(6);
                            dto.setStartTime(LocalDateTime.of(lastWeekMonday, LocalTime.MIN).format(formatter));
                            dto.setEndTime(LocalDateTime.of(lastWeekSunday, LocalTime.MAX).format(formatter));
                            break;

                        case THIS_MONTH:
                            // 本月：本月1号00:00:00 到 现在
                            LocalDate thisMonthFirst = LocalDate.now().with(TemporalAdjusters.firstDayOfMonth());
                            dto.setStartTime(LocalDateTime.of(thisMonthFirst, LocalTime.MIN).format(formatter));
                            dto.setEndTime(now.format(formatter));
                            break;

                        case LAST_MONTH:
                            // 上月：上月1号00:00:00 到 上月最后一天23:59:59
                            LocalDate lastMonthFirst = LocalDate.now().minusMonths(1).with(TemporalAdjusters.firstDayOfMonth());
                            LocalDate lastMonthLast = lastMonthFirst.with(TemporalAdjusters.lastDayOfMonth());
                            dto.setStartTime(LocalDateTime.of(lastMonthFirst, LocalTime.MIN).format(formatter));
                            dto.setEndTime(LocalDateTime.of(lastMonthLast, LocalTime.MAX).format(formatter));
                            break;

                        case LAST_THREE_MONTHS:
                            // 近三月：3个月前的今天00:00:00 到 现在
                            LocalDate threeMonthsAgo = LocalDate.now().minusMonths(3);
                            dto.setStartTime(LocalDateTime.of(threeMonthsAgo, LocalTime.MIN).format(formatter));
                            dto.setEndTime(now.format(formatter));
                            break;

                        case LAST_SIX_MONTHS:
                            // 近6月：6个月前的今天00:00:00 到 现在
                            LocalDate sixMonthsAgo = LocalDate.now().minusMonths(6);
                            dto.setStartTime(LocalDateTime.of(sixMonthsAgo, LocalTime.MIN).format(formatter));
                            dto.setEndTime(now.format(formatter));
                            break;

                        case MORE_THAN_HALF_YEAR:
                            // 半年以上：不设置具体时间，由前端自己传递
                            dto.setStartTime(null);
                            dto.setEndTime(null);
                            break;

                        default:
                            dto.setStartTime(null);
                            dto.setEndTime(null);
                            break;
                    }

                    return dto;
                })
                .collect(Collectors.toList());
    }

    /**
     * 将姓名列表转换为用户名列表
     *
     * @param nicknames 姓名列表
     * @return 用户名列表
     */
    private List<String> convertNicknamesToUsernames(List<String> nicknames) {
        if (CollectionUtils.isEmpty(nicknames)) {
            return List.of();
        }

        try {
            // 根据姓名列表查询用户
            List<SysUserEntity> users = sysUserService.getListByNickNames(nicknames);

            // 提取用户名
            return users.stream()
                    .map(SysUserEntity::getUsername)
                    .filter(StringUtils::isNotBlank)
                    .distinct()
                    .collect(Collectors.toList());
        } catch (Exception e) {
            logger.error("将姓名转换为用户名失败: nicknames={}", nicknames, e);
            return List.of();
        }
    }

    /**
     * 合并用户名列表
     *
     * @param usernames1 用户名列表1
     * @param usernames2 用户名列表2
     * @return 合并后的用户名列表（去重）
     */
    private List<String> mergeUsernames(List<String> usernames1, List<String> usernames2) {
        List<String> result = new java.util.ArrayList<>();

        if (CollectionUtils.isNotEmpty(usernames1)) {
            result.addAll(usernames1);
        }

        if (CollectionUtils.isNotEmpty(usernames2)) {
            result.addAll(usernames2);
        }

        if (result.isEmpty()) {
            return null; // 返回null表示不需要添加username条件
        }

        // 去重
        return result.stream().distinct().collect(Collectors.toList());
    }
}

