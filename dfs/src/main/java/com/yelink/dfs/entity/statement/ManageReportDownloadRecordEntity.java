package com.yelink.dfs.entity.statement;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2023/7/31 10:49
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("dfs_manage_report_download_record")
public class ManageReportDownloadRecordEntity extends Model<ManageReportDownloadRecordEntity> {
    private static final long serialVersionUID = 141089098168771531L;

    /**
     * excel_task表的id
     */
    @TableField(value = "excel_task_id")
    private Long excelTaskId;
    /**
     * 任务编码
     */
    @TableField(value = "task_code")
    private String taskCode;
    /**
     * 报表名称
     */
    @TableField(value = "report_name")
    private String reportName;
    /**
     * 在那个模块下创建的,计划调度:order-model、生产作业:workorder-model、质量管理:qualities-manage、报表中心:statementCenter
     * {@link com.yelink.dfs.constant.statement.ReportModelEnum}
     */
    @TableField("model")
    private String model;
    /**
     * 创建时间
     */
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 执行频率，每天Days、每周Weeks、每月Months、每年Years
     */
    @TableField("execution_frequency")
    private String executionFrequency;

    /**
     * 是否已删除 0-否 1-是
     */
    @TableField("deleted")
    private Boolean deleted;

}

