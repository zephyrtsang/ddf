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
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description: 任务
 * @Author: zengzhengfu
 * @Date: 2024/12/5
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_task_user_config")
public class TaskUserConfigEntity extends Model<TaskUserConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "任务id")
    @TableId(value = "task_id", type = IdType.AUTO)
    private Integer taskId;

    /**
     * 人员类型
     */
    @Schema(description = "人员类型")
    @TableField(value = "user_type")
    private String userType;

    /**
     * 用户名
     */
    @Schema(description = "用户名")
    @TableField(value = "username")
    private String username;

}
