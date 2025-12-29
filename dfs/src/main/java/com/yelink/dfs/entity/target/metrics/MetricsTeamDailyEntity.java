package com.yelink.dfs.entity.target.metrics;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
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

/**
 * @author shiqidi
 * 班组每日
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_team_daily")
public class MetricsTeamDailyEntity extends Model<MetricsTeamDailyEntity> {


    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 班组id
     */
    @TableField(value = "team_id")
    private Integer teamId;

    /**
     * 班组名称
     */
    @TableField(value = "team_name")
    private String teamName;




    /**
     * <p>当日需要生产工单数 </p>
     * 1.今天完成的工单
     * 2.计划完成时间小于等于今天且未完成的工单
     * 3.今日有产量的工单
     */
    @TableField(value = "need_order_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double needOrderQuantity;

    /**
     * <p>当日计划生产工单数 </p>
     * 工单必须非 （创建 | 取消）
     * 工单今日存在日计划数
     * 需要筛除：提前完成的工单(除今天完成的)
     */
    @TableField(value = "plan_order_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double planOrderQuantity;

    /**
     * <p>当日实际生产工单数 </p>
     * 今日有产量的工单
     */
    @TableField(value = "actual_order_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double actualOrderQuantity;

    /**
     * <p>当日已完成工单数 </p>
     * 需完成工单数中已完成的工单计数
     */
    @TableField(value = "finished_order_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double finishedOrderQuantity;

    /**
     * 当日工单达成率 = 当日已完成工单数/当日需要完成工单数*100%
     */
    @TableField(value = "finished_order_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double finishedOrderRate;




    /**
     *  <p>计划数量 </p>
     * 当日计划生产工单对应的计划数之和
     */
    @TableField(value = "plan_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double planQuantity;

    /**
     * 产出数量
     */
    @TableField(value = "produce_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double produceQuantity;

    /**
     * 投入数量
     */
    @TableField(value = "input_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double inputQuantity;

    /**
     * 不良数量
     */
    @TableField(value = "unqualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedQuantity;

    /**
     * 直通数量 = 产出 - ( 有维修记录 且结果为 成品, 需要去重)
     */
    @TableField(value = "direct_access_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double directAccessQuantity;



    /**
     * 当日在岗人数
     */
    @TableField(value = "working_people_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double workingPeopleQuantity;

    /**
     * 实际投入工时
     */
    @TableField(value = "actual_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double actualWorkingHour;

    /**
     * 达成率 = 当日已完成工单数 / 当日需要完成工单数 * 100%
     */
    @TableField(value = "finish_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double finishRate;

    /**
     * 合格率 = 工单产出数 / (工单产出数 + 工单不良数) * 100%
     */
    @TableField(value = "qualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double qualifiedRate;

    @TableField(value = "record_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    /**
     * 最新统计时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

//    /**
//     * 不良品记录数量: 流水码去重
//     */
//    @TableField(value = "unqualified_record_quantity", updateStrategy = FieldStrategy.ALWAYS)
//    private Double unqualifiedRecordQuantity;

    /**
     * 不良项记录数量: 流水码不去重
     */
    @TableField(value = "unqualified_record_item_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedRecordItemQuantity;
}
