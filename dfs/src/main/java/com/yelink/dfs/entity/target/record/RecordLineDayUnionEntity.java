package com.yelink.dfs.entity.target.record;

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

import java.io.Serializable;
import java.util.Date;

/**
 * 产线每日记录
 *
 * @author zengzhengfu
 * @Date 2021-03-26 10:56
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_record_line_day_union")
public class RecordLineDayUnionEntity extends Model<RecordLineDayUnionEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 记录id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 产线id
     */
    @TableField(value = "production_line_id")
    private Integer productionLineId;

    /**
     * 数量
     */
    @TableField(value = "count")
    private Double count;

    /**
     * 单位1
     */
    @TableField(value = "comp")
    private String comp;

    /**
     * 换算数量
     */
    @TableField(value = "convert_count")
    private Double convertCount;

    /**
     * 单位2
     */
    @TableField(value = "unit")
    private String unit;

    /**
     * 不合格量
     */
    @TableField(value = "unqualified")
    private Double unqualified;

    /**
     * 产能（小时）
     */
    @TableField(value = "capacity")
    private Double capacity;

    /**
     * 时间利用率
     */
    @TableField(value = "time_efficiency")
    private Double timeEfficiency;

    /**
     * 性能利用率
     */
    @TableField(value = "performance")
    private Double performance;

    /**
     * 良品率
     */
    @TableField(value = "yield")
    private Double yield;

    /**
     * OEE
     */
    @TableField(value = "oee")
    private Double oee;

    /**
     * 交付率
     */
    @TableField(value = "finish_rate")
    private Double finishRate;

    /**
     * 时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @TableField(value = "time")
    private Date time;

    /**
     * 产量完成率
     */
    @TableField(value = "output_completion_rate")
    private Double outputCompletionRate;

    /**
     * 产线名称
     */
    @TableField(exist = false)
    private String lineName;

    /**
     * oee目标值
     */
    @TableField(exist = false)
    private Double goalOee;

    /**
     * 良品率目标值
     */
    @TableField(exist = false)
    private Double goalYield;

    /**
     * 交付率目标值
     */
    @TableField(exist = false)
    private Double goalFinishRate;

    /**
     * 产量完成率目标值
     */
    @TableField(exist = false)
    private Double goalOutputCompletionRate;

    /**
     * 计划生产量(单位1)
     */
    @TableField(value = "plan_quantity")
    private Double planQuantity;


    /**
     * 计划生产量(单位2)
     */
    @TableField(value = "convert_plan_quantity")
    private Double convertPlanQuantity;


    /**
     * 产线当天所有工单的开工时长（小时）
     */
    @TableField(value = "product_line_work_time")
    private Double productLineWorkTime;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
