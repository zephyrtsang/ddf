package com.yelink.dfs.entity.statement;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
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
import java.util.List;

/**
 * @author sunwu
 * @Date 2023/7/31 10:44
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("dfs_manage_report_task")
public class ManageReportTaskEntity extends Model<ManageReportTaskEntity> {
    private static final long serialVersionUID = 727180531397668762L;

    /**
     * 任务id
     */
    @TableId(value = "task_id", type = IdType.AUTO)
    private Integer taskId;
    /**
     * 任务编码
     * 唯一
     */
    @TableField("task_code")
    private String taskCode;
    /**
     * 关联report_id
     */
    @TableField("report_id")
    private Integer reportId;

    @TableField(exist = false)
    private String reportName;
    /**
     * {@link com.yelink.dfs.constant.statement.ReportStateEnum}
     * 状态,生效:1、关闭:0
     */
    @TableField("state")
    private Integer state;

    @TableField(exist = false)
    private String stateName;

    /**
     * 任务到期后，是否自动失效
     */
    @TableField("auto_invalid")
    private Boolean autoInvalid;

    /**
     * {@link com.yelink.dfs.constant.statement.ExecutionFrequencyEnum}
     * 执行频率，每天Days、每周Weeks、每月Months、每年Years
     */
    @TableField("execution_frequency")
    private String executionFrequency;

    /**
     * 执行时间，在这个时间的基础上根据频率执行
     */
    @TableField("execution_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:00:00", timezone = "GMT+8")
    private Date executionTime;
    /**
     * 截止时间
     */
    @TableField("execution_end_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date executionEndTime;
    /**
     * 配置的筛选条件
     */
    @TableField("filter_config")
    private String filterConfig;
    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
    /**
     * 上一次任务执行时间(最后那一次定时任务执行时间)
     */
    @TableField("last_execution_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date lastExecutionTime;
    /**
     * 后台无意义，用于前端
     */
    @TableField("data_source")
    private String dataSource;
    /**
     * 接收人，多个逗号分割
     */
    @TableField("receiver")
    private String receiver;

    @TableField(exist = false)
    private List<String> receiverName;
    /**
     * 创建时间
     */
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @TableField("update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
    /**
     * 创建人
     */
    @TableField("create_by")
    private String createBy;
    @TableField(exist = false)
    private String createByName;
    /**
     * 更新人
     */
    @TableField("update_by")
    private String updateBy;
}
