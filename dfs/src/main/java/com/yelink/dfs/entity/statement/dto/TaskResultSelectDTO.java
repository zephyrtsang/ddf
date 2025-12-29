package com.yelink.dfs.entity.statement.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.dto.CommSelectPageDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2023/7/4 16:06
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TaskResultSelectDTO extends CommSelectPageDTO {
    /**
     * {@link com.yelink.dfs.constant.statement.ReportModelEnum}
     */
    private String model;

    private String taskCode;
    /**
     * 执行频率
     */
    private String executionFrequency;

    private String reportName;

    private String fullTaskCode;

    private String fileUrl;

    private String status;
    /**
     * 执行时间 yyyy-MM-dd HH:mm:ss
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date executeStartTime;
    /**
     * 执行时间 yyyy-MM-dd HH:mm:ss
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date executeEndTime;
    /**
     * 只查询任务的历史记录,不包含下载按钮的历史记录
     */
    private Boolean isOnlySelectTask;
    /**
     * 只查询点击下载按钮的历史记录,不包括任务的
     */
    private Boolean isOnlySelectDownload;

}
