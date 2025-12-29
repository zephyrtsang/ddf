package com.yelink.dfs.service.statement;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.statement.ManageReportEntity;
import com.yelink.dfs.entity.statement.ManageReportTaskEntity;

import java.util.Date;

/**
 * 报表管理定时任务(DfsManageReportTask)表服务接口
 *
 * @author makejava
 * @since 2023-07-31 10:42:06
 */
public interface ManageReportTaskService extends IService<ManageReportTaskEntity> {

    /**
     * 删除定时任务
     *
     * @param reportId
     */
    void removeByReportId(Integer reportId);

    /**
     * 报表定时任务：删除任务
     *
     * @param taskId
     */
    void deleteTask(Integer taskId);

    /**
     * 报表定时任务执行完成后,保存下载历史记录
     *
     * @param report
     * @param task
     * @param excelTaskId
     * @param executionTime
     */
    void saveExecuteRecord(ManageReportEntity report, ManageReportTaskEntity task, Long excelTaskId, Date executionTime);

    /**
     * 任务到期后自动失效
     */
    void autoInvalidTask();

    void pushJingZhiMessage(ManageReportTaskEntity task, long excelTaskId);

}

