package com.yelink.dfs.service.statement.impl;

import com.asyncexcel.core.model.ExcelTask;
import com.asyncexcel.springboot.ExcelService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.statement.ReportStateEnum;
import com.yelink.dfs.entity.statement.ManageReportDownloadRecordEntity;
import com.yelink.dfs.entity.statement.ManageReportEntity;
import com.yelink.dfs.entity.statement.ManageReportTaskEntity;
import com.yelink.dfs.mapper.statement.ManageReportTaskMapper;
import com.yelink.dfs.service.app.JingZhiService;
import com.yelink.dfs.service.notice.InfoNoticeConfigService;
import com.yelink.dfs.service.statement.ManageReportDownloadRecordService;
import com.yelink.dfs.service.statement.ManageReportTaskService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.dfs.notice.NoticeTypeEnum;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 报表管理定时任务(DfsManageReportTask)表服务实现类
 *
 * @author makejava
 * @since 2023-07-31 10:42:06
 */
@Slf4j
@Service
public class ManageReportTaskServiceImpl extends ServiceImpl<ManageReportTaskMapper, ManageReportTaskEntity> implements ManageReportTaskService {
    @Resource
    private ManageReportDownloadRecordService manageReportDownloadRecordService;
    @Resource
    private InfoNoticeConfigService infoNoticeConfigService;
    @Resource
    private JingZhiService jingZhiService;
    @Resource
    private RedisTemplate<String, String> redisTemplate;
    @Resource
    private ExcelService excelService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void removeByReportId(Integer reportId) {
        List<ManageReportTaskEntity> taskList = this.lambdaQuery()
                .eq(ManageReportTaskEntity::getReportId, reportId)
                .list();
        if (CollectionUtils.isNotEmpty(taskList)) {
            List<Integer> taskIds = taskList.stream().map(ManageReportTaskEntity::getTaskId).collect(Collectors.toList());
            this.removeByIds(taskIds);
        }
    }

    @Override
    public void deleteTask(Integer taskId) {
        this.removeById(taskId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveExecuteRecord(ManageReportEntity report, ManageReportTaskEntity task, Long excelTaskId, Date executionTime) {
        this.updateById(ManageReportTaskEntity.builder().taskId(task.getTaskId()).lastExecutionTime(executionTime).build());
        if (Objects.nonNull(excelTaskId)) {
            // 保存报表下载关联记录
            manageReportDownloadRecordService.save(ManageReportDownloadRecordEntity.builder()
                    .excelTaskId(excelTaskId)
                    .taskCode(task.getTaskCode())
                    .reportName(report.getReportName())
                    .model(report.getModel())
                    .executionFrequency(task.getExecutionFrequency())
                    .createTime(executionTime)
                    .build());
        }
    }

    @Override
    public void autoInvalidTask() {
        Date nowDate = new Date();
        List<ManageReportTaskEntity> invalidList = this.lambdaQuery()
                .select(ManageReportTaskEntity::getTaskId, ManageReportTaskEntity::getTaskCode)
                .eq(ManageReportTaskEntity::getState, ReportStateEnum.RELEASED.getCode())
                .le(ManageReportTaskEntity::getExecutionEndTime, nowDate)
                .list();
        if (CollectionUtils.isNotEmpty(invalidList)) {
            for (ManageReportTaskEntity taskEntity : invalidList) {
                taskEntity.setState(ReportStateEnum.CLOSED.getCode());
                taskEntity.setAutoInvalid(true);
                taskEntity.setUpdateTime(nowDate);
            }
            this.updateBatchById(invalidList);
            log.info("任务到期后自动失效,{}", invalidList);
        }
    }

    @Async
    @Override
    public void pushJingZhiMessage(ManageReportTaskEntity task, long excelTaskId) {
        List<String> usernames = Arrays.stream(task.getReceiver().split(Constants.SEP)).collect(Collectors.toList());
        String message = NoticeTypeEnum.MANAGE_REPORT_TASK_EXECUTION.getName() + ":" + task.getTaskCode() + "已执行";
        if (CollectionUtils.isEmpty(usernames)) {
            return;
        }
        // 推送小程序-“定时报表汇总”
        final String APPLICATION_ID = "new.yk.genieos.ams.statementCenter.periodicReportSummary";
        String redisKey = RedisKeyPrefix.APP_ID + APPLICATION_ID;
        String appId = redisTemplate.opsForValue().get(redisKey);
        if (StringUtils.isEmpty(appId)) {
            appId = jingZhiService.getAppid(APPLICATION_ID);
            redisTemplate.opsForValue().set(redisKey, appId, 7, TimeUnit.DAYS);
        }
        if (StringUtils.isEmpty(appId)) {
            return;
        }

        ExcelTask excelTaskSelect = new ExcelTask();
        excelTaskSelect.setId(excelTaskId);
        List<ExcelTask> records = excelService.listPage(excelTaskSelect, 1, 1).getRecords();

        if (CollectionUtils.isNotEmpty(records)) {
            // 0-初始,1-进行中,2-完成,3-失败
            Integer excelStatus = records.get(0).getStatus();
            // 让这个定时任务执行完后获取文件url, 防止死循环,最多15分钟
            int sleepCount = 0;
            while ((excelStatus == 0 || excelStatus == 1) && sleepCount <= 90) {
                try {
                    // sleep 10秒
                    Thread.sleep(10000);
                    sleepCount ++;
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                records = excelService.listPage(excelTaskSelect, 1, 1).getRecords();
                excelStatus = records.get(0).getStatus();
            }
            ExcelTask excelTask = records.get(0);
            String fileName = task.getTaskCode() + Constant.UNDERLINE + DateUtil.format(DateUtil.parseDate(excelTask.getStartTime()), DateUtil.DATE_FORMAT) + Constant.XLSX;
            Map<String, String> urlParam = new HashMap<>();
            urlParam.put("massageType", "reportTaskMassage");
            urlParam.put("fileUrl", excelTask.getFileUrl());
            urlParam.put("fileName", fileName);
            infoNoticeConfigService.sendMessage(usernames, message, appId, urlParam, null);
        }
    }

}

