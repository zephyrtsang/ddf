package com.yelink.dfs.entity.order;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.Date;

/**
 * @author shiqidi
 * 生产工单小时(从起点到当前小时)的快照
 */
@EqualsAndHashCode(callSuper = false)
@Data
@ToString
@TableName("dfs_work_order_hourly_sum")
public class WorkOrderHourlySumEntity extends Model<WorkOrderHourlySumEntity> {


    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工单
     */
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 产出数量
     */
    @TableField(value = "produce_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double produceQuantity;

    /**
     * 检测数量
     */
    @TableField(value = "inspection_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double inspectionQuantity;

    /**
     * 不良数量
     */
    @TableField(value = "unqualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedQuantity;
    /**
     * 投入数量
     */
    @TableField(value = "input_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double inputQuantity;

    /**
     * 在制数量
     */
    @TableField(value = "making_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double makingQuantity;


    /**
     * 合格率 = 工单产出数 / (工单产出数 + 工单不良数) * 100%
     */
    @TableField(value = "qualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double qualifiedRate;


    /**
     * 记录时间(取整点) 统计包含整个小时内的
     */
    @TableField(value = "record_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date recordTime;

    /**
     * 最新统计时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

}
