package com.yelink.dfs.entity.target.metrics;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author shiqidi
 * 产线指标 - 每月
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_line_monthly")
public class MetricsLineMonthlyEntity extends Model<MetricsLineMonthlyEntity> {


    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 唯一标识
     */
    @TableField(value = "uni_code")
    private String uniCode;

    /**
     * 产线id
     */
    @TableField(value = "line_id")
    private Integer lineId;

    /**
     * 产线名称
     */
    @TableField(value = "line_name")
    private String lineName;

    /**
     * <p>当月生产工单数(有产量) </p>
     */
    @TableField(value = "order_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double orderQuantity;

    /**
     * <p>当月已完成工单数 </p>
     * 需完成工单数中已完成的工单计数
     */
    @TableField(value = "finished_order_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double finishedOrderQuantity;


    /**
     *  <p>计划数量 </p>
     * 计划生产工单对应的计划数之和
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

    /**
     * 直通数量 = 产出 - ( 有维修记录 且结果为 成品, 需要去重)
     */
    @TableField(value = "direct_access_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double directAccessQuantity;

    /**
     * 当月损耗数量
     */
    @TableField(value = "loss_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double lossQuantity;

    /**
     * 实际投入工时
     */
    @TableField(value = "actual_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double actualWorkingHour;

    /**
     * 理论产出工时 = 工单产出数 / 标准产能 * 理论生产人数
     */
    @TableField(value = "theory_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double theoryWorkingHour;

    /**
     * 生产效率 = 理论产出工时 / 实际投入工时 * 100%
     */
    @TableField(value = "product_efficiency_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double productEfficiencyRate;

    /**
     * 实际产能 = 生产数量 / 投入工时
     */
    @TableField(value = "actual_capacity", updateStrategy = FieldStrategy.ALWAYS)
    private Double actualCapacity;

    /**
     * 合格率 = 工单产出数 / (工单产出数 + 工单不良数) * 100%
     */
    @TableField(value = "qualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double qualifiedRate;

    @TableField(value = "record_month")
    @JsonFormat(pattern = "yyyy-MM", timezone = "GMT+8")
    private Date recordMonth;

    /**
     * 最新统计时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

    public String getUniCode() {
        return this.lineId + Constant.UNDERLINE + DateUtil.monthStr(this.recordMonth);
    }
}
