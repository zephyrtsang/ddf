package com.yelink.dfs.entity.task;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.constant.dfs.task.TaskLogOperateEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;


/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("dfs_task_log")
public class TaskLogEntity extends Model<TaskLogEntity> {


    /**
     * Id
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 任务id
     */
    @Schema(description = "任务id")
    @TableField(value = "task_id")
    private Integer taskId;

    /**
     * 操作类型
     */
    @Schema(description = "操作类型")
    @TableField(value = "operate_type")
    private TaskLogOperateEnum operateType;

    /**
     * 操作明细
     */
    @Schema(description = "操作明细")
    @TableField(value = "detail")
    private String detail;

    /**
     * 操作人
     */
    @Schema(description = "操作人")
    @TableField(value = "operator")
    private String operator;


    /**
     * 操作时间
     */
    @Schema(description = "操作时间")
    @TableField(value = "operate_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date operateTime;

}
