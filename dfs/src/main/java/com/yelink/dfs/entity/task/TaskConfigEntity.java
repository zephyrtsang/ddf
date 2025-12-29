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

import java.util.Date;


/**
 * 任务配置
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("dfs_task_config")
public class TaskConfigEntity extends Model<TaskConfigEntity> {

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 单据类型
     */
    @Schema(description = "单据类型")
    @TableField(value = "order_category")
    private String orderCategory;

    /**
     * 任务组类型
     */
    @Schema(description = "任务组类型")
    @TableField(value = "task_group_type")
    private String taskGroupType;


    /**
     * 目标数量
     */
    @Schema(description = "目标数量字段")
    @TableField(value = "target_quantity_column")
    private String targetQuantityColumn;

    /**
     * 进展数量
     */
    @Schema(description = "进展数量字段")
    @TableField(value = "progress_quantity_column")
    private String progressQuantityColumn;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

}
