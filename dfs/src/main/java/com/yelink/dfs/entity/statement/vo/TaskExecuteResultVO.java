package com.yelink.dfs.entity.statement.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2023/8/1 10:32
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TaskExecuteResultVO {
    /**
     * 报表名称+执行频率（月报/周报/日报）+生成日期（年-月-日）
     */
    private String taskCreateReportName;

    /**
     * id
     */
    private Long excelTaskId;
    /**
     * 任务编码
     */
    private String taskCode;
    /**
     * 执行频率，每天Days、每周Weeks、每月Months、每年Years
     */
    private String executionFrequency;
    private String executionFrequencyName;
    /**
     * 报表名称
     */
    private String reportName;
    /**
     * 执行时间：记录的创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date executeTime;

    /**
     * 执行状态
     */
    private Integer status;
    private Long totalCount;
    private Long successCount;
    private Long failedCount;
    private String fileName;
    private String fileUrl;
}
