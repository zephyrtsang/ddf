package com.yelink.dfs.entity.task;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 任务配置组
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("dfs_task_config_group")
public class TaskConfigGroupEntity extends Model<TaskConfigGroupEntity> {

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 任务配置id
     */
    @Schema(description = "任务配置id")
    @TableField(value = "task_config_id")
    private Integer taskConfigId;

    /**
     * 任务组
     */
    @Schema(description = "任务组")
    @TableField(value = "task_group")
    private String taskGroup;

    /**
     * 任务人
     */
    @Schema(description = "任务人")
    @TableField(value = "task_superintendent")
    private String taskSuperintendent;

}
